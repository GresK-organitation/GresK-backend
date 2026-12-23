package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.email.api.MailAttachment;
import com.gresk.modules.email.api.PromoterMailboxApi;
import com.gresk.modules.rider.application.dto.RiderPdf;
import com.gresk.modules.rider.application.port.in.GenerateRiderPdfUseCase;
import com.gresk.modules.rider.application.port.in.GetRiderUseCase;
import com.gresk.modules.rider.application.port.in.SendRiderByEmailUseCase;
import com.gresk.modules.rider.application.port.in.ShareRiderUseCase;
import com.gresk.shared.domain.share.DocumentDelivery;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Sin transacción: Gmail puede tardar. Si el correo no sale, el enlace que se haya creado se queda, sin repartir.
 */
@Service
public class SendRiderByEmailService implements SendRiderByEmailUseCase {

    private final GetRiderUseCase getRider;
    private final ShareRiderUseCase shareRider;
    private final GenerateRiderPdfUseCase generatePdf;
    private final PromoterMailboxApi mailbox;
    private final String publicUrl;

    public SendRiderByEmailService(GetRiderUseCase getRider, ShareRiderUseCase shareRider, GenerateRiderPdfUseCase generatePdf,
                                   PromoterMailboxApi mailbox, @Value("${gresk.frontend.public-url}") String publicUrl) {
        this.getRider = getRider;
        this.shareRider = shareRider;
        this.generatePdf = generatePdf;
        this.mailbox = mailbox;
        this.publicUrl = publicUrl;
    }

    @Override
    public void execute(UUID riderId, UUID promoterId, DocumentDelivery delivery) {
        getRider.execute(riderId, promoterId);
        List<MailAttachment> attachments = delivery.attachPdf() ? List.of(attachment(generatePdf.execute(riderId, promoterId))) : List.of();
        String message = delivery.message();
        if (delivery.includeLink()) {
            String token = shareRider.open(riderId, promoterId, delivery.expiresInDays()).getShareToken();
            message += "\n\nPuedes ver el rider aquí: " + publicUrl + "/riders/public/" + token + "?riderId=" + riderId;
        }
        mailbox.send(promoterId, delivery.to(), delivery.subject(), message, attachments);
    }

    private static MailAttachment attachment(RiderPdf pdf) {
        String name = pdf.rider().getSheet().name().replaceAll("[^\\p{L}\\p{N} _-]", "").trim();
        return new MailAttachment("rider-" + name + ".pdf", "application/pdf", pdf.content());
    }
}
