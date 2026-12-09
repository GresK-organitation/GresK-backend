package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.email.domain.port.out.EmailSenderPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.rider.domain.exception.RiderNotFoundException;
import com.gresk.modules.rider.domain.exception.RiderNotOwnedException;
import com.gresk.modules.rider.domain.model.RiderId;
import com.gresk.modules.rider.domain.model.TechnicalRider;
import com.gresk.modules.rider.domain.port.out.RiderRepositoryPort;
import com.gresk.shared.infrastructure.share.SendByEmailRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Envía el rider (PDF, enlace o ambos) desde el buzón de la promotora. */
@Service
@RequiredArgsConstructor
public class SendRiderByEmailUseCase {

    private final RiderRepositoryPort     riderRepository;
    private final GenerateRiderPdfUseCase pdf;
    private final GenerateShareLinkUseCase shareLink;
    private final EmailSenderPort         sender;

    @Value("${gresk.frontend.public-url}")
    private String publicUrl;

    @Transactional
    public void execute(String riderId, String promoterId, SendByEmailRequest request) {
        request.requireSomethingToSend();
        TechnicalRider rider = riderRepository.findById(RiderId.of(riderId))
                .orElseThrow(() -> new RiderNotFoundException(riderId));
        if (!rider.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new RiderNotOwnedException(riderId);
        }

        String message = request.message();
        if (request.includeLink()) {
            String token = shareLink.open(rider, request.expiresInDays());
            message += "\n\nPuedes ver el rider aquí: " + publicUrl + "/riders/public/" + token + "?riderId=" + riderId;
        }
        List<EmailSenderPort.OutgoingAttachment> attachments = request.attachPdf()
                ? List.of(new EmailSenderPort.OutgoingAttachment(
                        "rider-" + rider.getName().replaceAll("[^\\p{L}\\p{N} _-]", "").trim() + ".pdf",
                        "application/pdf", pdf.execute(riderId, promoterId)))
                : List.of();

        sender.send(new EmailSenderPort.OutgoingEmail(rider.getPromoterId(), request.to(), request.subject(),
                message, null, null, null, attachments));
    }
}
