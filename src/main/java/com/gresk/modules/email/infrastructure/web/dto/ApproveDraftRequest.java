package com.gresk.modules.email.infrastructure.web.dto;

import jakarta.validation.constraints.Size;

/** @param editedBody lo que se envía en lugar del borrador; sin él se envía tal cual */
public record ApproveDraftRequest(@Size(max = 20000) String editedBody) {}
