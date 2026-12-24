/** La cartera de artistas de cada promotora, con todo lo que necesita para contratarlos, moverlos y darlos a conocer. */
@ApplicationModule(id = "artist", allowedDependencies = {"shared", "promoter :: api"})
package com.gresk.modules.artist;

import org.springframework.modulith.ApplicationModule;
