/** Las listas con las que un fan junta reseñas y entradas de su diario, las comparte y sigue las de otros. */
@ApplicationModule(id = "curation", allowedDependencies = {"shared", "journal :: api", "review :: api", "social :: api"})
package com.gresk.modules.curation;

import org.springframework.modulith.ApplicationModule;
