package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.application.dto.BrandingWithLogo;
import com.gresk.modules.contract.domain.model.valueobject.Logo;

import java.util.UUID;

/** La marca de la promotora: la llevan sus contratos nuevos; los que ya existen conservan la suya. */
public interface BrandingUseCase {

    BrandingWithLogo find(UUID promoterId);

    /**
     * @param accentColor {@code #RRGGBB}, o {@code null} para negro
     * @param footerText  {@code null} para no llevar pie
     */
    BrandingWithLogo save(UUID promoterId, String accentColor, String footerText, boolean removeLogo);

    /** Un PNG o JPG de hasta 500 KB. */
    BrandingWithLogo uploadLogo(UUID promoterId, byte[] content);

    /** Uno de sus logos, aunque ya no sea el actual: los contratos antiguos lo siguen usando. */
    Logo getLogo(UUID logoId, UUID promoterId);
}
