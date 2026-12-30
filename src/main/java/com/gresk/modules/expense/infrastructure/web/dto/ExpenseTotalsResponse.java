package com.gresk.modules.expense.infrastructure.web.dto;

import java.math.BigDecimal;

public record ExpenseTotalsResponse(BigDecimal budget, BigDecimal actual, BigDecimal estimated, BigDecimal paid, BigDecimal pending,
                                    BigDecimal fixedCosts, BigDecimal variableCosts, int missing, int toReview, int unpaid) {}
