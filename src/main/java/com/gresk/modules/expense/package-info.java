/** Lo que de verdad cuesta una producción: los gastos apuntados, el caché de los artistas, sus pagos y el cierre. */
@ApplicationModule(id = "expense", allowedDependencies = {
        "shared",
        "contract :: api",
        "email :: api",
        "event :: api",
        "finance :: api",
        "show :: api",
        "ticket :: api"})
package com.gresk.modules.expense;

import org.springframework.modulith.ApplicationModule;
