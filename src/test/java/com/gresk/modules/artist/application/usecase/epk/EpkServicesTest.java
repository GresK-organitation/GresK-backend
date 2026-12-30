package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.command.epk.AddEpkAssetVersionCommand;
import com.gresk.modules.artist.application.command.epk.GenerateEpkShareLinkCommand;
import com.gresk.modules.artist.application.command.epk.UploadEpkAssetCommand;
import com.gresk.modules.artist.application.usecase.Artists;
import com.gresk.modules.artist.application.usecase.InMemoryArtists;
import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.exception.epk.EpkAssetArchivedException;
import com.gresk.modules.artist.domain.exception.epk.EpkAssetNotFoundException;
import com.gresk.modules.artist.domain.exception.epk.EpkAssetVersionNotFoundException;
import com.gresk.modules.artist.domain.exception.epk.EpkShareLinkExpiredException;
import com.gresk.modules.artist.domain.exception.epk.EpkShareLinkNotFoundException;
import com.gresk.modules.artist.domain.exception.epk.EpkShareLinkRevokedException;
import com.gresk.modules.artist.domain.exception.profile.ArtistNotFoundException;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.modules.artist.domain.model.epk.EpkAssetType;
import com.gresk.modules.artist.domain.model.epk.EpkShareLink;
import com.gresk.modules.artist.domain.model.epk.EpkShareLinkId;
import com.gresk.modules.artist.domain.port.out.epk.EpkAssetRepository;
import com.gresk.modules.artist.domain.port.out.epk.EpkShareLinkRepository;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.port.out.RawFileStoragePort;
import com.gresk.shared.domain.valueobject.AssetId;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Duration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EpkServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final FileUpload PDF = new FileUpload("dosier.pdf", "application/pdf", new byte[]{1, 2, 3});

    private final InMemoryArtists artists = new InMemoryArtists();
    private final Map<EpkAssetId, EpkAsset> assets = new LinkedHashMap<>();
    private final Map<EpkShareLinkId, EpkShareLink> links = new HashMap<>();
    private final Set<String> files = new LinkedHashSet<>();

    private final EpkAssetRepository assetRepository = new EpkAssetRepository() {
        @Override
        public EpkAsset save(EpkAsset asset) {
            assets.put(asset.getId(), asset);
            return asset;
        }

        @Override
        public Optional<EpkAsset> findById(EpkAssetId id) {
            return Optional.ofNullable(assets.get(id));
        }

        @Override
        public List<EpkAsset> findByArtistId(ArtistId artistId) {
            return assets.values().stream().filter(asset -> asset.getArtistId().equals(artistId)).toList();
        }
    };
    private final EpkShareLinkRepository linkRepository = new EpkShareLinkRepository() {
        @Override
        public EpkShareLink save(EpkShareLink link) {
            links.put(link.getId(), link);
            return link;
        }

        @Override
        public Optional<EpkShareLink> findById(EpkShareLinkId id) {
            return Optional.ofNullable(links.get(id));
        }

        @Override
        public Optional<EpkShareLink> findByTokenForUpdate(String token) {
            return links.values().stream().filter(link -> link.getToken().equals(token)).findFirst();
        }
    };
    private final RawFileStoragePort storage = new RawFileStoragePort() {
        @Override
        public AssetId upload(FileUpload file, String folder) {
            String id = folder + "/" + (files.size() + 1);
            files.add(id);
            return AssetId.of(id);
        }

        @Override
        public void delete(AssetId assetId) {
            files.remove(assetId.value());
        }

        @Override
        public String resolveUrl(AssetId assetId) {
            return "https://files.example/" + assetId.value();
        }
    };

    private final OwnedArtists owned = new OwnedArtists(artists);
    private final OwnedEpkAssets ownedAssets = new OwnedEpkAssets(owned, assetRepository);
    private final UploadEpkAssetService upload = new UploadEpkAssetService(owned, assetRepository, storage);
    private final AddEpkAssetVersionService addVersion =
            new AddEpkAssetVersionService(ownedAssets, assetRepository, storage, TransactionOperations.withoutTransaction());
    private final GenerateEpkShareLinkService share = new GenerateEpkShareLinkService(ownedAssets, linkRepository);
    private final RevokeEpkShareLinkService revoke = new RevokeEpkShareLinkService(ownedAssets, linkRepository);
    private final ResolvePublicEpkDownloadService download = new ResolvePublicEpkDownloadService(linkRepository, assetRepository, storage);

    private final UUID artist = artists.save(Artists.of(PROMOTER, "Mourn")).getId().value();

    private UUID uploaded() {
        return upload.execute(new UploadEpkAssetCommand(artist, PROMOTER, EpkAssetType.DOSSIER, " Dosier ", PDF)).getId().value();
    }

    private GenerateEpkShareLinkCommand sharing(UUID asset, UUID promoter, Integer version, Integer max) {
        return new GenerateEpkShareLinkCommand(artist, asset, promoter, version, Duration.ofHours(1), max);
    }

    @Test
    void subir_creaElMaterialConSuPrimeraVersion() {
        UUID id = uploaded();

        assertThat(new ListEpkAssetsService(owned, assetRepository).execute(artist, PROMOTER)).singleElement().satisfies(asset -> {
            assertThat(asset.getId().value()).isEqualTo(id);
            assertThat(asset.getLabel()).isEqualTo("Dosier");
            assertThat(asset.currentVersion().fileSizeBytes()).isEqualTo(3);
        });
        assertThatThrownBy(() -> upload.execute(new UploadEpkAssetCommand(artist, OTHER, EpkAssetType.LOGO_VECTOR, "Logo", PDF)))
                .isInstanceOf(ArtistNotFoundException.class);
        assertThat(files).as("al artista ajeno no se le sube nada").hasSize(1);
    }

    @Test
    void version_seAnadeSalvoSiEstaArchivado() {
        UUID id = uploaded();
        AddEpkAssetVersionCommand command = new AddEpkAssetVersionCommand(artist, id, PROMOTER, PDF);

        assertThat(addVersion.execute(command).currentVersion().versionNumber()).isEqualTo(2);
        new ArchiveEpkAssetService(ownedAssets, assetRepository).execute(artist, id, PROMOTER);
        assertThatThrownBy(() -> addVersion.execute(command)).isInstanceOf(EpkAssetArchivedException.class);
        assertThat(files).as("no se sube nada a un material archivado").hasSize(2);
    }

    @Test
    void enlace_descargaLaVersionPedidaOLaActual() {
        UUID id = uploaded();
        addVersion.execute(new AddEpkAssetVersionCommand(artist, id, PROMOTER, PDF));

        assertThat(share.execute(sharing(id, PROMOTER, null, null)).getVersionNumber()).isEqualTo(2);
        EpkShareLink first = share.execute(sharing(id, PROMOTER, 1, 1));
        assertThat(download.execute(first.getToken())).endsWith("/1");
        assertThatThrownBy(() -> download.execute(first.getToken())).isInstanceOf(EpkShareLinkExpiredException.class);
        assertThatThrownBy(() -> share.execute(sharing(id, PROMOTER, 9, null))).isInstanceOf(EpkAssetVersionNotFoundException.class);
        assertThatThrownBy(() -> share.execute(sharing(id, OTHER, null, null))).isInstanceOf(ArtistNotFoundException.class);
        assertThatThrownBy(() -> share.execute(sharing(UUID.randomUUID(), PROMOTER, null, null)))
                .isInstanceOf(EpkAssetNotFoundException.class);
        assertThatThrownBy(() -> download.execute("no-existe")).isInstanceOf(EpkShareLinkNotFoundException.class)
                .hasMessageNotContaining("no-existe");
    }

    @Test
    void retirar_soloPuedeSuPromotora() {
        EpkShareLink link = share.execute(sharing(uploaded(), PROMOTER, null, null));
        UUID linkId = link.getId().value();

        assertThatThrownBy(() -> revoke.execute(artist, linkId, OTHER)).isInstanceOf(EpkShareLinkNotFoundException.class);
        revoke.execute(artist, linkId, PROMOTER);
        assertThatThrownBy(() -> download.execute(link.getToken())).isInstanceOf(EpkShareLinkRevokedException.class);
    }
}
