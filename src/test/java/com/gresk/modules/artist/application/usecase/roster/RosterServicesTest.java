package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.command.roster.AddBandMemberCommand;
import com.gresk.modules.artist.application.command.roster.AddRosterMemberCommand;
import com.gresk.modules.artist.application.command.roster.RosterContactData;
import com.gresk.modules.artist.application.command.roster.UpdateBandMemberDocumentCommand;
import com.gresk.modules.artist.application.command.roster.UpdateRosterMemberCommand;
import com.gresk.modules.artist.application.usecase.Artists;
import com.gresk.modules.artist.application.usecase.InMemoryArtists;
import com.gresk.modules.artist.application.usecase.InMemoryBandMembers;
import com.gresk.modules.artist.application.usecase.InMemoryRosterMembers;
import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.exception.profile.ArtistNotFoundException;
import com.gresk.modules.artist.domain.exception.roster.BandMemberNotFoundException;
import com.gresk.modules.artist.domain.exception.roster.InvalidBillingDetailsException;
import com.gresk.modules.artist.domain.exception.roster.RosterMemberNotFoundException;
import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.ContactRole;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RosterServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final RosterContactData MARTA =
            new RosterContactData("Marta", ContactRole.MANAGEMENT, " 600 ", "marta@example.com", "Marta SL", null, null, null);

    private final InMemoryArtists artists = new InMemoryArtists();
    private final InMemoryBandMembers band = new InMemoryBandMembers();
    private final InMemoryRosterMembers roster = new InMemoryRosterMembers();
    private final OwnedArtists owned = new OwnedArtists(artists);
    private final OwnedRosterMembers ownedRoster = new OwnedRosterMembers(owned, roster);
    private final AddBandMemberService addMusician = new AddBandMemberService(owned, band);
    private final UpdateBandMemberDocumentService updateDocument = new UpdateBandMemberDocumentService(owned, band);
    private final AddRosterMemberService addContact = new AddRosterMemberService(owned, roster);
    private final UpdateRosterMemberService updateContact = new UpdateRosterMemberService(ownedRoster, roster);
    private final DeactivateRosterMemberService deactivate = new DeactivateRosterMemberService(ownedRoster, roster);

    private final UUID artist = artists.save(Artists.of(PROMOTER, "Mourn")).getId().value();
    private final UUID second = artists.save(Artists.of(PROMOTER, "Za!")).getId().value();

    private UpdateBandMemberDocumentCommand passport(UUID artistId, UUID member, String number) {
        return new UpdateBandMemberDocumentCommand(artistId, member, PROMOTER, IdentityDocumentType.PASSPORT, number, "España", null);
    }

    @Test
    void musico_seAnadeSinPapelYRenuevaSusDocumentos() {
        UUID nora = addMusician.execute(new AddBandMemberCommand(artist, PROMOTER, "Nora", " ")).getId().value();

        updateDocument.execute(passport(artist, nora, "A1"));
        BandMember updated = updateDocument.execute(passport(artist, nora, "A2"));

        assertThat(updated.getRoleInBand()).isNull();
        assertThat(updated.getDocuments()).extracting(IdentityDocument::documentNumber).containsExactly("A2");
        assertThat(new ListBandMembersService(owned, band).execute(artist, PROMOTER)).hasSize(1);
        assertThatThrownBy(() -> updateDocument.execute(passport(second, nora, "A3"))).isInstanceOf(BandMemberNotFoundException.class);
        assertThatThrownBy(() -> new ListBandMembersService(owned, band).execute(artist, OTHER)).isInstanceOf(ArtistNotFoundException.class);
        assertThatThrownBy(() -> addMusician.execute(new AddBandMemberCommand(artist, OTHER, "Nora", null)))
                .isInstanceOf(ArtistNotFoundException.class);
    }

    @Test
    void contacto_seEditaSeDesactivaYSeReactiva() {
        UUID marta = addContact.execute(new AddRosterMemberCommand(artist, PROMOTER, MARTA, true)).getId().value();
        assertThat(new ListRosterMembersService(owned, roster).execute(artist, PROMOTER)).singleElement().satisfies(member -> {
            assertThat(member.getContact().phone()).isEqualTo("600");
            assertThat(member.getContact().billing().taxId()).isEmpty();
        });

        assertThat(deactivate.execute(artist, marta, PROMOTER).isActive()).isFalse();
        RosterContactData changed = new RosterContactData("Marta P.", ContactRole.BOOKING_AGENT, "601", " ", null, null, null, null);
        RosterMember updated = updateContact.execute(new UpdateRosterMemberCommand(artist, marta, PROMOTER, changed, false, true));
        assertThat(updated.isActive()).isTrue();
        assertThat(updated.getContact().email()).isNull();
        assertThat(updated.getContact().billing().legalName()).isEmpty();

        assertThatThrownBy(() -> deactivate.execute(second, marta, PROMOTER)).isInstanceOf(RosterMemberNotFoundException.class);
        assertThatThrownBy(() -> deactivate.execute(artist, marta, OTHER)).isInstanceOf(ArtistNotFoundException.class);
    }

    @Test
    void contacto_rechazaDatosDeFacturacionDemasiadoLargos() {
        RosterContactData tooLong = new RosterContactData("Marta", ContactRole.MANAGEMENT, "600", null, null, null, "x".repeat(256), null);
        assertThatThrownBy(() -> addContact.execute(new AddRosterMemberCommand(artist, PROMOTER, tooLong, false)))
                .isInstanceOf(InvalidBillingDetailsException.class);
    }

    @Test
    void api_daLosMusicosYQuienLoRepresenta() {
        ArtistTeamApiService api = new ArtistTeamApiService(band, roster);
        UUID nora = addMusician.execute(new AddBandMemberCommand(artist, PROMOTER, "Nora", "Bajo")).getId().value();
        addContact.execute(new AddRosterMemberCommand(artist, PROMOTER, MARTA, true));

        assertThat(api.findBandMembers(List.of(nora, UUID.randomUUID()), PROMOTER)).singleElement()
                .satisfies(member -> assertThat(member.roleInBand()).isEqualTo("Bajo"));
        assertThat(api.findBandMembers(List.of(nora), UUID.randomUUID())).isEmpty();
        assertThat(api.isRepresentedBy(artist, PROMOTER)).isTrue();
        assertThat(api.isRepresentedBy(second, PROMOTER)).isFalse();
    }
}
