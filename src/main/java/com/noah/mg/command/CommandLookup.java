package com.noah.mg.command;

import java.util.List;
import java.util.Optional;

/** Finds which of our commands a typed or listed label refers to. */
final class CommandLookup {

    private CommandLookup() { }

    /**
     * @param label a name or alias, possibly namespaced, such as {@code hub:sc}
     * @param ownPrefix a label with any other namespace belongs to someone else
     */
    static Optional<Command> find(List<Command> commands, String label, String ownPrefix) {
        int colon = label.indexOf(':');
        if (colon != -1 && !label.substring(0, colon).equalsIgnoreCase(ownPrefix)) return Optional.empty();

        String name = label.substring(colon + 1);
        return commands.stream()
                .filter(command -> command.getName().equalsIgnoreCase(name))
                .findFirst()
                .or(() -> commands.stream()
                        .filter(command -> command.getAliases().stream().anyMatch(name::equalsIgnoreCase))
                        .findFirst());
    }

}
