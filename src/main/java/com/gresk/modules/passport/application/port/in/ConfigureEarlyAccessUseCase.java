package com.gresk.modules.passport.application.port.in;

import com.gresk.modules.passport.application.command.ConfigureEarlyAccessCommand;

/** Una promotora decide quién puede entrar antes a la venta de su evento, y cuántos. */
public interface ConfigureEarlyAccessUseCase {

    void execute(ConfigureEarlyAccessCommand command);
}
