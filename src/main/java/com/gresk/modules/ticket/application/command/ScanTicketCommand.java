package com.gresk.modules.ticket.application.command;

import java.util.UUID;

public record ScanTicketCommand(UUID ticketId, UUID promoterId) {}
