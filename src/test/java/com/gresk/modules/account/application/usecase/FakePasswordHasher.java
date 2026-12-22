package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.domain.port.out.PasswordHasherPort;

/** El «hash» es la contraseña con un prefijo; {@code old:} es uno hecho con un coste menor que el actual. */
class FakePasswordHasher implements PasswordHasherPort {

    int simulated;

    @Override
    public String hash(String rawPassword) {
        return "hash:" + rawPassword;
    }

    @Override
    public boolean matches(String rawPassword, String hashedPassword) {
        return hashedPassword.substring(hashedPassword.indexOf(':') + 1).equals(rawPassword);
    }

    @Override
    public void simulateMatch(String rawPassword) {
        simulated++;
    }

    @Override
    public boolean needsRehash(String hashedPassword) {
        return hashedPassword.startsWith("old:");
    }
}
