package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.journal.api.event.JournalEntryCreatedEvent;
import com.gresk.modules.journal.application.command.AddJournalMediaCommand;
import com.gresk.modules.journal.application.command.CreateJournalEntryCommand;
import com.gresk.modules.journal.application.command.JournalEntrySheet;
import com.gresk.modules.journal.application.command.RatingCriterionInput;
import com.gresk.modules.journal.application.command.UpdateJournalEntryCommand;
import com.gresk.modules.journal.application.dto.AuthoredJournalEntry;
import com.gresk.modules.journal.application.dto.BulkCreateResult;
import com.gresk.modules.journal.application.query.ListMyJournalEntriesQuery;
import com.gresk.modules.journal.domain.exception.InvalidJournalEntryException;
import com.gresk.modules.journal.domain.exception.JournalEntryNotFoundException;
import com.gresk.modules.journal.domain.exception.JournalReportNotFoundException;
import com.gresk.modules.journal.domain.exception.TooManyMediaItemsException;
import com.gresk.modules.journal.domain.model.DatePrecision;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.JournalEntrySource;
import com.gresk.modules.journal.domain.model.JournalMedia;
import com.gresk.modules.journal.domain.model.JournalMediaType;
import com.gresk.modules.journal.domain.model.JournalVisibility;
import com.gresk.modules.journal.domain.model.RatingCriterion;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;
import com.gresk.support.FakeImageStorage;
import com.gresk.support.FakeSocial;
import com.gresk.support.FakeUsers;
import com.gresk.support.FakeVideoStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Los casos de uso del diario con los puertos en memoria. */
class JournalServicesTest {

    private static final PageQuery PAGE = PageQuery.of(0, 20);
    private static final FileUpload FILE = new FileUpload("foto.jpg", "image/jpeg", new byte[] {1});
    private static final UUID ARTIST = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();

    private final InMemoryJournal journal = new InMemoryJournal();
    private final FakeSocial social = new FakeSocial();
    private final FakeUsers users = new FakeUsers();
    private final FakeImageStorage images = new FakeImageStorage();
    private final FakeVideoStorage videos = new FakeVideoStorage();
    private final ArtistApi artists = mock(ArtistApi.class);
    private final EventApi events = mock(EventApi.class);
    private final List<Object> published = new ArrayList<>();

    private final JournalAccess access = new JournalAccess(journal, journal, social);
    private final JournalContentFactory contents = new JournalContentFactory(artists, events);
    private final JournalAuthors authors = new JournalAuthors(users);
    private final CreateJournalEntryService create = new CreateJournalEntryService(journal, contents, published::add);
    private final ImportJournalEntriesService importAll = new ImportJournalEntriesService(create);
    private final UpdateJournalEntryService update = new UpdateJournalEntryService(journal, access, contents);
    private final GetJournalEntryService read = new GetJournalEntryService(journal, access);
    private final JournalMediaService media = new JournalMediaService(journal, access, new JournalMediaStorage(images, videos),
            (scope, user) -> {}, TransactionOperations.withoutTransaction());
    private final ListFriendsJournalService friends = new ListFriendsJournalService(journal, social, authors);
    private final ReportJournalEntryService report = new ReportJournalEntryService(access, journal);
    private final ModerateJournalService moderate = new ModerateJournalService(journal, journal, authors);
    private final JournalApiService api = new JournalApiService(access);

    private final UUID ana = users.add("Ana");
    private final UUID berta = users.add("Berta");
    private final UUID admin = UUID.randomUUID();

    @BeforeEach
    void catalogo() {
        when(artists.find(ARTIST)).thenReturn(Optional.of(mock(ArtistView.class)));
        when(events.exists(EVENT)).thenReturn(true);
    }

    @Test
    void escribirUnaEntradaAvisaAlRestoDeModulos() {
        UUID id = write(ana, JournalVisibility.PRIVATE);

        assertThat(published).containsExactly(new JournalEntryCreatedEvent(ana));
        JournalEntry entry = read.execute(id, ana);
        assertThat(entry.getContent().criteria()).containsExactly(new RatingCriterion("Luces", 5));
        assertThat(entry.getContent().eventId().value()).isEqualTo(EVENT);
    }

    @Test
    void elArtistaYElEventoEnlazadosTienenQueExistir() {
        assertThatThrownBy(() -> create.execute(command(ana, sheet(null, UUID.randomUUID(), null, JournalVisibility.PRIVATE))))
                .isInstanceOf(InvalidJournalEntryException.class).hasMessageContaining("artista");
        assertThatThrownBy(() -> create.execute(command(ana, sheet("Mourn", null, UUID.randomUUID(), JournalVisibility.PRIVATE))))
                .isInstanceOf(InvalidJournalEntryException.class).hasMessageContaining("evento");
        assertThat(create.execute(command(ana, sheet(null, ARTIST, null, JournalVisibility.PRIVATE))).getContent().artistId().value())
                .isEqualTo(ARTIST);
    }

    @Test
    void alImportarLasQueFallanNoArrastranALasDemas() {
        BulkCreateResult result = importAll.execute(List.of(command(ana, sheet("Mourn", null, null, JournalVisibility.PRIVATE)),
                command(ana, sheet(null, null, null, JournalVisibility.PRIVATE))));

        assertThat(result.created()).hasSize(1);
        assertThat(result.failures()).containsExactly(new BulkCreateResult.Failure(1, "Indica el artista"));
    }

    @Test
    void soloSuAutorCambiaUnaEntrada() {
        UUID id = write(ana, JournalVisibility.PUBLIC);
        JournalEntrySheet changes = sheet("Otra", null, null, JournalVisibility.PRIVATE);

        assertThatThrownBy(() -> update.execute(new UpdateJournalEntryCommand(id, berta, changes))).isInstanceOf(JournalEntryNotFoundException.class);
        assertThatThrownBy(() -> media.execute(id, berta)).isInstanceOf(JournalEntryNotFoundException.class);
        assertThatThrownBy(() -> photo(id, berta)).isInstanceOf(JournalEntryNotFoundException.class);
        assertThat(images.uploads()).isZero();

        assertThat(update.execute(new UpdateJournalEntryCommand(id, ana, changes)).getContent().artistName()).isEqualTo("Otra");
        assertThat(read.execute(new ListMyJournalEntriesQuery(ana, null, null, null, null, PAGE)).total()).isEqualTo(1);
        assertThat(read.execute(new ListMyJournalEntriesQuery(ana, ARTIST, null, null, null, PAGE)).total()).isZero();
    }

    @Test
    void unaEntradaAjenaSoloSeVeSiEsPublicaYLaCuentaTambienOLaSigo() {
        UUID secret = write(ana, JournalVisibility.PRIVATE);
        UUID shared = write(ana, JournalVisibility.PUBLIC);

        assertThat(api.isVisibleTo(shared, berta)).isTrue();
        assertThat(api.isVisibleTo(secret, berta)).isFalse();
        assertThat(api.isVisibleTo(secret, ana)).isTrue();
        assertThat(api.isVisibleTo(UUID.randomUUID(), ana)).isFalse();

        social.makePrivate(ana);
        assertThatThrownBy(() -> read.execute(shared, berta)).isInstanceOf(JournalEntryNotFoundException.class);
        social.follow(berta, ana);
        assertThat(read.execute(shared, berta).getUserId().value()).isEqualTo(ana);
    }

    @Test
    void lasFotosYLosVideosSeGuardanYSeBorranConLaEntrada() {
        UUID id = write(ana, JournalVisibility.PRIVATE);
        photo(id, ana);
        JournalEntry entry = video(id);
        assertThat(entry.getMedia()).extracting(JournalMedia::durationSeconds).containsExactly(null, 10);

        UUID photo = entry.getMedia().getFirst().id().value();
        media.execute(id, ana, photo);
        media.execute(id, ana, photo);
        assertThat(images.stored()).isEmpty();
        assertThat(videos.stored()).hasSize(1);

        media.execute(id, ana);
        assertThat(videos.stored()).isEmpty();
        assertThatThrownBy(() -> read.execute(id, ana)).isInstanceOf(JournalEntryNotFoundException.class);
    }

    @Test
    void unVideoDemasiadoLargoNoSeQuedaSubido() {
        UUID id = write(ana, JournalVisibility.PRIVATE);
        videos.nextVideosLast(16);

        assertThatThrownBy(() -> video(id)).isInstanceOf(InvalidJournalEntryException.class);
        assertThat(videos.stored()).isEmpty();
    }

    @Test
    void siYaNoCabenMasFotosNoSeSubeNada() {
        UUID id = write(ana, JournalVisibility.PRIVATE);
        for (int i = 0; i < 10; i++) photo(id, ana);

        assertThatThrownBy(() -> photo(id, ana)).isInstanceOf(TooManyMediaItemsException.class);
        assertThat(images.uploads()).isEqualTo(10);
    }

    @Test
    void siElAlmacenFallaAlBorrarLaEntradaSeBorraIgual() {
        UUID id = write(ana, JournalVisibility.PRIVATE);
        photo(id, ana);
        images.failOnDelete(new InvalidJournalEntryException("el almacén no responde"));

        media.execute(id, ana);

        assertThat(api.isVisibleTo(id, ana)).isFalse();
    }

    @Test
    void lasFotosPublicasLasVeQuienMeSigue() {
        UUID id = write(ana, JournalVisibility.PUBLIC);
        photo(id, ana);
        assertThat(friends.execute(berta)).isEmpty();
        assertThat(friends.execute(EVENT, berta)).as("no salen las de desconocidos").isEmpty();
        assertThat(friends.execute(EVENT, ana)).as("las mías sí").hasSize(1);

        social.follow(berta, ana);
        assertThat(friends.execute(berta)).singleElement().extracting(AuthoredJournalEntry::authorName).isEqualTo("Ana");
        assertThat(friends.execute(EVENT, berta)).hasSize(1);
    }

    @Test
    void variosReportesNoEscondenLaEntradaHastaQueLaRetiraUnAdministrador() {
        UUID carla = users.add("Carla");
        UUID witness = users.add("Diana");
        for (UUID fan : List.of(berta, carla, witness)) social.follow(fan, ana);
        UUID id = write(ana, JournalVisibility.PUBLIC);
        photo(id, ana);

        report.execute(id, berta);
        report.execute(id, berta);
        report.execute(id, carla);
        assertThat(friends.execute(berta)).as("quien la reporta deja de verla").isEmpty();
        assertThat(friends.execute(witness)).as("el resto la sigue viendo").hasSize(1);
        assertThat(moderate.execute(PAGE).content()).singleElement().satisfies(reported -> {
            assertThat(reported.report().reportCount()).isEqualTo(2);
            assertThat(reported.authorName()).isEqualTo("Ana");
        });

        moderate.remove(id, admin);
        assertThat(friends.execute(witness)).isEmpty();
        assertThat(api.isVisibleTo(id, witness)).isFalse();
        assertThat(api.isVisibleTo(id, ana)).isTrue();
        assertThat(moderate.execute(PAGE).content()).isEmpty();
        assertThatThrownBy(() -> moderate.dismiss(id, admin)).isInstanceOf(JournalReportNotFoundException.class);
    }

    @Test
    void siSeDescartanLosReportesLaEntradaSigueVisible() {
        UUID id = write(ana, JournalVisibility.PUBLIC);
        report.execute(id, berta);
        moderate.dismiss(id, admin);
        assertThat(api.isVisibleTo(id, berta)).isTrue();
    }

    @Test
    void noSePuedeReportarLoPropioNiLoQueNoSeVe() {
        UUID shared = write(ana, JournalVisibility.PUBLIC);
        UUID secret = write(ana, JournalVisibility.PRIVATE);

        assertThatThrownBy(() -> report.execute(shared, ana)).isInstanceOf(InvalidJournalEntryException.class);
        assertThatThrownBy(() -> report.execute(secret, berta)).isInstanceOf(JournalEntryNotFoundException.class);
    }

    @Test
    void hayCriteriosSugeridosParaTodosLosGenerosYTambienSinGenero() {
        GetSuggestedRatingCriteriaService suggest = new GetSuggestedRatingCriteriaService();
        for (MusicGenre genre : MusicGenre.values()) assertThat(suggest.execute(genre)).isNotEmpty();
        assertThat(suggest.execute(null)).contains("Sonido");
        assertThat(suggest.execute(MusicGenre.JAZZ)).contains("Improvisación");
    }

    private UUID write(UUID author, JournalVisibility visibility) {
        return create.execute(command(author, sheet("Mourn", null, EVENT, visibility))).getId().value();
    }

    private JournalEntry photo(UUID entry, UUID user) {
        return media.execute(new AddJournalMediaCommand(entry, user, JournalMediaType.PHOTO, FILE));
    }

    private JournalEntry video(UUID entry) {
        return media.execute(new AddJournalMediaCommand(entry, ana, JournalMediaType.VIDEO, FILE));
    }

    private static CreateJournalEntryCommand command(UUID author, JournalEntrySheet sheet) {
        return new CreateJournalEntryCommand(author, JournalEntrySource.MANUAL, sheet);
    }

    private static JournalEntrySheet sheet(String artistName, UUID artist, UUID event, JournalVisibility visibility) {
        return new JournalEntrySheet(artistName, artist, LocalDate.of(2024, 5, 1), DatePrecision.EXACT_DATE, "Apolo", "Barcelona", event, null,
                List.of(new RatingCriterionInput("Luces", 5)), null, visibility);
    }
}
