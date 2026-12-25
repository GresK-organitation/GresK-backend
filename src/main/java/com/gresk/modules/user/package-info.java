/** El perfil de cada fan (quién es, qué le gusta, cuántos puntos lleva) y lo que se le recomienda por ello. */
@ApplicationModule(id = "user", allowedDependencies = {"shared", "account :: event", "artist :: api", "event :: api"})
package com.gresk.modules.user;

import org.springframework.modulith.ApplicationModule;
