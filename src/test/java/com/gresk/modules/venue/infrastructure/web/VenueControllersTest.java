package com.gresk.modules.venue.infrastructure.web;

import com.gresk.modules.venue.application.command.AddCapacityConfigurationCommand;
import com.gresk.modules.venue.application.command.RegisterVenueCommand;
import com.gresk.modules.venue.application.command.UpsertPromoterVenueProfileCommand;
import com.gresk.modules.venue.application.port.in.AddCapacityConfigurationUseCase;
import com.gresk.modules.venue.application.port.in.GetPromoterVenueProfileUseCase;
import com.gresk.modules.venue.application.port.in.GetVenueUseCase;
import com.gresk.modules.venue.application.port.in.ListVenuesUseCase;
import com.gresk.modules.venue.application.port.in.RegisterVenueUseCase;
import com.gresk.modules.venue.application.port.in.SearchVenuesUseCase;
import com.gresk.modules.venue.application.port.in.UpdateCurfewPolicyUseCase;
import com.gresk.modules.venue.application.port.in.UpdateEvacuationPlanUseCase;
import com.gresk.modules.venue.application.port.in.UpdateLoadingDockSpecUseCase;
import com.gresk.modules.venue.application.port.in.UpdateMunicipalLicenseUseCase;
import com.gresk.modules.venue.application.port.in.UpsertPromoterVenueProfileUseCase;
import com.gresk.modules.venue.application.port.in.VerifyVenueUseCase;
import com.gresk.modules.venue.application.query.ListVenuesQuery;
import com.gresk.modules.venue.domain.exception.PromoterVenueProfileNotFoundException;
import com.gresk.modules.venue.domain.exception.VenueNotEditableException;
import com.gresk.modules.venue.domain.exception.VenueNotFoundException;
import com.gresk.modules.venue.domain.model.PromoterVenueProfile;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.model.VenueEditor;
import com.gresk.modules.venue.domain.model.valueobject.CapacityLayout;
import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;
import com.gresk.modules.venue.infrastructure.web.mapper.VenueWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.VenueId;
import com.gresk.shared.domain.valueobject.Address;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.admin;
import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({VenueController.class, PromoterVenueProfileController.class, VenueWebMapper.class, SecurityContextService.class})
class VenueControllersTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID ID = UUID.randomUUID();
    private static final String VENUES = "/api/v1/venues";
    private static final Venue VENUE = Venue.propose(PromoterId.of(PROMOTER), "Sala",
            new Address("Carrer 1", City.of("Barcelona"), "España"), null, null);

    @Autowired private MockMvc mvc;
    @MockitoBean private RegisterVenueUseCase register;
    @MockitoBean private AddCapacityConfigurationUseCase addCapacity;
    @MockitoBean private UpdateCurfewPolicyUseCase updateCurfew;
    @MockitoBean private UpdateEvacuationPlanUseCase updateEvacuation;
    @MockitoBean private UpdateMunicipalLicenseUseCase updateLicense;
    @MockitoBean private UpdateLoadingDockSpecUseCase updateDock;
    @MockitoBean private GetVenueUseCase getVenue;
    @MockitoBean private VerifyVenueUseCase verifyVenue;
    @MockitoBean private ListVenuesUseCase listVenues;
    @MockitoBean private SearchVenuesUseCase searchVenues;
    @MockitoBean private GetPromoterVenueProfileUseCase getProfile;
    @MockitoBean private UpsertPromoterVenueProfileUseCase upsertProfile;

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    @Test
    void alta_devuelve201ConSuDireccionYLaIdentidadDelToken() throws Exception {
        when(register.execute(any())).thenReturn(VENUE);
        String body = "{\"name\":\"Sala\",\"street\":\"Carrer 1\",\"city\":\"Barcelona\",\"country\":\"España\"}";

        mvc.perform(json(post(VENUES), body).with(promoter(PROMOTER)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", VENUES + "/" + VENUE.getId()))
                .andExpect(jsonPath("$.address.city").value("Barcelona"))
                .andExpect(jsonPath("$.verificationStatus").value("PENDING_VERIFICATION"));
        verify(register).execute(new RegisterVenueCommand(new VenueEditor(PROMOTER, false), "Sala", "Carrer 1", "Barcelona", "España", null, null, null));

        mvc.perform(json(post(VENUES), body).with(admin())).andExpect(status().isCreated());
        verify(register).execute(argThat(command -> command.editor().admin()));
    }

    @Test
    void alta_validaLosCampos() throws Exception {
        mvc.perform(json(post(VENUES), "{\"name\":\"\",\"street\":\"Carrer 1\",\"city\":\"Barcelona\",\"country\":\"España\",\"latitude\":91}")
                        .with(promoter(PROMOTER)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors", hasSize(2)));
        verifyNoInteractions(register);
    }

    @Test
    void lista_vaPorPaginasDe100ComoMucho() throws Exception {
        when(listVenues.execute(any())).thenAnswer(call -> {
            ListVenuesQuery query = call.getArgument(0);
            return new PageResult<>(List.of(VENUE), query.page(), 41);
        });

        mvc.perform(get(VENUES).with(promoter(PROMOTER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Sala"))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.total").value(41));
        mvc.perform(get(VENUES).param("q", "ap").param("status", "VERIFIED").param("page", "1").param("size", "500").with(admin()))
                .andExpect(status().isOk());
        verify(listVenues).execute(new ListVenuesQuery("ap", VerificationStatus.VERIFIED, new PageQuery(1, 100)));
    }

    @Test
    void unFanVeElNombreYLaDireccion_peroNoLaFichaTecnica() throws Exception {
        when(getVenue.execute(ID)).thenReturn(VENUE);

        mvc.perform(get(VENUES + "/" + ID + "/summary").with(fan(UUID.randomUUID())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sala"))
                .andExpect(jsonPath("$.city").value("Barcelona"))
                .andExpect(jsonPath("$.licenses").doesNotExist());
        mvc.perform(get(VENUES + "/" + ID).with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        mvc.perform(get(VENUES + "/" + ID + "/summary")).andExpect(status().isUnauthorized());
    }

    @Test
    void losErroresLleganConSuCodigo() throws Exception {
        when(getVenue.execute(ID)).thenThrow(new VenueNotFoundException(new VenueId(ID)));
        when(addCapacity.execute(any())).thenThrow(new VenueNotEditableException(new VenueId(ID)));

        mvc.perform(get(VENUES + "/" + ID).with(promoter(PROMOTER)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("VENUE_NOT_FOUND"));
        mvc.perform(get(VENUES + "/no-es-un-id").with(promoter(PROMOTER))).andExpect(status().isBadRequest());
        mvc.perform(json(post(VENUES + "/" + ID + "/capacity-configurations"),
                        "{\"code\":\"P\",\"label\":\"Pista\",\"layout\":\"STANDING\",\"maxCapacity\":10}").with(promoter(PROMOTER)))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("VENUE_NOT_EDITABLE"));
        verify(addCapacity).execute(new AddCapacityConfigurationCommand(
                ID, "P", "Pista", CapacityLayout.STANDING, 10, new VenueEditor(PROMOTER, false)));
    }

    @Test
    void laFichaLaEditanPromotorasYEquipo_laSeguridadSoloElEquipo() throws Exception {
        when(updateCurfew.execute(any())).thenReturn(VENUE);
        when(updateDock.execute(any())).thenReturn(VENUE);
        when(updateEvacuation.execute(any())).thenReturn(VENUE);
        when(updateLicense.execute(any())).thenReturn(VENUE);
        when(verifyVenue.execute(any(), any())).thenReturn(VENUE);
        String venue = VENUES + "/" + ID;

        mvc.perform(json(put(venue + "/curfew"), "{\"hardCutoff\":\"03:00\",\"restrictedDays\":[\"SUNDAY\"]}").with(promoter(PROMOTER)))
                .andExpect(status().isOk());
        mvc.perform(json(put(venue + "/loading-dock"), "{\"accessHeightMeters\":3,\"accessWidthMeters\":2,\"maxVehicleWeightKg\":3500,"
                + "\"windowStart\":\"10:00\",\"windowEnd\":\"14:00\",\"dockCount\":1}").with(promoter(PROMOTER))).andExpect(status().isOk());

        String evacuation = "{\"documentAssetId\":\"plan\",\"certifiedCapacity\":800,\"lastReviewedAt\":\"2026-01-10\"}";
        String license = "{\"licenseNumber\":\"1\",\"type\":\"OTHER\",\"issuingAuthority\":\"Ajuntament\",\"validFrom\":\"2026-01-01\",\"validUntil\":\"2027-01-01\"}";
        for (var caller : List.of(promoter(PROMOTER), fan(PROMOTER))) {
            mvc.perform(json(put(venue + "/evacuation-plan"), evacuation).with(caller)).andExpect(status().isForbidden());
            mvc.perform(json(put(venue + "/license"), license).with(caller)).andExpect(status().isForbidden());
            mvc.perform(post(venue + "/verify").with(caller)).andExpect(status().isForbidden());
        }
        mvc.perform(json(put(venue + "/evacuation-plan"), evacuation).with(admin())).andExpect(status().isOk());
        mvc.perform(json(put(venue + "/license"), license).with(admin())).andExpect(status().isOk());
        mvc.perform(post(venue + "/verify").with(admin())).andExpect(status().isOk());
    }

    @Test
    void lasNotasSonDeLaPromotoraDelToken() throws Exception {
        String profile = VENUES + "/" + ID + "/profile";
        when(getProfile.execute(PROMOTER, ID)).thenThrow(new PromoterVenueProfileNotFoundException(new VenueId(ID)));
        when(upsertProfile.execute(any())).thenReturn(PromoterVenueProfile.create(PromoterId.of(PROMOTER), new VenueId(ID)));

        mvc.perform(get(profile).with(promoter(PROMOTER)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("VENUE_PROFILE_NOT_FOUND"));
        mvc.perform(json(put(profile), "{\"contactEmail\":\"no-es-un-correo\"}").with(promoter(PROMOTER))).andExpect(status().isBadRequest());
        mvc.perform(json(put(profile), "{\"internalNotes\":\"Nota\",\"tags\":[\"a\"]}").with(promoter(PROMOTER)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.venueId").value(ID.toString()));
        verify(upsertProfile).execute(new UpsertPromoterVenueProfileCommand(PROMOTER, ID, null, null, null, "Nota", List.of("a")));
        mvc.perform(get(profile).with(admin())).andExpect(status().isForbidden());
    }

    @Test
    void unFanNoEntraYSinSesionTampoco() throws Exception {
        for (String path : List.of("", "/" + ID, "/search?q=a", "/" + ID + "/profile")) {
            mvc.perform(get(VENUES + path).with(fan(PROMOTER))).andExpect(status().isForbidden());
            mvc.perform(get(VENUES + path)).andExpect(status().isUnauthorized());
        }
        verifyNoInteractions(listVenues, getVenue, searchVenues, getProfile);
    }
}
