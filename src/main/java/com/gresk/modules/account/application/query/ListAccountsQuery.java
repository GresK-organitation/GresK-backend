package com.gresk.modules.account.application.query;

import com.gresk.shared.domain.PageQuery;

/** Filtros de los listados de administración. {@code city} y {@code status} en blanco no filtran. */
public record ListAccountsQuery(String city, String status, PageQuery page) {}
