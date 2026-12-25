/** Quién sigue a quién entre los fans y quién puede ver la actividad de cada cuenta. */
@ApplicationModule(id = "social", allowedDependencies = {"shared", "user :: api"})
package com.gresk.modules.social;

import org.springframework.modulith.ApplicationModule;
