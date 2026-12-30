/** Resumir en seis dimensiones cómo vive cada persona la música en directo, a partir de lo que documenta. */
@ApplicationModule(id = "musicdna", allowedDependencies = {"shared", "event :: api", "journal :: event", "review :: event", "social :: api", "ticket :: api", "user :: api"})
package com.gresk.modules.musicdna;

import org.springframework.modulith.ApplicationModule;
