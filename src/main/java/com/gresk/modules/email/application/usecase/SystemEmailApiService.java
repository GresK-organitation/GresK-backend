package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.api.SystemEmailApi;
import com.gresk.modules.email.domain.port.out.SystemEmailSenderPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SystemEmailApiService implements SystemEmailApi {

    private final SystemEmailSenderPort sender;

    @Override
    public void send(String to, String subject, String body) {
        sender.send(to, subject, body);
    }
}
