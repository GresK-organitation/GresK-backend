package com.gresk.modules.show.application.command;

public record DuplicateShowCommand(String showId, String promoterId, String newName) {
}
