package com.gresk.modules.email.infrastructure.persistence.mapper;

import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.model.valueobject.GmailStatus;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.modules.email.domain.model.valueobject.MailLabel;
import com.gresk.modules.email.infrastructure.adapter.gmail.GmailTokenCipher;
import com.gresk.modules.email.infrastructure.persistence.entity.GmailAccountEntity;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** Cifra las credenciales al guardarlas y las descifra al leerlas. */
@Slf4j
@Component
@RequiredArgsConstructor
public class GmailAccountEntityMapper {

    private final GmailTokenCipher cipher;

    public GmailAccountEntity toEntity(GmailAccount source) {
        return GmailAccountEntity.builder()
                .promoterId(source.getPromoterId().value())
                .gmailAddress(source.getGmailAddress())
                .accessToken(cipher.encrypt(source.getTokens().accessToken()))
                .refreshToken(cipher.encrypt(source.getTokens().refreshToken()))
                .tokenExpiry(source.getTokens().expiresAt())
                .status(source.getStatus())
                .lastHistoryId(source.getLastHistoryId())
                .notifiedHistoryId(source.getNotifiedHistoryId())
                .watchExpiresAt(source.getWatchExpiresAt())
                .lastSyncedAt(source.getLastSyncedAt())
                .syncingUntil(source.getSyncingUntil())
                .lastError(source.getLastError())
                .labelId(source.getLabel() == null ? null : source.getLabel().id())
                .labelName(source.getLabel() == null ? null : source.getLabel().name())
                .connectedAt(source.getConnectedAt())
                .build();
    }

    /** Si las credenciales se cifraron con otra clave, la cuenta es como una sin permiso: hay que volver a conectarla. */
    public GmailAccount toDomain(GmailAccountEntity entity) {
        GmailTokens tokens;
        GmailStatus status = entity.getStatus();
        try {
            tokens = new GmailTokens(cipher.decrypt(entity.getAccessToken()), cipher.decrypt(entity.getRefreshToken()), entity.getTokenExpiry());
        } catch (IllegalStateException e) {
            log.warn("No se pueden leer las credenciales de Gmail de la promotora {}", entity.getPromoterId());
            tokens = new GmailTokens("", "", null);
            status = GmailStatus.EXPIRED;
        }
        return GmailAccount.reconstitute()
                .promoterId(PromoterId.of(entity.getPromoterId()))
                .gmailAddress(entity.getGmailAddress())
                .tokens(tokens)
                .status(status)
                .lastHistoryId(entity.getLastHistoryId())
                .notifiedHistoryId(entity.getNotifiedHistoryId())
                .watchExpiresAt(entity.getWatchExpiresAt())
                .lastSyncedAt(entity.getLastSyncedAt())
                .syncingUntil(entity.getSyncingUntil())
                .lastError(entity.getLastError())
                .label(entity.getLabelId() == null ? null : new MailLabel(entity.getLabelId(), entity.getLabelName()))
                .connectedAt(entity.getConnectedAt())
                .build();
    }
}
