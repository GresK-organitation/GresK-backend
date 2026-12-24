/**
 * Los contratos de cada promotora, desde el primer borrador hasta el PDF firmado, y la prueba de lo que ha pasado con cada uno.
 */
@ApplicationModule(id = "contract", allowedDependencies = {
        "shared",
        "agenda :: api",
        "artist :: api",
        "email :: api",
        "event :: api",
        "rider :: api",
        "show :: api"})
package com.gresk.modules.contract;

import org.springframework.modulith.ApplicationModule;
