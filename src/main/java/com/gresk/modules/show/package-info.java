/** El expediente interno de cada concierto de una promotora, de la idea a la liquidación. */
@ApplicationModule(id = "show", allowedDependencies = {"shared", "event :: api", "venue :: api"})
package com.gresk.modules.show;

import org.springframework.modulith.ApplicationModule;
