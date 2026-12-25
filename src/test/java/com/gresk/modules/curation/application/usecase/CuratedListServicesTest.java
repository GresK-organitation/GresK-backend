package com.gresk.modules.curation.application.usecase;

import com.gresk.modules.curation.application.command.AddListItemCommand;
import com.gresk.modules.curation.application.command.CreateCuratedListCommand;
import com.gresk.modules.curation.application.command.ReorderListItemsCommand;
import com.gresk.modules.curation.application.command.UpdateCuratedListCommand;
import com.gresk.modules.curation.domain.exception.CuratedListNotFoundException;
import com.gresk.modules.curation.domain.exception.ReferencedEntryNotFoundException;
import com.gresk.modules.curation.domain.model.CuratedListItem;
import com.gresk.modules.curation.domain.model.ListVisibility;
import com.gresk.modules.curation.domain.model.ListedEntryType;
import com.gresk.modules.journal.api.JournalApi;
import com.gresk.modules.review.api.ReviewApi;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.UserId;
import com.gresk.support.FakeSocial;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Los casos de uso de las listas con los puertos en memoria. */
class CuratedListServicesTest {

    private static final PageQuery PAGE = PageQuery.of(0, 20);
    private static final UUID ANA = UUID.randomUUID();
    private static final UUID BERTA = UUID.randomUUID();
    private static final UUID REVIEW = UUID.randomUUID();
    private static final UUID ENTRY = UUID.randomUUID();

    private final InMemoryCuratedLists lists = new InMemoryCuratedLists();
    private final FakeSocial social = new FakeSocial();
    private final ReviewApi reviews = mock(ReviewApi.class);
    private final JournalApi journal = mock(JournalApi.class);

    private final CuratedListAccess access = new CuratedListAccess(lists, social);
    private final ManageCuratedListService manage = new ManageCuratedListService(lists, access);
    private final CuratedListItemsService items = new CuratedListItemsService(lists, access, reviews, journal, (scope, user) -> {});
    private final BrowseCuratedListsService browse = new BrowseCuratedListsService(lists, access);
    private final ListMyCuratedListsService mine = new ListMyCuratedListsService(lists);
    private final ListFollowedListsService followed = new ListFollowedListsService(lists, access);
    private final ListListFollowersService followers = new ListListFollowersService(lists, access);
    private final FollowListService follow = new FollowListService(lists, access);
    private final UnfollowListService unfollow = new UnfollowListService(lists);

    @Test
    void soloSuDuenoCambiaYBorraUnaLista() {
        UUID id = create(ListVisibility.PUBLIC);
        UpdateCuratedListCommand change = new UpdateCuratedListCommand(id, ANA, "Otra", "Nueva", ListVisibility.PRIVATE);

        assertThatThrownBy(() -> manage.execute(new UpdateCuratedListCommand(id, BERTA, "Otra", null, ListVisibility.PRIVATE)))
                .isInstanceOf(CuratedListNotFoundException.class);
        assertThatThrownBy(() -> manage.execute(id, BERTA)).isInstanceOf(CuratedListNotFoundException.class);
        assertThatThrownBy(() -> items.execute(new AddListItemCommand(id, BERTA, ListedEntryType.VERIFIED_REVIEW, REVIEW)))
                .isInstanceOf(CuratedListNotFoundException.class);

        assertThat(manage.execute(change).getTitle()).isEqualTo("Otra");
        assertThat(mine.execute(ANA, PAGE).total()).isEqualTo(1);
        manage.execute(id, ANA);
        assertThat(mine.execute(ANA, PAGE).total()).isZero();
    }

    @Test
    void soloSeAnadeLoQueExisteYSePuedeVer() {
        UUID id = create(ListVisibility.PRIVATE);
        AddListItemCommand review = new AddListItemCommand(id, ANA, ListedEntryType.VERIFIED_REVIEW, REVIEW);
        AddListItemCommand entry = new AddListItemCommand(id, ANA, ListedEntryType.JOURNAL_ENTRY, ENTRY);
        assertThatThrownBy(() -> items.execute(review)).isInstanceOf(ReferencedEntryNotFoundException.class);
        assertThatThrownBy(() -> items.execute(entry)).isInstanceOf(ReferencedEntryNotFoundException.class);

        when(reviews.exists(REVIEW)).thenReturn(true);
        when(journal.isVisibleTo(ENTRY, ANA)).thenReturn(true);
        items.execute(review);
        List<UUID> ids = items.execute(entry).getItems().stream().map(item -> item.id().value()).toList();

        assertThat(items.execute(new ReorderListItemsCommand(id, ANA, ids.reversed())).getItems()).extracting(CuratedListItem::entryId)
                .containsExactly(ENTRY, REVIEW);
        assertThat(items.execute(id, ANA, ids.getLast()).getItems()).extracting(CuratedListItem::entryId).containsExactly(REVIEW);
    }

    @Test
    void unaListaAjenaSoloSeVeSiEsPublicaYLaCuentaTambienOLaSigo() {
        UUID secret = create(ListVisibility.PRIVATE);
        UUID shared = create(ListVisibility.PUBLIC);
        assertThatThrownBy(() -> browse.execute(secret, BERTA)).isInstanceOf(CuratedListNotFoundException.class);
        assertThatThrownBy(() -> follow.execute(secret, BERTA)).isInstanceOf(CuratedListNotFoundException.class);
        assertThat(browse.execute(BERTA, PAGE).content()).extracting(list -> list.getId().value()).containsExactly(shared);

        social.makePrivate(ANA);
        assertThatThrownBy(() -> browse.execute(shared, BERTA)).isInstanceOf(CuratedListNotFoundException.class);
        assertThat(browse.execute(BERTA, PAGE).total()).isZero();
        assertThat(browse.execute(ANA, PAGE).total()).isEqualTo(1);

        social.follow(BERTA, ANA);
        assertThat(browse.execute(shared, BERTA).belongsTo(UserId.of(ANA))).isTrue();
        assertThat(browse.execute(BERTA, PAGE).total()).isEqualTo(1);
    }

    @Test
    void unaListaQueSigoDesapareceSiDejaDeSerPublica() {
        UUID id = create(ListVisibility.PUBLIC);
        follow.execute(id, BERTA);
        follow.execute(id, BERTA);
        assertThat(followers.execute(id, ANA, PAGE).content()).containsExactly(UserId.of(BERTA));
        assertThat(followed.execute(BERTA, PAGE).total()).isEqualTo(1);

        manage.execute(new UpdateCuratedListCommand(id, ANA, "Lo mejor", null, ListVisibility.PRIVATE));
        assertThat(followed.execute(BERTA, PAGE).total()).isZero();

        unfollow.execute(id, BERTA);
        assertThat(followers.execute(id, ANA, PAGE).total()).isZero();
    }

    private UUID create(ListVisibility visibility) {
        return manage.execute(new CreateCuratedListCommand(ANA, "Lo mejor", null, visibility)).getId().value();
    }
}
