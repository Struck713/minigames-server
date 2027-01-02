package com.noah.mg.command;

import com.noah.mg.player.SlimePlayer;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CommandManagerTest {

    private static Command command(String name, String... aliases) {
        return new Command(name, List.of(aliases), 0, "help") {
            @Override
            public CommandReturn execute(SlimePlayer data, String[] args) {
                return CommandReturn.EXIT;
            }
        };
    }

    private final Command staffChat = command("staffchat", "sc");
    private final Command ban = command("ban");
    private final List<Command> commands = List.of(this.staffChat, this.ban);

    private Optional<Command> find(String label) {
        return CommandManager.find(this.commands, label, "hub");
    }

    @Test
    void findsByNameOrAliasIgnoringCase() {
        assertEquals(Optional.of(this.staffChat), find("StaffChat"));
        assertEquals(Optional.of(this.staffChat), find("SC"));
        assertEquals(Optional.of(this.ban), find("ban"));
    }

    @Test
    void findsPrefixedNamesAndAliases() {
        assertEquals(Optional.of(this.staffChat), find("hub:staffchat"));
        assertEquals(Optional.of(this.staffChat), find("HUB:sc"));
    }

    @Test
    void ignoresOtherPrefixesAndUnknownNames() {
        assertEquals(Optional.empty(), find("minecraft:ban"));
        assertEquals(Optional.empty(), find("hub:other"));
        assertEquals(Optional.empty(), find("other"));
    }

}
