/** Las fechas que una promotora reserva para sus artistas, desde la primera opción hasta que se confirman o se caen. */
@ApplicationModule(id = "booking", allowedDependencies = {"shared", "artist :: api"})
package com.gresk.modules.booking;

import org.springframework.modulith.ApplicationModule;
