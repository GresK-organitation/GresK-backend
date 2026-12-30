package com.gresk.modules.account.infrastructure.web;

import com.gresk.modules.account.application.port.in.ActivateAccountUseCase;
import com.gresk.modules.account.application.port.in.ListAccountsForAdminUseCase;
import com.gresk.modules.account.application.port.in.SuspendAccountUseCase;
import com.gresk.modules.account.application.query.ListAccountsQuery;
import com.gresk.modules.account.domain.model.AccountSummary;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.admin;
import static com.gresk.support.Callers.promoter;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest(AdminAccountController.class)
class AdminAccountControllerTest {

    @Autowired private MockMvc mvc;
    @MockitoBean private ActivateAccountUseCase activate;
    @MockitoBean private SuspendAccountUseCase suspend;
    @MockitoBean private ListAccountsForAdminUseCase list;

    @Test
    void losListadosVanPaginadosYConUnMaximoDeCien() throws Exception {
        PageQuery page = new PageQuery(1, 100);
        AccountSummary account = new AccountSummary(UUID.randomUUID(), "Sala", "sala@example.com", "Barcelona", AccountStatus.PENDING, Instant.EPOCH);
        when(list.promoters(new ListAccountsQuery("Barcelona", "PENDING", page))).thenReturn(new PageResult<>(List.of(account), page, 101));

        mvc.perform(get("/api/v1/admin/promoters?city=Barcelona&status=PENDING&page=1&size=5000").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(101))
                .andExpect(jsonPath("$.size").value(100))
                .andExpect(jsonPath("$.content[0].status").value("PENDING"))
                .andExpect(jsonPath("$.content[0].createdAt").value("1970-01-01T00:00:00Z"));
    }

    @Test
    void lasDosRutasDeAprobarHacenLoMismoYSoloParaAdmins() throws Exception {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        mvc.perform(patch("/api/v1/admin/account/" + first + "/approve").with(admin())).andExpect(status().isNoContent());
        mvc.perform(patch("/api/v1/admin/promoter/" + second + "/active").with(admin())).andExpect(status().isNoContent());
        mvc.perform(patch("/api/v1/admin/account/" + first + "/approve").with(promoter(first))).andExpect(status().isForbidden());

        verify(activate).execute(first);
        verify(activate).execute(second);
        verifyNoMoreInteractions(activate);
    }
}
