package com.gresk.modules.artist.application.command.roster;

import java.util.UUID;

public record UpdateRosterMemberCommand(UUID artistId, UUID rosterMemberId, UUID promoterId, RosterContactData contact,
                                        boolean primary, boolean active) {}
