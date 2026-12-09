package com.gresk.modules.passport.application.dto;

import com.gresk.modules.passport.domain.model.CulturalBadge;
import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.model.Stamp;

import java.util.List;

public record PassportView(DigitalPassport passport, List<Stamp> stamps, List<CulturalBadge> badges) {}
