package com.gresk.modules.email.infrastructure.adapter.gmail;

import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.Gmail;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Clientes de Google con sus tiempos máximos. Las credenciales las renueva la aplicación, no el cliente. */
@Component
@RequiredArgsConstructor
class GmailClients {

    static final JsonFactory JSON = GsonFactory.getDefaultInstance();

    private final GmailProperties properties;
    private final HttpTransport transport = new NetHttpTransport();

    Gmail forTokens(GmailTokens tokens) {
        return new Gmail.Builder(transport, JSON, request -> {
            withTimeouts(request);
            request.getHeaders().setAuthorization("Bearer " + tokens.accessToken());
        }).setRootUrl(properties.apiUrl()).setApplicationName("GresK").build();
    }

    HttpTransport transport() {
        return transport;
    }

    void withTimeouts(HttpRequest request) {
        request.setConnectTimeout((int) properties.connectTimeout().toMillis());
        request.setReadTimeout((int) properties.readTimeout().toMillis());
    }
}
