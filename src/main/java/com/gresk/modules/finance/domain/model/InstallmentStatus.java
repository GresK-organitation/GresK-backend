package com.gresk.modules.finance.domain.model;

/** Un plazo vencido sigue siendo {@code PENDING}: quien lo enseña lo compara con la fecha de hoy. */
public enum InstallmentStatus {
    PENDING,
    PAID,
    CANCELLED
}
