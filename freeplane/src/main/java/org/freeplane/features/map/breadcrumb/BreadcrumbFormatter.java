package org.freeplane.features.map.breadcrumb;

import java.util.List;
import java.util.function.ToIntFunction;

public class BreadcrumbFormatter {
	static final String SEPARATOR = " > ";
	static final String ELLIPSIS = "...";

	private final ToIntFunction<String> textWidth;

	public BreadcrumbFormatter(ToIntFunction<String> textWidth) {
		this.textWidth = textWidth;
	}

	public String format(List<String> names, int maximumWidth) {
		final String full = String.join(SEPARATOR, names);
		if (names.size() < 2 || fits(full, maximumWidth))
			return names.size() == 1 && !fits(full, maximumWidth) ? shorten(full, maximumWidth) : full;
		final String last = names.get(names.size() - 1);
		final String first = names.get(0);
		for (int keptTail = names.size() - 2; keptTail >= 1; keptTail--) {
			final String candidate = first + SEPARATOR + ELLIPSIS + SEPARATOR + join(names, names.size() - keptTail);
			if (fits(candidate, maximumWidth))
				return candidate;
		}
		final String withoutRoot = ELLIPSIS + SEPARATOR + last;
		if (fits(withoutRoot, maximumWidth))
			return withoutRoot;
		return ELLIPSIS + SEPARATOR + shorten(last, maximumWidth - textWidth.applyAsInt(ELLIPSIS + SEPARATOR));
	}

	private String join(List<String> names, int fromIndex) {
		return String.join(SEPARATOR, names.subList(fromIndex, names.size()));
	}

	private boolean fits(String text, int maximumWidth) {
		return textWidth.applyAsInt(text) <= maximumWidth;
	}

	private String shorten(String text, int maximumWidth) {
		for (int length = text.length() - 1; length > 0; length--) {
			final String candidate = text.substring(0, length) + ELLIPSIS;
			if (fits(candidate, maximumWidth))
				return candidate;
		}
		return ELLIPSIS;
	}
}
