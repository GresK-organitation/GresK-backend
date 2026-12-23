package com.gresk.modules.rider.application.dto;

import com.gresk.modules.rider.domain.model.Rider;

/** Un rider y su PDF. */
public record RiderPdf(Rider rider, byte[] content) {}
