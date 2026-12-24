package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.contract.api.PromoterBrandingApi;
import com.gresk.modules.email.api.MailAttachment;
import com.gresk.modules.email.api.PromoterMailboxApi;
import com.gresk.modules.rider.api.FulfillmentSource;
import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.application.command.CreateRiderCommand;
import com.gresk.modules.rider.application.command.ProposeSubstitutionCommand;
import com.gresk.modules.rider.application.command.UpdateRiderCommand;
import com.gresk.modules.rider.domain.exception.RiderNotFoundException;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.model.RiderLineItem;
import com.gresk.modules.rider.domain.model.RiderStatus;
import com.gresk.modules.rider.domain.model.Riders;
import com.gresk.modules.rider.domain.model.valueobject.EquipmentEquivalence;
import com.gresk.modules.rider.domain.model.valueobject.RiderSheet;
import com.gresk.modules.rider.domain.model.valueobject.SoundCheck;
import com.gresk.modules.rider.domain.model.valueobject.StageDimensions;
import com.gresk.modules.rider.domain.port.out.RiderPdfRendererPort;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.share.DocumentDelivery;
import com.gresk.shared.domain.share.InMemoryShareLinks;
import com.gresk.shared.domain.share.ShareLinks;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RiderServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final UUID ARTIST = UUID.randomUUID();
    private static final DocumentDelivery DELIVERY = new DocumentDelivery("sala@example.com", "Rider", "Hola", true, true, 7);

    private final InMemoryRiders riders = new InMemoryRiders();
    private final OwnedRiders owned = new OwnedRiders(riders);
    private final ArtistApi artists = mock(ArtistApi.class);
    private final ShareLinks shareLinks = new ShareLinks(new InMemoryShareLinks());
    private final ShareRiderService share = new ShareRiderService(owned, shareLinks);
    private final PromoterMailboxApi mailbox = mock(PromoterMailboxApi.class);
    private final PromoterBrandingApi branding = mock(PromoterBrandingApi.class);
    private final RiderPdfRendererPort renderer = mock(RiderPdfRendererPort.class);
    private final GenerateRiderPdfService pdf = new GenerateRiderPdfService(owned, artists, branding, renderer);
    private final Rider rider = riders.save(Riders.draft(ARTIST, PROMOTER, Riders.item(RiderItemCategory.BACKLINE, "Ampli")));
    private final UUID id = rider.getId().value();
    private final UUID item = rider.getLineItems().getFirst().id();

    private RiderLineItem saved() {
        return riders.findById(rider.getId()).orElseThrow().getLineItems().getFirst();
    }

    @Test
    void crear_enBlancoODesdePlantilla_soloParaUnArtistaPropio() {
        CreateRiderService create = new CreateRiderService(riders, artists);
        Rider blank = create.execute(new CreateRiderCommand(PROMOTER, ARTIST, "Nuevo", null));
        assertThat(blank.getLineItems()).isEmpty();
        assertThat(blank.getSheet().name()).isEqualTo("Nuevo");
        assertThat(create.execute(new CreateRiderCommand(PROMOTER, ARTIST, "DJ", "dj-set")).getLineItems()).hasSize(7);
        assertThat(create.execute(new CreateRiderCommand(PROMOTER, ARTIST, "Otro", "no-existe")).getLineItems()).isEmpty();

        doThrow(new NotFoundException("ARTIST_NOT_FOUND", "x") {}).when(artists).requireOwned(ARTIST, OTHER);
        assertThatThrownBy(() -> create.execute(new CreateRiderCommand(OTHER, ARTIST, "Ajeno", null))).isInstanceOf(NotFoundException.class);
        ListRidersService list = new ListRidersService(riders, artists);
        assertThat(list.execute(PROMOTER, null, PageQuery.first(2)).total()).isEqualTo(4);
        assertThat(list.execute(PROMOTER, ARTIST, PageQuery.first(2)).content()).hasSize(2);
        assertThatThrownBy(() -> list.execute(OTHER, ARTIST, PageQuery.first(2))).isInstanceOf(NotFoundException.class);
    }

    @Test
    void cambiarLosDatos_conservaLoQueNoSeEnvia() {
        UpdateRiderService update = new UpdateRiderService(owned);
        RiderSheet before = rider.getSheet();
        RiderSheet kept = update.execute(new UpdateRiderCommand(id, PROMOTER, " ", SoundCheck.UNSPECIFIED, null, null, null, " ", null)).getSheet();
        assertThat(kept).isEqualTo(new RiderSheet("Gira", SoundCheck.UNSPECIFIED, before.staff(), before.stageDimensions(), before.stageElements(), null, null));

        RiderSheet replaced = update.execute(new UpdateRiderCommand(id, PROMOTER, " Otra ", new SoundCheck(30, " "), List.of(),
                StageDimensions.UNSPECIFIED, List.of(), "T", "H")).getSheet();
        assertThat(replaced).isEqualTo(new RiderSheet("Otra", new SoundCheck(30, null), List.of(), StageDimensions.UNSPECIFIED, List.of(), "T", "H"));
    }

    @Test
    void losItems_seAnadenCambianYQuitan() {
        assertThat(new AddLineItemService(owned, riders).execute(id, PROMOTER, Riders.item(RiderItemCategory.DIET, "Vegano")).request().description())
                .isEqualTo("Vegano");
        new UpdateLineItemService(owned).execute(id, PROMOTER, item, Riders.item(RiderItemCategory.BACKLINE, "Bajo"));
        new SetLineItemFulfillmentService(owned).execute(id, PROMOTER, item, FulfillmentSource.RENTAL_EXTERNAL);
        new ProposeSubstitutionService(owned).execute(new ProposeSubstitutionCommand(id, PROMOTER, item, "Vox", EquipmentEquivalence.ProposedBy.PROMOTER, "n"));
        new DecideSubstitutionService(owned).execute(id, PROMOTER, item, true);
        assertThat(saved().request().description()).isEqualTo("Bajo");
        assertThat(saved().fulfillmentSource()).isEqualTo(FulfillmentSource.RENTAL_EXTERNAL);
        assertThat(saved().equivalence().isApproved()).isTrue();
        new RemoveLineItemService(owned).execute(id, PROMOTER, item);
        assertThat(saved().request().description()).isEqualTo("Vegano");
    }

    @Test
    void publicarCopiarYArchivar() {
        assertThat(new PublishRiderService(owned).execute(id, PROMOTER).getStatus()).isEqualTo(RiderStatus.PUBLISHED);
        RiderApiService api = new RiderApiService(riders, new InMemoryChecklists());
        assertThat(api.findLatestPublished(ARTIST, PROMOTER).orElseThrow().items()).singleElement()
                .satisfies(line -> assertThat(line.description()).isEqualTo("Ampli"));
        assertThat(api.findLatestPublished(ARTIST, OTHER)).isEmpty();
        assertThat(api.isOwnedBy(id, PROMOTER)).isTrue();
        assertThat(api.isOwnedBy(id, OTHER)).isFalse();
        assertThat(api.findChecklistProgress(UUID.randomUUID())).isEmpty();

        Rider copy = new CloneRiderService(owned, riders).execute(id, PROMOTER);
        assertThat(riders.findById(copy.getId())).isPresent();
        ArchiveRiderService archive = new ArchiveRiderService(owned);
        assertThat(archive.execute(id, PROMOTER, true).isArchived()).isTrue();
        assertThat(api.findLatestPublished(ARTIST, PROMOTER)).isEmpty();
        assertThat(archive.execute(id, PROMOTER, false).isArchived()).isFalse();
    }

    @Test
    void conUnRiderAjeno_todoRespondeQueNoExiste() {
        List<Runnable> calls = List.of(
                () -> new GetRiderService(owned).execute(id, OTHER),
                () -> new PublishRiderService(owned).execute(id, OTHER),
                () -> new CloneRiderService(owned, riders).execute(id, OTHER),
                () -> new RemoveLineItemService(owned).execute(id, OTHER, item),
                () -> pdf.execute(id, OTHER),
                () -> share.find(id, OTHER),
                () -> share.open(id, OTHER, null),
                () -> share.revoke(id, OTHER),
                () -> sender().execute(id, OTHER, DELIVERY));
        assertThat(calls).allSatisfy(call -> assertThatThrownBy(call::run).isInstanceOf(RiderNotFoundException.class));
        verifyNoInteractions(mailbox, renderer);
    }

    @Test
    void elEnlacePublico_soloSeAbreConSuTokenYMientrasVale() {
        GetPublicRiderService open = new GetPublicRiderService(riders, shareLinks);
        assertThatThrownBy(() -> open.execute(id, null)).as("sin compartir").isInstanceOf(RiderNotFoundException.class);
        String token = share.open(id, PROMOTER, null).getShareToken();
        assertThat(open.execute(id, token)).isSameAs(rider);
        assertThat(share.find(id, PROMOTER).viewCount()).isEqualTo(1);
        assertThatThrownBy(() -> open.execute(id, "otro")).isInstanceOf(RiderNotFoundException.class);

        Rider foreign = riders.save(Riders.draft(ARTIST, OTHER));
        assertThatThrownBy(() -> open.execute(foreign.getId().value(), token)).as("el token es de otro rider").isInstanceOf(RiderNotFoundException.class);
        share.revoke(id, PROMOTER);
        assertThatThrownBy(() -> open.execute(id, token)).isInstanceOf(RiderNotFoundException.class);
    }

    @Test
    void elPdf_llevaElArtistaYElLogo_yElCorreoLoAdjuntaConElEnlace() {
        byte[] logo = {1};
        byte[] content = {2};
        ArtistView artist = mock(ArtistView.class);
        when(artist.name()).thenReturn("Rosalía");
        when(artists.find(ARTIST)).thenReturn(Optional.of(artist));
        when(branding.findLogo(PROMOTER)).thenReturn(Optional.of(logo));
        when(renderer.render(rider, "Rosalía", logo)).thenReturn(content);

        sender().execute(id, PROMOTER, DELIVERY);
        ArgumentCaptor<String> body = ArgumentCaptor.captor();
        ArgumentCaptor<List<MailAttachment>> files = ArgumentCaptor.captor();
        verify(mailbox).send(eq(PROMOTER), eq("sala@example.com"), eq("Rider"), body.capture(), files.capture());
        assertThat(body.getValue()).isEqualTo("Hola\n\nPuedes ver el rider aquí: https://app.test/riders/public/" + rider.getShareToken() + "?riderId=" + id);
        assertThat(files.getValue()).singleElement().satisfies(file -> {
            assertThat(file.filename()).isEqualTo("rider-Gira.pdf");
            assertThat(file.content()).isEqualTo(content);
        });
    }

    @Test
    void elCorreo_puedeIrSoloConElPdf_yEntoncesNoSeComparte() {
        when(artists.find(ARTIST)).thenReturn(Optional.empty());
        when(renderer.render(any(), isNull(), isNull())).thenReturn(new byte[]{2});
        sender().execute(id, PROMOTER, new DocumentDelivery("sala@example.com", "Rider", "Hola", true, false, null));
        verify(mailbox).send(eq(PROMOTER), anyString(), anyString(), eq("Hola"), any());
        assertThat(rider.getShareToken()).isNull();
    }

    private SendRiderByEmailService sender() {
        return new SendRiderByEmailService(new GetRiderService(owned), share, pdf, mailbox, "https://app.test");
    }
}
