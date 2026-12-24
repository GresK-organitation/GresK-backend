/**
 * Los creadores (promotoras, sellos, periodistas, artistas locales y medios), lo que recomiendan a sus seguidores y qué ventas
 * traen esas recomendaciones.
 */
@ApplicationModule(id = "tastemaker", allowedDependencies = {"shared", "account :: api", "artist :: api", "event :: api", "promoter :: api", "ticket :: event"})
package com.gresk.modules.tastemaker;

import org.springframework.modulith.ApplicationModule;
