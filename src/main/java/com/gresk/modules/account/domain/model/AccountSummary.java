package com.gresk.modules.account.domain.model;

import com.gresk.shared.domain.AccountStatus;

import java.time.Instant;
import java.util.UUID;

/** Una cuenta vista por administración: su estado y el nombre y la ciudad de su perfil. */
public record AccountSummary(UUID id, String name, String email, String city, AccountStatus status, Instant createdAt) {}
