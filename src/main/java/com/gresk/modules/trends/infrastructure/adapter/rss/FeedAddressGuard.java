package com.gresk.modules.trends.infrastructure.adapter.rss;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.InetAddress;
import java.net.URI;

/**
 * Impide que un feed apunte dentro de nuestra red (por ejemplo, a la base de datos o a los metadatos del proveedor de nube), tanto en la
 * dirección que registra el admin como en las redirecciones de su servidor.
 */
@Component
class FeedAddressGuard {

    /** @throws IOException si no es una web pública o no se encuentra */
    void check(URI address) throws IOException {
        if (!"https".equalsIgnoreCase(address.getScheme()) && !"http".equalsIgnoreCase(address.getScheme()) || address.getHost() == null) {
            throw new IOException("Not a web address");
        }
        for (InetAddress resolved : InetAddress.getAllByName(address.getHost())) {
            if (!isPublic(resolved)) throw new IOException("The feed address is not public");
        }
    }

    static boolean isPublic(InetAddress address) {
        if (address.isLoopbackAddress() || address.isAnyLocalAddress() || address.isLinkLocalAddress() || address.isSiteLocalAddress()
                || address.isMulticastAddress()) return false;
        byte[] bytes = address.getAddress();
        boolean uniqueLocal = bytes.length == 16 && (bytes[0] & 0xFE) == 0xFC;                        // fc00::/7
        boolean carrierNat = bytes.length == 4 && bytes[0] == 100 && (bytes[1] & 0xC0) == 64;         // 100.64.0.0/10
        boolean thisNetwork = bytes.length == 4 && bytes[0] == 0;                                     // 0.0.0.0/8
        return !uniqueLocal && !carrierNat && !thisNetwork;
    }
}
