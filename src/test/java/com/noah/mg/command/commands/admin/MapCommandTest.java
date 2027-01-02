package com.noah.mg.command.commands.admin;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapCommandTest {

    private static List<String> complete(String... args) {
        return MapCommand.completions(args, List.of("secret"), List.of("Steve"));
    }

    @Test
    void completesSubcommands() {
        assertEquals(List.of("points", "print"), complete("p"));
        assertEquals(List.of("add", "clear"), complete("points", ""));
    }

    @Test
    void completesPointGroupsTheGamesReadAndTheOnesInTheDraft() {
        assertEquals(List.of("spawns", "zombie", "basic", "center", "legend", "secret"), complete("points", "add", ""));
        assertEquals(List.of("spawns", "secret"), complete("points", "clear", "s"));
    }

    @Test
    void completesAuthorsToRemove() {
        assertEquals(List.of("Steve"), complete("authors", "remove", "st"));
        assertEquals(List.of(), complete("authors", "add", ""));
    }

}
