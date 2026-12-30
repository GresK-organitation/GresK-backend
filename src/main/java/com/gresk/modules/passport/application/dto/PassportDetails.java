package com.gresk.modules.passport.application.dto;

import com.gresk.modules.passport.domain.model.CulturalBadge;
import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.model.Stamp;

import java.util.List;

/** El pasaporte con sus sellos activos y sus insignias, lo último primero. */
public record PassportDetails(DigitalPassport passport, List<Stamp> stamps, List<CulturalBadge> badges) {}
