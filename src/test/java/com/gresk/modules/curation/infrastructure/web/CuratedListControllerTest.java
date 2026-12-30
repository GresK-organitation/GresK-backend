package com.gresk.modules.curation.infrastructure.web;

import com.gresk.modules.curation.application.command.AddListItemCommand;
import com.gresk.modules.curation.application.command.CreateCuratedListCommand;
import com.gresk.modules.curation.application.command.ReorderListItemsCommand;
import com.gresk.modules.curation.application.command.UpdateCuratedListCommand;
import com.gresk.modules.curation.application.port.in.AddListItemUseCase;
import com.gresk.modules.curation.application.port.in.CreateCuratedListUseCase;
import com.gresk.modules.curation.application.port.in.DeleteCuratedListUseCase;
import com.gresk.modules.curation.application.port.in.DiscoverCuratedListsUseCase;
import com.gresk.modules.curation.application.port.in.FollowListUseCase;
import com.gresk.modules.curation.application.port.in.GetCuratedListUseCase;
import com.gresk.modules.curation.application.port.in.ListFollowedListsUseCase;
import com.gresk.modules.curation.application.port.in.ListListFollowersUseCase;
import com.gresk.modules.curation.application.port.in.ListMyCuratedListsUseCase;
import com.gresk.modules.curation.application.port.in.RemoveListItemUseCase;
import com.gresk.modules.curation.application.port.in.ReorderListItemsUseCase;
import com.gresk.modules.curation.application.port.in.UnfollowListUseCase;
import com.gresk.modules.curation.application.port.in.UpdateCuratedListUseCase;
import com.gresk.modules.curation.domain.exception.CuratedListNotFoundException;
import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.model.ListVisibility;
import com.gresk.modules.curation.domain.model.ListedEntryType;
import com.gresk.modules.curation.infrastructure.web.mapper.CuratedListWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({CuratedListController.class, ListFollowController.class, CuratedListWebMapper.class, SecurityContextService.class})
class CuratedListControllerTest {

    private static final UUID ME = UUID.randomUUID();
    private static final PageQuery PAGE = PageQuery.of(0, 20);
    private static final String LISTS = "/api/v1/lists";
    private static final CuratedList LIST = CuratedList.create(UserId.of(ME), "Lo mejor", null, ListVisibility.PUBLIC);
    private static final UUID ID = LIST.getId().value();
    private static final UUID ENTRY = UUID.randomUUID();
    private static final UUID ITEM = LIST.addItem(ListedEntryType.JOURNAL_ENTRY, ENTRY).id().value();

    @Autowired private MockMvc mvc;
    @MockitoBean private CreateCuratedListUseCase createList;
    @MockitoBean private UpdateCuratedListUseCase updateList;
    @MockitoBean private DeleteCuratedListUseCase deleteList;
    @MockitoBean private GetCuratedListUseCase getList;
    @MockitoBean private ListMyCuratedListsUseCase listMine;
    @MockitoBean private DiscoverCuratedListsUseCase discoverLists;
    @MockitoBean private AddListItemUseCase addItem;
    @MockitoBean private RemoveListItemUseCase removeItem;
    @MockitoBean private ReorderListItemsUseCase reorderItems;
    @MockitoBean private FollowListUseCase followList;
    @MockitoBean private UnfollowListUseCase unfollowList;
    @MockitoBean private ListListFollowersUseCase listFollowers;
    @MockitoBean private ListFollowedListsUseCase listFollowed;

    @Test
    void sinSesionNoSeEntra() throws Exception {
        mvc.perform(get(LISTS + "/mine")).andExpect(status().isUnauthorized());
        mvc.perform(post(LISTS + "/" + ID + "/follow")).andExpect(status().isUnauthorized());
    }

    @Test
    void crear_devuelve201ConSuDireccion() throws Exception {
        when(createList.execute(new CreateCuratedListCommand(ME, "Lo mejor", null, null))).thenReturn(LIST);

        mvc.perform(post(LISTS).with(fan(ME)).contentType(MediaType.APPLICATION_JSON).content("{\"title\": \"Lo mejor\"}"))
                .andExpect(status().isCreated()).andExpect(header().string("Location", LISTS + "/" + ID))
                .andExpect(jsonPath("$.listId").value(ID.toString())).andExpect(jsonPath("$.visibility").value("PUBLIC"))
                .andExpect(jsonPath("$.items[0].itemId").value(ITEM.toString())).andExpect(jsonPath("$.items[0].entryType").value("JOURNAL_ENTRY"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"title\": \" \"}", "{\"title\": \"Lo mejor\", \"visibility\": \"AMIGOS\"}"})
    void conDatosNoValidosNoSeCrea(String body) throws Exception {
        mvc.perform(post(LISTS).with(fan(ME)).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
        verifyNoInteractions(createList);
    }

    @Test
    void leerCambiarYBorrar() throws Exception {
        when(getList.execute(ID, ME)).thenThrow(new CuratedListNotFoundException());
        when(updateList.execute(new UpdateCuratedListCommand(ID, ME, "Otra", "Nueva", ListVisibility.PRIVATE))).thenReturn(LIST);

        mvc.perform(get(LISTS + "/" + ID).with(fan(ME))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CURATED_LIST_NOT_FOUND"));
        mvc.perform(put(LISTS + "/" + ID).with(fan(ME)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"Otra\", \"description\": \"Nueva\", \"visibility\": \"PRIVATE\"}")).andExpect(status().isOk());
        mvc.perform(put(LISTS + "/" + ID).with(fan(ME)).contentType(MediaType.APPLICATION_JSON).content("{\"title\": \"Otra\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete(LISTS + "/" + ID).with(fan(ME))).andExpect(status().isNoContent());
        verify(deleteList).execute(ID, ME);
    }

    @Test
    void losElementosSeAnadenSeOrdenanYSeQuitan() throws Exception {
        when(addItem.execute(new AddListItemCommand(ID, ME, ListedEntryType.JOURNAL_ENTRY, ENTRY))).thenReturn(LIST);
        when(reorderItems.execute(new ReorderListItemsCommand(ID, ME, List.of(ITEM)))).thenReturn(LIST);
        when(removeItem.execute(ID, ME, ITEM)).thenReturn(LIST);

        mvc.perform(post(LISTS + "/" + ID + "/items").with(fan(ME)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"entryType\": \"JOURNAL_ENTRY\", \"entryId\": \"" + ENTRY + "\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.items.length()").value(1));
        mvc.perform(post(LISTS + "/" + ID + "/items").with(fan(ME)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"entryType\": \"DISCO\", \"entryId\": \"" + ENTRY + "\"}")).andExpect(status().isBadRequest());
        mvc.perform(put(LISTS + "/" + ID + "/items/reorder").with(fan(ME)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"itemIds\": [\"" + ITEM + "\"]}")).andExpect(status().isOk());
        mvc.perform(put(LISTS + "/" + ID + "/items/reorder").with(fan(ME)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"itemIds\": []}")).andExpect(status().isBadRequest());
        mvc.perform(delete(LISTS + "/" + ID + "/items/" + ITEM).with(fan(ME))).andExpect(status().isOk());
    }

    @Test
    void losListadosVanPaginados() throws Exception {
        PageResult<CuratedList> page = new PageResult<>(List.of(LIST), PAGE, 1);
        when(listMine.execute(ME, PAGE)).thenReturn(page);
        when(discoverLists.execute(ME, PAGE)).thenReturn(page);
        when(listFollowed.execute(ME, PAGE)).thenReturn(page);
        when(listFollowers.execute(ID, ME, PAGE)).thenReturn(new PageResult<>(List.of(UserId.of(ME)), PAGE, 1));

        for (String path : List.of(LISTS + "/mine", LISTS + "/discover", "/api/v1/users/me/following-lists")) {
            mvc.perform(get(path).with(fan(ME))).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                    .andExpect(jsonPath("$.content[0].title").value("Lo mejor"));
        }
        mvc.perform(get(LISTS + "/" + ID + "/followers").with(fan(ME))).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0]").value(ME.toString()));
    }

    @Test
    void seguirYDejarDeSeguir() throws Exception {
        mvc.perform(post(LISTS + "/" + ID + "/follow").with(fan(ME))).andExpect(status().isNoContent());
        mvc.perform(delete(LISTS + "/" + ID + "/follow").with(fan(ME))).andExpect(status().isNoContent());
        verify(followList).execute(ID, ME);
        verify(unfollowList).execute(ID, ME);
    }
}
