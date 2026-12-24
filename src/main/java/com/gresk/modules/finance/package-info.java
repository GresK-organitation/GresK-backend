/**
 * El dinero de un concierto. Cuánto se presupuesta, qué factura la promotora, qué le facturan sus proveedores y cuánto cobra el
 * artista. Los gastos reales de una producción los lleva {@code expense}.
 */
@ApplicationModule(id = "finance", allowedDependencies = {"shared", "contract :: api", "event :: api", "ticket :: api"})
package com.gresk.modules.finance;

import org.springframework.modulith.ApplicationModule;
