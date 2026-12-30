package com.gresk.modules.journal.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record SuggestedCriteriaResponse(@Schema(example = "[\"Luces\", \"Sonido\"]") List<String> suggestions) {}
