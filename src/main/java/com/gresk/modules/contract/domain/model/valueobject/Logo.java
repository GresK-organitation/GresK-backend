package com.gresk.modules.contract.domain.model.valueobject;

import java.util.UUID;

public record Logo(UUID id, UUID promoterId, byte[] content, String contentType) {}
