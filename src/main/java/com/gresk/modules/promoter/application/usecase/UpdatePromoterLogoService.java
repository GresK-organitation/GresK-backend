package com.gresk.modules.promoter.application.usecase;

import com.gresk.modules.promoter.application.port.in.UpdatePromoterLogoUseCase;
import com.gresk.modules.promoter.domain.exception.PromoterNotFoundException;
import com.gresk.modules.promoter.domain.model.Promoter;
import com.gresk.modules.promoter.domain.port.out.PromoterRepository;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.port.out.ImageStoragePort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.util.UUID;

/** Sube la imagen fuera de la transacción y la borra si el perfil no se puede guardar. */
@Service
@RequiredArgsConstructor
public class UpdatePromoterLogoService implements UpdatePromoterLogoUseCase {

    private static final String LOGOS = "promoters/logos";

    private final PromoterRepository promoters;
    private final ImageStoragePort images;
    private final TransactionOperations transaction;

    @Override
    public void execute(UUID promoterId, FileUpload file) {
        PromoterId id = PromoterId.of(promoterId);
        if (!promoters.existsById(id)) throw new PromoterNotFoundException(id);
        images.uploadThen(file, LOGOS, logo -> {
            transaction.executeWithoutResult(status -> save(id, logo));
            return logo;
        });
    }

    private void save(PromoterId id, AssetId logo) {
        Promoter promoter = promoters.findById(id).orElseThrow(() -> new PromoterNotFoundException(id));
        promoter.updateLogo(logo);
        promoters.save(promoter);
    }
}
