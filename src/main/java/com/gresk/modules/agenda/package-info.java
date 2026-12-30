/** Lo que una promotora tiene que hacer y cuándo, y mantenerlo al día con su calendario de Google o de Outlook. */
@ApplicationModule(id = "agenda", allowedDependencies = {"shared", "event :: api", "promoter :: api"})
package com.gresk.modules.agenda;

import org.springframework.modulith.ApplicationModule;
