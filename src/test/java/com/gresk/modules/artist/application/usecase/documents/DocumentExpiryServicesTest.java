package com.gresk.modules.artist.application.usecase.documents;

import com.gresk.modules.artist.application.usecase.Artists;
import com.gresk.modules.artist.application.usecase.InMemoryArtists;
import com.gresk.modules.artist.application.usecase.InMemoryBandMembers;
import com.gresk.modules.artist.domain.exception.documents.DocumentExpiryAlertNotFoundException;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlertId;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.modules.artist.domain.port.out.documents.DocumentExpiryAlertRepository;
import com.gresk.modules.promoter.api.PromoterApi;
import com.gresk.modules.promoter.api.PromoterView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import com.gresk.shared.domain.valueobject.Name;
import com.gresk.shared.domain.port.out.SystemEmailPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.transaction.support.TransactionOperations;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class DocumentExpiryServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final LocalDate TODAY = LocalDate.now(ZoneId.of("Europe/Madrid"));

    private final InMemoryArtists artists = new InMemoryArtists();
    private final InMemoryBandMembers band = new InMemoryBandMembers();
    private final Map<DocumentExpiryAlertId, DocumentExpiryAlert> stored = new LinkedHashMap<>();
    private final PromoterApi promoters = mock();
    private final SystemEmailPort emails = mock();
    private final DocumentExpiryAlertRepository alerts = new DocumentExpiryAlertRepository() {
        @Override
        public DocumentExpiryAlert save(DocumentExpiryAlert alert) {
            stored.put(alert.getId(), alert);
            return alert;
        }

        @Override
        public Optional<DocumentExpiryAlert> findByIdAndPromoterId(DocumentExpiryAlertId id, PromoterId promoterId) {
            return Optional.ofNullable(stored.get(id)).filter(alert -> alert.getPromoterId().equals(promoterId));
        }

        @Override
        public PageResult<DocumentExpiryAlert> findByPromoterId(PromoterId promoterId, PageQuery page) {
            return new PageResult<>(List.copyOf(stored.values()), page, stored.size());
        }

        @Override
        public boolean existsFor(BandMemberId member, IdentityDocumentType type, LocalDate expiryDate) {
            return stored.values().stream().anyMatch(alert -> alert.getBandMemberId().equals(member)
                    && alert.getDocumentType() == type && alert.getExpiryDate().equals(expiryDate));
        }
    };
    private final AlertNames names = new AlertNames(artists, band);
    private final CheckDocumentExpiryService check =
            new CheckDocumentExpiryService(band, alerts, promoters, emails, TransactionOperations.withoutTransaction());
    private final MarkDocumentExpiryAlertReadService markRead = new MarkDocumentExpiryAlertReadService(alerts, names);

    private final Artist artist = artists.save(Artists.of(PROMOTER, "Mourn"));

    @BeforeEach
    void promotora() {
        when(promoters.find(PROMOTER)).thenReturn(Optional.of(
                new PromoterView(PROMOTER, "Sala", "sala@example.com", "Barcelona", "España", null, Set.of())));
    }

    private BandMember musician(String name, LocalDate passportExpiry) {
        BandMember member = BandMember.create(artist.getId(), PromoterId.of(PROMOTER), Name.of(name), null);
        renew(member, passportExpiry);
        return band.save(member);
    }

    private static void renew(BandMember member, LocalDate expiry) {
        member.addOrRenewDocument(IdentityDocument.of(IdentityDocumentType.PASSPORT, "SECRETO", "España", expiry));
    }

    @Test
    void avisaUnaSolaVezAunqueSeLeaYVuelveAAvisarSiSeRenueva() {
        BandMember nora = musician("Nora", TODAY.plusDays(90));
        musician("Lejos", TODAY.plusDays(91));
        musician("Sin caducidad", null);

        check.execute();
        DocumentExpiryAlert alert = stored.values().iterator().next();
        assertThat(alert.getMessage()).isEqualTo("El pasaporte de Nora caduca en 90 días.");
        verify(emails).send(eq("sala@example.com"), any(), eq(alert.getMessage()));

        assertThat(markRead.execute(alert.getId().value(), PROMOTER).alert().isRead()).isTrue();
        check.execute();
        assertThat(stored).hasSize(1);
        verifyNoMoreInteractions(emails);

        renew(nora, TODAY.plusDays(1));
        check.execute();
        assertThat(stored).hasSize(2);
    }

    @Test
    void unFalloConUnMusicoOConElEmailNoDejaSinAvisoALosDemas() {
        musician("Nora", TODAY);
        BandMember broken = musician("Rota", TODAY);
        musician("Pau", TODAY.minusDays(1));
        doThrow(new IllegalStateException("SMTP caído")).when(emails).send(any(), any(), any());
        InMemoryBandMembers failing = new InMemoryBandMembers() {
            @Override
            public Optional<BandMember> findById(BandMemberId id) {
                if (id.equals(broken.getId())) throw new IllegalStateException("fila rota");
                return super.findById(id);
            }
        };
        band.findByArtistId(artist.getId()).forEach(failing::save);

        new CheckDocumentExpiryService(failing, alerts, promoters, emails, TransactionOperations.withoutTransaction()).execute();

        assertThat(stored.values()).extracting(DocumentExpiryAlert::getMessage)
                .containsExactly("El pasaporte de Nora caduca hoy.", "El pasaporte de Pau caducó hace 1 día.");
    }

    @Test
    void lista_llevaLosNombresYElAvisoAjenoNoExiste() {
        musician("Nora", TODAY);
        check.execute();

        assertThat(new ListDocumentExpiryAlertsService(alerts, names).execute(PROMOTER, PageQuery.of(0, 20)).content()).singleElement()
                .satisfies(details -> {
                    assertThat(details.artistName()).isEqualTo("Mourn");
                    assertThat(details.bandMemberName()).isEqualTo("Nora");
                });
        UUID id = stored.keySet().iterator().next().value();
        assertThatThrownBy(() -> markRead.execute(id, UUID.randomUUID())).isInstanceOf(DocumentExpiryAlertNotFoundException.class);
    }

    @ParameterizedTest
    @CsvSource({"NATIONAL_ID, El documento de identidad", "WORK_VISA, El visado de trabajo", "RESIDENCE_PERMIT, El permiso de residencia"})
    void elTextoNombraElDocumentoSinSuNumero(IdentityDocumentType type, String label) {
        BandMember member = BandMember.create(artist.getId(), PromoterId.of(PROMOTER), Name.of("Nora"), null);
        IdentityDocument document = IdentityDocument.of(type, "SECRETO", "España", TODAY.minusDays(3));

        assertThat(DocumentExpiryAlert.of(member, document, TODAY).getMessage()).isEqualTo(label + " de Nora caducó hace 3 días.");
    }
}
