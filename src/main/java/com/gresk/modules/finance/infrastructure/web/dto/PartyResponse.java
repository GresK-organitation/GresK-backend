package com.gresk.modules.finance.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Una de las partes de una factura. Puede faltar cualquier dato. */
@Schema(name = "InvoicePartyResponse")
public record PartyResponse(String name, String taxId, String address, String country, String email) {}
