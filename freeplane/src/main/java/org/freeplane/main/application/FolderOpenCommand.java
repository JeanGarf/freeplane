package org.freeplane.main.application;

import java.util.ArrayList;
import java.util.List;

class FolderOpenCommand {
    static final String PATH_PLACEHOLDER = "{path}";

    private final String template;

    FolderOpenCommand(String template) {
        this.template = template == null ? "" : template.trim();
    }

    boolean isDefined() {
        return !template.isEmpty();
    }

    String[] commandFor(String folderPath) {
        final List<String> arguments = new ArrayList<String>();
        final StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        boolean hasArgument = false;
        for (int i = 0; i < template.length(); i++) {
            final char c = template.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
                hasArgument = true;
            }
            else if (Character.isWhitespace(c) && !inQuotes) {
                if (hasArgument) {
                    arguments.add(current.toString());
                    current.setLength(0);
                    hasArgument = false;
                }
            }
            else {
                current.append(c);
                hasArgument = true;
            }
        }
        if (hasArgument) {
            arguments.add(current.toString());
        }
        final String[] command = new String[arguments.size()];
        for (int i = 0; i < command.length; i++) {
            command[i] = arguments.get(i).replace(PATH_PLACEHOLDER, folderPath);
        }
        return command;
    }
}
