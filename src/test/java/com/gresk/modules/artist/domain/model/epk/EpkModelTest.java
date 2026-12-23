package com.gresk.modules.artist.domain.model.epk;

import com.gresk.modules.artist.domain.exception.epk.EpkAssetVersionNotFoundException;
import com.gresk.modules.artist.domain.exception.epk.EpkShareLinkExpiredException;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.AssetId;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EpkModelTest {

    private static final EpkAsset ASSET = EpkAsset.create(ArtistId.generate(), PromoterId.generate(), EpkAssetType.LOGO_VECTOR, "Logo",
            AssetId.of("a"), " ", null, 10, "ana");

    private static EpkShareLink link(Integer maxDownloads) {
        return EpkShareLink.issue(ASSET.getId(), 1, ASSET.getPromoterId(), Duration.ofHours(1), maxDownloads, "ana");
    }

    @Test
    void unaVersionSinNombreNiTipoLlevaUnosPorDefecto() {
        assertThat(ASSET.currentVersion().fileName()).isEqualTo("archivo");
        assertThat(ASSET.currentVersion().mimeType()).isEqualTo("application/octet-stream");
        assertThatThrownBy(() -> ASSET.findVersion(2)).isInstanceOf(EpkAssetVersionNotFoundException.class);
    }

    @Test
    void elEnlaceSinLimiteSoloCaducaConElTiempo() {
        EpkShareLink link = link(null);
        link.registerDownload(Instant.now());
        link.registerDownload(Instant.now());

        assertThat(link.getDownloadCount()).isEqualTo(2);
        assertThatThrownBy(() -> link.registerDownload(Instant.now().plus(Duration.ofHours(2))))
                .isInstanceOf(EpkShareLinkExpiredException.class);
    }

    @Test
    void cadaEnlaceTieneUnTokenDistinto() {
        assertThat(link(1).getToken()).hasSize(32).isNotEqualTo(link(1).getToken());
    }
}
