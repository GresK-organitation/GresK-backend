/** Que la promotora vea junto lo que en la aplicación está repartido por módulos. */
@ApplicationModule(id = "overview", allowedDependencies = {
        "shared",
        "agenda :: api",
        "artist :: api",
        "contract :: api",
        "email :: api",
        "event :: api",
        "finance :: api",
        "rider :: api",
        "show :: api",
        "ticket :: api"})
package com.gresk.modules.overview;

import org.springframework.modulith.ApplicationModule;
