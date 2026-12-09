package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.event.EmailReceivedEvent;
import com.gresk.modules.email.domain.exception.InvalidEmailStateException;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.ProcessingStatus;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReprocessEmailUseCaseTest {

    private final UUID promoter = UUID.randomUUID();
    private EmailMessageRepositoryPort repository;
    private GetEmailDetailUseCase getEmailDetail;
    private ApplicationEventPublisher publisher;
    private ReprocessEmailUseCase useCase;
    private EmailMessage email;

    @BeforeEach
    void setUp() {
        repository = mock(EmailMessageRepositoryPort.class);
        getEmailDetail = mock(GetEmailDetailUseCase.class);
        publisher = mock(ApplicationEventPublisher.class);
        useCase = new ReprocessEmailUseCase(repository, getEmailDetail, publisher);
        email = EmailMessage.receive(PromoterId.of(promoter), "ext-1", "t-1", "a@b.com", null,
                List.of(), "Liquidación", "Adjunto liquidación", null, null, Instant.now());
        when(getEmailDetail.execute(any(), any())).thenReturn(email);
        when(repository.save(any(EmailMessage.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void unEmailMuertoVuelveAPendienteConLosIntentosAcero() {
        for (int i = 0; i < 3; i++) { email.markProcessing(); email.markFailed(3, "API key no configurada"); }
        assertEquals(ProcessingStatus.DEAD_LETTER, email.getProcessingStatus());
        assertEquals("API key no configurada", email.getLastError());

        EmailMessage result = useCase.execute(UUID.randomUUID(), promoter);

        assertEquals(ProcessingStatus.PENDING, result.getProcessingStatus());
        assertEquals(0, result.getProcessingAttempts());
        assertNull(result.getLastError());
        verify(publisher).publishEvent(any(EmailReceivedEvent.class));
    }

    @Test
    void unEmailPendienteNoSePuedeReprocesar() {
        assertThrows(InvalidEmailStateException.class, () -> useCase.execute(UUID.randomUUID(), promoter));
        verify(publisher, never()).publishEvent(any());
    }
}
