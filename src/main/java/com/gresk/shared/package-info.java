/** Lo común a todos los módulos: identificadores, value objects, excepciones y la plataforma técnica. No usa ninguno. */
@ApplicationModule(id = "shared", type = ApplicationModule.Type.OPEN, allowedDependencies = {})
package com.gresk.shared;

import org.springframework.modulith.ApplicationModule;
