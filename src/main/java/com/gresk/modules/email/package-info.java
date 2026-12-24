/**
 * Leer el Gmail de cada promotora, decir de qué va cada correo y a qué producción pertenece, y preparar respuestas que solo
 * salen si ella las aprueba.
 */
@ApplicationModule(id = "email", allowedDependencies = {"shared", "event :: api", "show :: api"})
package com.gresk.modules.email;

import org.springframework.modulith.ApplicationModule;
