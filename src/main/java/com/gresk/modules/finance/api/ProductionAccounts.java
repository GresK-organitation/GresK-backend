package com.gresk.modules.finance.api;

import java.math.BigDecimal;
import java.util.List;

/**
 * Las cuentas de una producción según su registro de gastos.
 *
 * @param closing con qué cifras se cerró; {@code null} si sigue abierta
 */
public record ProductionAccounts(List<ProductionCost> costs, Closing closing) {

    /** Los ingresos y los gastos que se dieron por buenos al cerrarla, sin IVA. */
    public record Closing(BigDecimal revenue, BigDecimal costs) {}
}
