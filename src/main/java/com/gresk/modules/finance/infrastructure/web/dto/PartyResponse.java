package com.gresk.modules.finance.infrastructure.web.dto;

/** Una de las partes de una factura. Puede faltar cualquier dato. */
public record PartyResponse(String name, String taxId, String address, String country, String email) {}
