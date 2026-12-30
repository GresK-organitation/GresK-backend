/** Vender entradas y validarlas en la puerta sin vender de más ni dejar pasar dos veces la misma. */
@ApplicationModule(id = "ticket", allowedDependencies = {"shared", "event :: api", "event :: event"})
package com.gresk.modules.ticket;

import org.springframework.modulith.ApplicationModule;
