package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.shared.domain.valueobject.Money;

/** Lo que ha entrado por taquilla en un concierto: lo que se pagó por cada entrada, con su IVA. */
public record EventRevenue(Money grossBoxOffice, int ticketsSold) {}
