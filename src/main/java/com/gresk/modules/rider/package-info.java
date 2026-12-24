/** Lo que cada artista necesita para tocar, en técnica y en hospitalidad, y qué falta por confirmar en cada concierto. */
@ApplicationModule(id = "rider", allowedDependencies = {"shared", "artist :: api", "email :: api", "event :: api"})
package com.gresk.modules.rider;

import org.springframework.modulith.ApplicationModule;
