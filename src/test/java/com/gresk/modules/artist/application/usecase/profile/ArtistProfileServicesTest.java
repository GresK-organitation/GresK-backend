package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.application.command.profile.SaveArtistCommand;
import com.gresk.modules.artist.application.dto.profile.ArtistWithSummary;
import com.gresk.modules.artist.application.usecase.Artists;
import com.gresk.modules.artist.application.usecase.InMemoryArtists;
import com.gresk.modules.artist.domain.exception.profile.ArtistAlreadyExistsException;
import com.gresk.modules.artist.domain.exception.profile.ArtistNotFoundException;
import com.gresk.modules.artist.domain.exception.profile.SpotifyProfileAlreadyLinkedException;
import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsReading;
import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import com.gresk.modules.artist.domain.model.metrics.SpotifyTrend;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistStatus;
import com.gresk.modules.artist.domain.model.profile.ArtistSummary;
import com.gresk.modules.artist.domain.model.profile.SpotifyArtistSuggestion;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistMetricsSnapshotRepository;
import com.gresk.modules.artist.domain.port.out.profile.ArtistSummaryRepository;
import com.gresk.modules.artist.domain.port.out.profile.SpotifyArtistSearchPort;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.support.FakeImageStorage;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ArtistProfileServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final FileUpload PHOTO = new FileUpload("foto.png", "image/png", new byte[]{1});

    private final InMemoryArtists artists = new InMemoryArtists();
    private final FakeImageStorage images = new FakeImageStorage();
    private final OwnedArtists owned = new OwnedArtists(artists);
    private final CreateArtistService create = new CreateArtistService(artists, new ArtistSheets(artists, images));
    private final UpdateArtistService edit = new UpdateArtistService(owned, artists, new ArtistSheets(artists, images),
            TransactionOperations.withoutTransaction());

    private static SaveArtistCommand command(UUID promoter, String contact, String spotifyId, FileUpload photo, String... genres) {
        return new SaveArtistCommand(promoter, "Mourn", "Barcelona", List.of(genres), photo, "Bio", ArtistStatus.AVAILABLE, "2k", null,
                null, contact, null, null, new SaveArtistCommand.SpotifyLink(spotifyId, "Mourn", null, null));
    }

    @Test
    void alta_guardaLaFotoYLosDatos() {
        Artist artist = create.execute(command(PROMOTER, "a@example.com", "sp1", PHOTO, "INDIE", "PUNK"));

        assertThat(artists.findById(artist.getId())).contains(artist);
        assertThat(artist.getGenres()).containsExactlyInAnyOrder(MusicGenre.INDIE, MusicGenre.PUNK);
        assertThat(artist.getTags()).isEmpty();
        assertThat(artist.getSpotifyProfile().isLinked()).isTrue();
        assertThat(images.stored()).containsExactly(artist.getImageAssetId().value());
    }

    @Test
    void alta_sinFotoNoSubeNada() {
        assertThat(create.execute(command(PROMOTER, "a@example.com", null, null, "INDIE")).getImageAssetId().isEmpty()).isTrue();
        assertThat(create.execute(command(PROMOTER, "b@example.com", null, new FileUpload("", null, new byte[0]), "INDIE"))
                .getImageAssetId().isEmpty()).isTrue();
        assertThat(images.uploads()).isZero();
    }

    @Test
    void alta_repetidaONoValidaNoSubeLaFoto() {
        create.execute(command(PROMOTER, "a@example.com", "sp1", null, "INDIE"));

        assertThatThrownBy(() -> create.execute(command(PROMOTER, " a@example.com ", null, PHOTO, "INDIE")))
                .isInstanceOf(ArtistAlreadyExistsException.class).hasMessageNotContaining("a@example.com");
        assertThatThrownBy(() -> create.execute(command(PROMOTER, "b@example.com", "sp1", PHOTO, "INDIE")))
                .isInstanceOf(SpotifyProfileAlreadyLinkedException.class);
        assertThatThrownBy(() -> create.execute(command(PROMOTER, "b@example.com", null, PHOTO, "NO_EXISTE")))
                .isInstanceOf(ValidationException.class);
        assertThat(images.uploads()).isZero();
        assertThat(create.execute(command(OTHER, "a@example.com", "sp1", null, "INDIE"))).as("otra promotora sí puede tenerlo").isNotNull();
    }

    @Test
    void alta_siNoSePuedeGuardarBorraLaFoto() {
        InMemoryArtists broken = new InMemoryArtists() {
            @Override
            public Artist save(Artist artist) {
                throw new IllegalStateException("base de datos caída");
            }
        };
        assertThatThrownBy(() -> new CreateArtistService(broken, new ArtistSheets(broken, images)).execute(command(PROMOTER, "a@example.com", null, PHOTO, "INDIE")))
                .hasMessage("base de datos caída");
        assertThat(images.uploads()).isEqualTo(1);
        assertThat(images.stored()).isEmpty();
    }

    @Test
    void edicion_sustituyeLaFichaYConservaLaFotoSiNoHayOtra() {
        Artist artist = create.execute(command(PROMOTER, "a@example.com", "sp1", PHOTO, "INDIE"));
        AssetId photo = artist.getImageAssetId();
        artist.countEvent();
        UUID id = artist.getId().value();

        Artist edited = edit.execute(id, new SaveArtistCommand(PROMOTER, "Mourn Duo", "Girona", List.of("PUNK"), null, "Otra bio",
                ArtistStatus.CONFIRMED, "3k", "9k", Set.of("fiable"), "a@example.com", null, null,
                new SaveArtistCommand.SpotifyLink("sp1", "Mourn", null, null)));

        assertThat(edited.getName().value()).isEqualTo("Mourn Duo");
        assertThat(edited.getGenres()).containsExactly(MusicGenre.PUNK);
        assertThat(edited.getStatus()).isEqualTo(ArtistStatus.CONFIRMED);
        assertThat(edited.getFee().value()).isEqualTo("3k");
        assertThat(edited.getTags()).containsExactly("fiable");
        assertThat(edited.getImageAssetId()).isEqualTo(photo);
        assertThat(edited.getEventsPlayed()).isEqualTo(1);

        assertThat(edit.execute(id, command(PROMOTER, "a@example.com", null, PHOTO, "PUNK")).getImageAssetId()).isNotEqualTo(photo);
    }

    @Test
    void edicion_niRepiteContactoNiSpotifyNiTocaLoAjeno() {
        create.execute(command(PROMOTER, "a@example.com", "sp1", null, "INDIE"));
        UUID id = create.execute(command(PROMOTER, "b@example.com", "sp2", null, "INDIE")).getId().value();

        assertThatThrownBy(() -> edit.execute(id, command(OTHER, "c@example.com", null, PHOTO, "INDIE"))).isInstanceOf(ArtistNotFoundException.class);
        assertThatThrownBy(() -> edit.execute(id, command(PROMOTER, "b@example.com", "sp1", PHOTO, "INDIE")))
                .isInstanceOf(SpotifyProfileAlreadyLinkedException.class);
        assertThatThrownBy(() -> edit.execute(id, command(PROMOTER, "a@example.com", "sp1", PHOTO, "INDIE")))
                .isInstanceOf(ArtistAlreadyExistsException.class);
        assertThat(images.uploads()).isZero();
    }

    @Test
    void ficha_soloLaVeYLaCambiaSuPromotora() {
        UUID id = artists.save(Artists.of(PROMOTER, "Mourn")).getId().value();
        GetArtistService get = new GetArtistService(owned);
        UpdateArtistStatusService update = new UpdateArtistStatusService(owned, artists);
        DeleteArtistService delete = new DeleteArtistService(owned, artists);

        assertThat(update.execute(id, PROMOTER, ArtistStatus.CONFIRMED).getStatus()).isEqualTo(ArtistStatus.CONFIRMED);
        assertThatThrownBy(() -> get.execute(id, OTHER)).isInstanceOf(ArtistNotFoundException.class);
        assertThatThrownBy(() -> update.execute(id, OTHER, ArtistStatus.INACTIVE)).isInstanceOf(ArtistNotFoundException.class);
        assertThatThrownBy(() -> delete.execute(id, OTHER)).isInstanceOf(ArtistNotFoundException.class);
        assertThat(get.execute(id, PROMOTER).getStatus()).isEqualTo(ArtistStatus.CONFIRMED);

        delete.execute(id, PROMOTER);
        assertThatThrownBy(() -> get.execute(id, PROMOTER)).isInstanceOf(ArtistNotFoundException.class);
    }

    @Test
    void cartera_llevaLaActividadDeCadaArtistaDeLaPagina() {
        Artist first = artists.save(Artists.of(PROMOTER, "Mourn"));
        artists.save(Artists.of(PROMOTER, "Za!"));
        artists.save(Artists.of(OTHER, "Ajeno"));
        ArtistSummaryRepository summaries = (ids, now) -> ids.stream()
                .collect(Collectors.toMap(id -> id, id -> new ArtistSummary(null, null, 2, 1)));

        PageResult<ArtistWithSummary> page = new ListMyArtistsService(artists, summaries).execute(PROMOTER, PageQuery.of(0, 1));

        assertThat(page.total()).isEqualTo(2);
        assertThat(page.content()).singleElement().satisfies(item -> {
            assertThat(item.artist()).isEqualTo(first);
            assertThat(item.summary().pendingDocAlerts()).isEqualTo(2);
        });
    }

    @Test
    void spotify_buscaSinEspaciosSobrantesYComoMuchoCinco() {
        SpotifyArtistSearchPort spotify = mock();
        when(spotify.searchByName("mourn", 5)).thenReturn(List.of(new SpotifyArtistSuggestion("sp1", "Mourn", null, List.of(), 30, 9)));

        assertThat(new SearchSpotifyArtistsService(spotify).execute(" mourn ")).hasSize(1);
    }

    @Test
    void api_daLosDatosYCompruebaLaPropiedad() {
        ArtistApiService api = new ArtistApiService(artists);
        Artist artist = artists.save(Artists.of(PROMOTER, "Mourn"));
        UUID id = artist.getId().value();

        assertThat(api.find(id)).hasValueSatisfying(view -> assertThat(view.name()).isEqualTo("Mourn"));
        assertThat(api.findAll(List.of())).isEmpty();
        assertThat(api.findAll(List.of(id, UUID.randomUUID()))).hasSize(1);
        assertThat(api.findIdsByName("OUR", 5)).containsExactly(id);
        assertThat(api.isOwnedBy(id, OTHER)).isFalse();
        api.requireOwned(id, PROMOTER);
        assertThatThrownBy(() -> api.requireOwned(id, OTHER)).isInstanceOf(ArtistNotFoundException.class);

        api.countEvent(List.of(id, id, UUID.randomUUID()));
        api.updateRating(id, () -> 4.5);
        assertThat(artist.getEventsPlayed()).as("un artista repetido en el cartel cuenta una vez").isEqualTo(1);
        assertThat(artist.getAvgRating()).isEqualTo(4.5);
    }

    @Test
    void catalogo_daElPerfilPublicoYLasTendencias() {
        ArtistMetricsSnapshotRepository snapshots = mock();
        ArtistCatalogApiService api = new ArtistCatalogApiService(artists, snapshots);
        ArtistId id = artists.save(Artists.onSpotify(PROMOTER, "Mourn", "sp1")).getId();
        when(snapshots.findTrends(Set.of(MusicGenre.INDIE), 200)).thenReturn(List.of(new SpotifyTrend(id, "sp1", "Mourn", null, 40, 30)));
        when(snapshots.findLatestByArtistId(id)).thenReturn(
                Optional.of(ArtistMetricsSnapshot.of(id, LocalDate.now(), new ArtistMetricsReading(40, 900, null, 3))));

        assertThat(api.find(id.value())).hasValueSatisfying(view -> assertThat(view.spotifyArtistId()).isEqualTo("sp1"));
        assertThat(api.findAllIds()).containsExactly(id.value());
        assertThat(api.findOnSpotify(Set.of())).isEmpty();
        assertThat(api.findOnSpotify(Set.of(MusicGenre.INDIE))).singleElement()
                .satisfies(view -> assertThat(view.previousPopularity()).isEqualTo(30));
        assertThat(api.findLatestPopularity(id.value())).contains(40);
    }
}
