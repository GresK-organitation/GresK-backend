package com.gresk.modules.artist.application.command.roster;

import java.util.UUID;

public record AddRosterMemberCommand(UUID artistId, UUID promoterId, RosterContactData contact, boolean primary) {}
