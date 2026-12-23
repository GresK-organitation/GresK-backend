package com.gresk.modules.contract.api;

/** Los datos fiscales de una promotora. Puede faltar cualquiera. */
public record CompanyProfileView(String name, String taxId, String address, String country, String email) {}
