package com.gresk.modules.account.infrastructure.web;

import com.gresk.modules.account.application.command.RegisterUserAccountCommand;
import com.gresk.modules.account.application.dto.Session;
import com.gresk.modules.account.application.port.in.CheckEmailUseCase;
import com.gresk.modules.account.application.port.in.LoginUseCase;
import com.gresk.modules.account.application.port.in.LogoutUseCase;
import com.gresk.modules.account.application.port.in.RefreshSessionUseCase;
import com.gresk.modules.account.application.port.in.RegisterPromoterAccountUseCase;
import com.gresk.modules.account.application.port.in.RegisterUserAccountUseCase;
import com.gresk.modules.account.domain.model.AuthToken;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static com.gresk.support.Callers.image;
import static com.gresk.support.Callers.json;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({AuthController.class, RefreshTokenCookie.class})
class AuthControllerTest {

    @Autowired private MockMvc mvc;
    @MockitoBean private RegisterUserAccountUseCase registerUser;
    @MockitoBean private RegisterPromoterAccountUseCase registerPromoter;
    @MockitoBean private LoginUseCase login;
    @MockitoBean private CheckEmailUseCase checkEmail;
    @MockitoBean private RefreshSessionUseCase refresh;
    @MockitoBean private LogoutUseCase logout;

    @Test
    void registrarUnFanDevuelveSuIdYDondeVerSuPerfil() throws Exception {
        AccountId id = AccountId.generate();
        when(registerUser.execute(any())).thenReturn(id);

        mvc.perform(multipart("/api/v1/auth/register/user").file(image("avatar")).file(data("web-1@example.com", "Laura")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/users/me/dashboard"))
                .andExpect(jsonPath("$.accountId").value(id.value().toString()));

        ArgumentCaptor<RegisterUserAccountCommand> command = ArgumentCaptor.forClass(RegisterUserAccountCommand.class);
        verify(registerUser).execute(command.capture());
        assertThat(command.getValue().avatar().isEmpty()).isFalse();
        assertThat(command.getValue().musicGenres()).containsExactly("ROCK");
    }

    @Test
    void losDatosQueNoCabenSeRechazanConSuCampo() throws Exception {
        mvc.perform(multipart("/api/v1/auth/register/user").file(data("web-2@example.com", "x".repeat(101))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors", hasSize(1)));
        mvc.perform(multipart("/api/v1/auth/register/promoter").file(data("web-3@example.com", "Sala")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(2)));   // faltan calle y país
        verifyNoInteractions(registerUser, registerPromoter);
    }

    @Test
    void entrarDejaElRefreshTokenEnUnaCookieQueElJavaScriptNoLee() throws Exception {
        when(login.execute(any())).thenReturn(new Session(new AuthToken("jwt", 900), "secreto"));

        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"web-4@example.com\",\"password\":\"clave\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt"))
                .andExpect(jsonPath("$.refreshToken").doesNotExist())
                .andExpect(header().string("Set-Cookie", allOf(containsString("gresk_refresh=secreto"), containsString("HttpOnly"))));
    }

    private static MockMultipartFile data(String email, String name) {
        return json("data", "{\"email\":\"%s\",\"password\":\"clave\",\"name\":\"%s\",\"city\":\"Barcelona\",\"musicGenres\":[\"ROCK\"]}"
                .formatted(email, name));
    }
}
