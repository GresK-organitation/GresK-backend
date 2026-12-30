/** La ficha de cada concierto (qué, cuándo, dónde, a qué precio y con cuántas plazas) y las reglas para venderlo. */
@ApplicationModule(id = "event", allowedDependencies = {"shared", "artist :: api", "promoter :: api", "venue :: api"})
package com.gresk.modules.event;

import org.springframework.modulith.ApplicationModule;
