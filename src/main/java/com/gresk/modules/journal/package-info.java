/** El diario musical de cada fan, con sus fotos y vídeos, y lo que de él ve la gente que le sigue. */
@ApplicationModule(id = "journal", allowedDependencies = {"shared", "artist :: api", "event :: api", "social :: api", "user :: api"})
package com.gresk.modules.journal;

import org.springframework.modulith.ApplicationModule;
