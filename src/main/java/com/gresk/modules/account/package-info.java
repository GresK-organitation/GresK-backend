/**
 * Quién puede entrar en GresK y con qué rol. No guarda nada del perfil: eso es de {@code user} (fans) y de {@code promoter}
 * (promotoras).
 */
@ApplicationModule(id = "account", allowedDependencies = {"shared"})
package com.gresk.modules.account;

import org.springframework.modulith.ApplicationModule;
