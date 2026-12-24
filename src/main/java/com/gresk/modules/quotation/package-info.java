/**
 * Decir a la promotora cuánto le va a costar montar un concierto, a partir del rider del artista y de los precios de sus
 * proveedores.
 */
@ApplicationModule(id = "quotation", allowedDependencies = {"shared", "event :: api", "rider :: api", "supplier :: api"})
package com.gresk.modules.quotation;

import org.springframework.modulith.ApplicationModule;
