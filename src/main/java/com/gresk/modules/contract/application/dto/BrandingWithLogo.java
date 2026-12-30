package com.gresk.modules.contract.application.dto;

import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.Logo;

/** @param logo {@code null} si no ha subido ninguno */
public record BrandingWithLogo(CompanyBranding branding, Logo logo) {}
