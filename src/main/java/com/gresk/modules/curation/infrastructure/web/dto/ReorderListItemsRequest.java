package com.gresk.modules.curation.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record ReorderListItemsRequest(@Schema(description = "Todos los elementos de la lista, en el orden nuevo") @NotEmpty @Size(max = 200)
                                      List<@NotNull UUID> itemIds) {}
