/** Que una gira salga bien por el camino: quién va, cómo viaja, dónde duerme y a quién se llama si algo falla. */
@ApplicationModule(id = "logistics", allowedDependencies = {"shared", "artist :: api", "booking :: api"})
package com.gresk.modules.logistics;

import org.springframework.modulith.ApplicationModule;
