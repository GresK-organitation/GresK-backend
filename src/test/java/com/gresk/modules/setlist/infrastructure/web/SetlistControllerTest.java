package com.gresk.modules.setlist.infrastructure.web;

import com.gresk.modules.setlist.application.command.ConfirmSetlistCommand;
import com.gresk.modules.setlist.application.command.ProposeSetlistSongCommand;
import com.gresk.modules.setlist.application.command.UpvoteSetlistSongCommand;
import com.gresk.modules.setlist.application.port.in.ConfirmSetlistUseCase;
import com.gresk.modules.setlist.application.port.in.GetSetlistUseCase;
import com.gresk.modules.setlist.application.port.in.ProposeSetlistSongUseCase;
import com.gresk.modules.setlist.application.port.in.UpvoteSetlistSongUseCase;
import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.model.SongTitle;
import com.gresk.modules.setlist.infrastructure.web.mapper.SetlistWebMapper;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({SetlistController.class, SetlistWebMapper.class, SecurityContextService.class})
class SetlistControllerTest {

    private static final UUID FAN = UUID.randomUUID();
    private static final UUID PROMOTER = UUID.randomUUID();
    private static final EventId EVENT = EventId.generate();
    private static final String SETLIST = "/api/v1/setlists/events/" + EVENT.value();

    @Autowired private MockMvc mvc;
    @MockitoBean private GetSetlistUseCase getSetlist;
    @MockitoBean private ProposeSetlistSongUseCase proposeSong;
    @MockitoBean private UpvoteSetlistSongUseCase upvoteSong;
    @MockitoBean private ConfirmSetlistUseCase confirmSetlist;

    private static Setlist setlist() {
        Setlist setlist = Setlist.openFor(EVENT);
        setlist.proposeSong(UserId.of(FAN), new SongTitle("Mourn", "Una"), null);
        setlist.upvote(setlist.getSongs().getFirst().id(), UserId.of(FAN));
        return setlist;
    }

    @Test
    void sinPropuestasSeVeAbiertoYVacio_yConEllasMarcaMiVoto() throws Exception {
        mvc.perform(get(SETLIST).with(fan(FAN))).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DRAFT")).andExpect(jsonPath("$.songs").isEmpty());

        when(getSetlist.execute(EVENT.value())).thenReturn(Optional.of(setlist()));
        mvc.perform(get(SETLIST).with(fan(FAN))).andExpect(jsonPath("$.songs[0].upvotedByCurrentUser").value(true));
        mvc.perform(get(SETLIST).with(fan(PROMOTER))).andExpect(jsonPath("$.songs[0].upvotedByCurrentUser").value(false));
        mvc.perform(get(SETLIST)).andExpect(status().isUnauthorized());
    }

    @Test
    void proponer_devuelve201ConSuDireccionYValida() throws Exception {
        when(proposeSong.execute(new ProposeSetlistSongCommand(EVENT.value(), FAN, "Mourn", "Una", null))).thenReturn(setlist());

        mvc.perform(post(SETLIST + "/songs").with(fan(FAN)).contentType("application/json").content("{\"artist\": \"Mourn\", \"track\": \"Una\"}"))
                .andExpect(status().isCreated()).andExpect(header().string("Location", SETLIST));
        mvc.perform(post(SETLIST + "/songs").with(fan(FAN)).contentType("application/json").content("{\"artist\": \" \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void votarYConfirmar() throws Exception {
        UUID song = UUID.randomUUID();
        when(upvoteSong.execute(new UpvoteSetlistSongCommand(EVENT.value(), song, FAN))).thenReturn(setlist());
        when(confirmSetlist.execute(new ConfirmSetlistCommand(EVENT.value(), PROMOTER))).thenReturn(setlist());

        mvc.perform(post(SETLIST + "/songs/" + song + "/upvotes").with(fan(FAN))).andExpect(status().isOk())
                .andExpect(jsonPath("$.songs[0].upvotes").value(1));
        mvc.perform(post(SETLIST + "/confirm").with(promoter(PROMOTER))).andExpect(status().isOk());
        mvc.perform(post(SETLIST + "/confirm").with(fan(FAN))).andExpect(status().isForbidden());
    }
}
