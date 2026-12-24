package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.dto.ContractPdf;
import com.gresk.modules.contract.application.port.in.GenerateContractPdfUseCase;
import com.gresk.modules.contract.application.port.in.GetContractUseCase;
import com.gresk.modules.contract.application.port.in.SendContractByEmailUseCase;
import com.gresk.modules.contract.application.port.in.ShareContractUseCase;
import com.gresk.modules.contract.domain.exception.InvalidContractStatusTransitionException;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.email.api.MailAttachment;
import com.gresk.modules.email.api.PromoterMailboxApi;
import com.gresk.shared.domain.share.DocumentDelivery;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Sin transacción: Gmail puede tardar. Si el correo no sale, el contrato sigue en borrador; el enlace que se haya creado se queda, sin
 * repartir, y no enseña nada hasta que se envíe.
 */
@Service
public class SendContractByEmailService implements SendContractByEmailUseCase {

    private final GetContractUseCase getContract;
    private final ShareContractUseCase shareContract;
    private final GenerateContractPdfUseCase generatePdf;
    private final ContractDeliveries deliveries;
    private final PromoterMailboxApi mailbox;
    private final String publicUrl;

    public SendContractByEmailService(GetContractUseCase getContract, ShareContractUseCase shareContract,
                                      GenerateContractPdfUseCase generatePdf, ContractDeliveries deliveries, PromoterMailboxApi mailbox,
                                      @Value("${gresk.frontend.public-url}") String publicUrl) {
        this.getContract = getContract;
        this.shareContract = shareContract;
        this.generatePdf = generatePdf;
        this.deliveries = deliveries;
        this.mailbox = mailbox;
        this.publicUrl = publicUrl;
    }

    @Override
    public Contract execute(UUID contractId, UUID promoterId, DocumentDelivery delivery) {
        if (getContract.execute(contractId, promoterId).getStatus().isWithdrawn()) {
            throw new InvalidContractStatusTransitionException("Un contrato cancelado no se envía");
        }
        List<MailAttachment> attachments = delivery.attachPdf() ? List.of(attachment(generatePdf.execute(contractId, promoterId))) : List.of();
        String message = delivery.message();
        if (delivery.includeLink()) {
            String token = shareContract.open(contractId, promoterId, delivery.expiresInDays()).getShareToken();
            message += "\n\nPuedes ver el contrato aquí: " + publicUrl + "/contracts/public/" + token;
        }
        mailbox.send(promoterId, delivery.to(), delivery.subject(), message, attachments);
        return deliveries.record(contractId, promoterId, delivery.to());
    }

    private static MailAttachment attachment(ContractPdf pdf) {
        return new MailAttachment("contrato-" + pdf.contract().getReferenceNumber() + ".pdf", "application/pdf", pdf.content());
    }
}
