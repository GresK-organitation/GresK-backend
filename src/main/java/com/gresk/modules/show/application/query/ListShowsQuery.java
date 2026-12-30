package com.gresk.modules.show.application.query;

import com.gresk.modules.show.domain.model.ShowStatus;
import com.gresk.shared.domain.PageQuery;

import java.util.UUID;

/** @param status {@code null} para todas */
public record ListShowsQuery(UUID promoterId, ShowStatus status, PageQuery page) {}
