package com.gresk.modules.artist.infrastructure.web.dto.roster;

import com.gresk.modules.artist.domain.model.roster.ContactRole;

import java.util.UUID;

/** @param email {@code null} si no se ha indicado. Los datos de facturación, en ese caso, van vacíos */
public record RosterMemberResponse(UUID id, UUID artistId, String name, ContactRole role, String phone, String email,
                                   String billingLegalName, String billingTaxId, String billingAddress, String billingIban,
                                   boolean primary, boolean active) {}
