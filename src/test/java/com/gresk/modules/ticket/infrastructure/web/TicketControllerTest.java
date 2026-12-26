package com.gresk.modules.ticket.infrastructure.web;

import com.gresk.modules.ticket.application.command.PurchaseTicketCommand;
import com.gresk.modules.ticket.application.command.ScanTicketCommand;
import com.gresk.modules.ticket.application.dto.EventAccessStats;
import com.gresk.modules.ticket.application.dto.EventSalesTimeline;
import com.gresk.modules.ticket.application.dto.PurchasedTicket;
import com.gresk.modules.ticket.application.port.in.GetEventAccessStatsUseCase;
import com.gresk.modules.ticket.application.port.in.GetEventSalesTimelineUseCase;
import com.gresk.modules.ticket.application.port.in.GetTicketQrUseCase;
import com.gresk.modules.ticket.application.port.in.GetUserTicketsUseCase;
import com.gresk.modules.ticket.application.port.in.PurchaseTicketUseCase;
import com.gresk.modules.ticket.application.port.in.ScanTicketUseCase;
import com.gresk.modules.ticket.application.query.GetTicketQrQuery;
import com.gresk.modules.ticket.domain.model.PaymentMode;
import com.gresk.modules.ticket.domain.model.QrCode;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.infrastructure.web.mapper.TicketWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({TicketController.class, TicketWebMapper.class, SecurityContextService.class})
class TicketControllerTest {

    private static final UUID USER = UUID.randomUUID();
    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();
    private static final Ticket TICKET = Ticket.reconstitute(TicketId.generate(), UserId.of(USER), new EventId(EVENT), QrCode.of("qr"),
            TicketStatus.PURCHASED, Instant.parse("2026-12-01T10:00:00Z"), null, BigDecimal.TEN, null);
    private static final UUID ID = TICKET.getId().value();

    @Autowired private MockMvc mvc;
    @MockitoBean private PurchaseTicketUseCase purchaseTicket;
    @MockitoBean private ScanTicketUseCase scanTicket;
    @MockitoBean private GetUserTicketsUseCase getUserTickets;
    @MockitoBean private GetTicketQrUseCase getTicketQr;
    @MockitoBean private GetEventSalesTimelineUseCase getSalesTimeline;
    @MockitoBean private GetEventAccessStatsUseCase getAccessStats;

    @Test
    void comprar_devuelve201ConSuDireccionYLaIdentidadDelToken() throws Exception {
        when(purchaseTicket.execute(new PurchaseTicketCommand(USER, EVENT, null))).thenReturn(new PurchasedTicket(TICKET, PaymentMode.SIMULATED));

        mvc.perform(post("/api/v1/tickets").with(fan(USER)).contentType("application/json").content("{\"eventId\": \"" + EVENT + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/tickets/" + ID + "/qr"))
                .andExpect(jsonPath("$.purchasedAt").value("2026-12-01T10:00:00Z"))
                .andExpect(jsonPath("$.paymentMode").value("SIMULATED"));
        mvc.perform(post("/api/v1/tickets").with(fan(USER)).contentType("application/json").content("{}")).andExpect(status().isBadRequest());
    }

    @Test
    void misEntradas_vanPorPaginas() throws Exception {
        when(getUserTickets.execute(USER, PageQuery.of(1, 5))).thenReturn(new PageResult<>(List.of(TICKET), PageQuery.of(1, 5), 6));

        mvc.perform(get("/api/v1/users/me/tickets").param("page", "1").param("size", "5").with(fan(USER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].qrCode").value("qr"))
                .andExpect(jsonPath("$.total").value(6));
    }

    @Test
    void elQrEsUnaImagen() throws Exception {
        when(getTicketQr.execute(new GetTicketQrQuery(ID, USER))).thenReturn(new byte[]{1, 2});
        mvc.perform(get("/api/v1/tickets/" + ID + "/qr").with(fan(USER)))
                .andExpect(status().isOk()).andExpect(content().contentType("image/png")).andExpect(content().bytes(new byte[]{1, 2}));
    }

    @Test
    void escanear_soloPromotorasYConUnCodigoValido() throws Exception {
        when(scanTicket.execute(new ScanTicketCommand(ID, PROMOTER))).thenReturn(TICKET);

        mvc.perform(post("/api/v1/tickets/" + ID + "/scan").with(promoter(PROMOTER))).andExpect(status().isOk());
        mvc.perform(post("/api/v1/tickets/" + ID + "/scan").with(fan(USER))).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/tickets/otro-codigo/scan").with(promoter(PROMOTER))).andExpect(status().isBadRequest());
    }

    @Test
    void ventasYAccesoDeMiEvento() throws Exception {
        LocalDate day = LocalDate.of(2026, 12, 1);
        when(getSalesTimeline.execute(EVENT, PROMOTER)).thenReturn(new EventSalesTimeline(EVENT, 100, 1, BigDecimal.TEN, "EUR", null,
                List.of(new EventSalesTimeline.Day(day, 1, 1)), BigDecimal.TEN,
                List.of(new EventSalesTimeline.PriceTier(BigDecimal.TEN, day, 1, BigDecimal.TEN))));
        Instant now = Instant.parse("2026-12-01T20:00:00Z");
        when(getAccessStats.execute(EVENT, PROMOTER)).thenReturn(new EventAccessStats(EVENT, 100, 2, 1, now,
                List.of(new EventAccessStats.Slot(now, 1)), List.of(new EventAccessStats.Scan(ID, now))));

        mvc.perform(get("/api/v1/events/" + EVENT + "/sales-timeline").with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$.days[0].date").value("2026-12-01")).andExpect(jsonPath("$.prices[0].sold").value(1));
        mvc.perform(get("/api/v1/events/" + EVENT + "/access-stats").with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$.slots[0].count").value(1)).andExpect(jsonPath("$.recent[0].ticketId").value(ID.toString()));
        mvc.perform(get("/api/v1/events/" + EVENT + "/access-stats").with(fan(USER))).andExpect(status().isForbidden());
    }
}
