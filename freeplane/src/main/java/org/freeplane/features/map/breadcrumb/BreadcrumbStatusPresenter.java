package org.freeplane.features.map.breadcrumb;

import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;

import org.freeplane.core.resources.ResourceController;
import org.freeplane.core.util.TextUtils;
import org.freeplane.features.map.IMapSelection;
import org.freeplane.features.map.INodeSelectionListener;
import org.freeplane.features.map.NodeModel;
import org.freeplane.features.mode.Controller;
import org.freeplane.features.mode.ModeController;
import org.freeplane.features.text.TextController;
import org.freeplane.features.ui.ViewController;

public class BreadcrumbStatusPresenter implements INodeSelectionListener {
	static final String SHOW_BREADCRUMB_IN_STATUS_PROPERTY = "show_breadcrumb_in_status";
	private static final String STATUS_KEY = "breadcrumb";
	private static final int MAXIMUM_NODE_TEXT_LENGTH = 40;
	private static final int LAYOUT_GAP = 3;

	private final ModeController modeController;
	private final JLabel label = new JLabel();

	public static void install(ModeController modeController) {
		new BreadcrumbStatusPresenter(modeController);
	}

	private BreadcrumbStatusPresenter(ModeController modeController) {
		this.modeController = modeController;
		label.setBorder(BorderFactory.createEtchedBorder());
		label.setVisible(false);
		final ViewController viewController = Controller.getCurrentController().getViewController();
		viewController.addStatusComponent(STATUS_KEY, label);
		viewController.getStatusBar().addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e) {
				update();
			}
		});
		modeController.getMapController().addNodeSelectionListener(this);
		ResourceController.getResourceController().addPropertyChangeListener((name, newValue, oldValue) -> {
			if (SHOW_BREADCRUMB_IN_STATUS_PROPERTY.equals(name))
				update();
		});
		update();
	}

	@Override
	public void onSelect(NodeModel node) {
		update();
	}

	@Override
	public void onSelectionSetChange(IMapSelection selection) {
		update();
	}

	private void update() {
		final IMapSelection selection = Controller.getCurrentController().getSelection();
		if (!isEnabled() || selection == null || selection.size() == 0) {
			show("", null);
			return;
		}
		if (selection.size() > 1) {
			show(TextUtils.format("breadcrumb_nodes_selected", selection.size()), null);
			return;
		}
		final List<String> names = namesOfPathTo(selection.getSelected());
		final FontMetrics metrics = label.getFontMetrics(label.getFont());
		final String text = new BreadcrumbFormatter(metrics::stringWidth).format(names, availableWidth());
		show(text, String.join(BreadcrumbFormatter.SEPARATOR, names));
	}

	private boolean isEnabled() {
		return ResourceController.getResourceController().getBooleanProperty(SHOW_BREADCRUMB_IN_STATUS_PROPERTY);
	}

	private List<String> namesOfPathTo(NodeModel node) {
		final TextController textController = TextController.getController(modeController);
		final List<String> names = new ArrayList<>();
		for (NodeModel pathNode : node.getPathToRoot())
			names.add(textController.getShortPlainText(pathNode, MAXIMUM_NODE_TEXT_LENGTH, "..."));
		return names;
	}

	private int availableWidth() {
		final JComponent statusBar = Controller.getCurrentController().getViewController().getStatusBar();
		if (statusBar.getWidth() <= 0)
			return Integer.MAX_VALUE;
		int used = 2 * LAYOUT_GAP;
		for (Component component : statusBar.getComponents())
			if (component != label && component.isVisible())
				used += component.getPreferredSize().width + LAYOUT_GAP;
		final Insets insets = label.getInsets();
		return Math.max(0, statusBar.getWidth() - used - insets.left - insets.right);
	}

	private void show(String text, String tooltip) {
		label.setText(text);
		label.setToolTipText(tooltip);
		label.setVisible(!text.isEmpty());
		label.revalidate();
		label.repaint();
	}
}
