/** Que la gente encuentre artistas que aún no conoce, cerca o lejos, y pueda pedir que vengan a su ciudad. */
@ApplicationModule(id = "discovery", allowedDependencies = {"shared", "artist :: api", "event :: api", "review :: api", "user :: api"})
package com.gresk.modules.discovery;

import org.springframework.modulith.ApplicationModule;
