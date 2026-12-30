/** Las valoraciones de los conciertos y la confianza que merece cada una. */
@ApplicationModule(id = "review", allowedDependencies = {"shared", "artist :: api", "event :: api", "social :: api", "ticket :: api", "user :: api"})
package com.gresk.modules.review;

import org.springframework.modulith.ApplicationModule;
