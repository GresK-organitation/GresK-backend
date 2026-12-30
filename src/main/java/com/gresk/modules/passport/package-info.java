/**
 * El pasaporte de cada fan. Guarda un sello por concierto al que ha entrado, calcula su nivel y sus insignias, y gestiona el
 * acceso anticipado que las promotoras dan a los niveles altos.
 */
@ApplicationModule(id = "passport", allowedDependencies = {"shared", "event :: api", "ticket :: api", "ticket :: event"})
package com.gresk.modules.passport;

import org.springframework.modulith.ApplicationModule;
