package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.api.CompanyProfileView;
import com.gresk.modules.contract.application.dto.BrandingWithLogo;
import com.gresk.modules.contract.domain.exception.ClauseTemplateNotFoundException;
import com.gresk.modules.contract.domain.exception.ContractBlueprintNotFoundException;
import com.gresk.modules.contract.domain.exception.ContractLinkNotOwnedException;
import com.gresk.modules.contract.domain.exception.ContractLogoNotFoundException;
import com.gresk.modules.contract.domain.exception.InvalidLogoException;
import com.gresk.modules.contract.domain.exception.SystemTemplateReadOnlyException;
import com.gresk.modules.contract.domain.model.BlueprintId;
import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.ClauseTemplateId;
import com.gresk.modules.contract.domain.model.ContractBlueprint;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.Contracts;
import com.gresk.modules.contract.domain.model.valueobject.BlueprintContent;
import com.gresk.modules.contract.domain.model.valueobject.ClauseCategory;
import com.gresk.modules.contract.domain.model.valueobject.ClauseContent;
import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.shared.domain.PageQuery;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Cláusulas propias, plantillas y datos de empresa. */
class TemplateServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final PageQuery PAGE = PageQuery.first(20);

    private final InMemoryClauses clauses = new InMemoryClauses();
    private final InMemoryBlueprints blueprints = new InMemoryBlueprints();
    private final InMemoryCompanies companies = new InMemoryCompanies();
    private final BrandingService branding = new BrandingService(companies, companies);

    private static ClauseContent clause(String title, ContractType type) {
        return new ClauseContent(ClauseCategory.CUSTOM, title, "Texto", List.of(type), null);
    }

    private static BlueprintContent blueprint(String name, UUID logoId) {
        return new BlueprintContent(ContractType.PERFORMANCE, name, List.of(), List.of(), null, ContractLayout.branded(CompanyBranding.none().withLogo(logoId)));
    }

    private static byte[] image(String format, int width, int height) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), format, out);
        return out.toByteArray();
    }

    @Test
    void lasClausulasPropias_seCreanCambianYRetiran() {
        OwnedClauseTemplates owned = new OwnedClauseTemplates(clauses);
        ClauseTemplate system = clauses.save(ClauseTemplate.reconstitute(ClauseTemplateId.generate(), null, "SYS", clause("GresK", ContractType.PERFORMANCE), 1, true));
        ClauseTemplate own = new CreateClauseTemplateService(clauses).execute(PROMOTER, clause("Mía", ContractType.PERFORMANCE));
        UUID id = own.getId().value();
        ListClauseTemplatesService list = new ListClauseTemplatesService(clauses);
        assertThat(list.execute(PROMOTER, ContractType.PERFORMANCE, PAGE).content()).containsExactly(system, own);
        assertThat(list.execute(OTHER, null, PAGE).content()).isEmpty();

        UpdateClauseTemplateService update = new UpdateClauseTemplateService(owned, clauses);
        assertThat(update.execute(id, PROMOTER, clause("Otra", ContractType.TICKETING)).getContent().title()).isEqualTo("Otra");
        assertThatThrownBy(() -> update.execute(id, OTHER, clause("X", ContractType.TICKETING))).isInstanceOf(ClauseTemplateNotFoundException.class);
        DeactivateClauseTemplateService deactivate = new DeactivateClauseTemplateService(owned, clauses);
        assertThatThrownBy(() -> deactivate.execute(system.getId().value(), PROMOTER)).isInstanceOf(SystemTemplateReadOnlyException.class);
        deactivate.execute(id, PROMOTER);
        assertThat(list.execute(PROMOTER, null, PAGE).content()).isEmpty();
    }

    @Test
    void lasPlantillas_seCreanCambianYBorran() throws IOException {
        GetContractBlueprintService get = new GetContractBlueprintService(blueprints);
        ContractLinkGuard guard = new ContractLinkGuard(null, null, null, null, companies);
        SaveContractBlueprintService save = new SaveContractBlueprintService(get, blueprints, guard);
        DeleteContractBlueprintService delete = new DeleteContractBlueprintService(get, blueprints);
        UUID logo = branding.uploadLogo(PROMOTER, image("png", 10, 10)).logo().id();

        UUID id = save.create(PROMOTER, blueprint("Sala", logo)).getId().value();
        assertThatThrownBy(() -> save.create(OTHER, blueprint("Sala", logo))).isInstanceOf(ContractLinkNotOwnedException.class);
        assertThat(save.update(id, PROMOTER, blueprint("Festival", null)).getContent().name()).isEqualTo("Festival");
        assertThatThrownBy(() -> save.update(id, OTHER, blueprint("X", null))).isInstanceOf(ContractBlueprintNotFoundException.class);
        ContractBlueprint system = blueprints.save(ContractBlueprint.reconstitute(BlueprintId.generate(), null, blueprint("GresK", null), Instant.EPOCH, Instant.EPOCH));
        assertThatThrownBy(() -> delete.execute(system.getId().value(), PROMOTER)).isInstanceOf(SystemTemplateReadOnlyException.class);
        assertThatThrownBy(() -> delete.execute(id, OTHER)).isInstanceOf(ContractBlueprintNotFoundException.class);
        delete.execute(id, PROMOTER);
        assertThat(new ListContractBlueprintsService(blueprints).execute(PROMOTER, PAGE).content()).containsExactly(system);
    }

    @Test
    void losDatosDeEmpresa_seGuardanYLosLeenOtrosModulos() {
        CompanyProfileService profile = new CompanyProfileService(companies);
        CompanyProfileApiService api = new CompanyProfileApiService(companies);
        assertThat(profile.find(PROMOTER)).isEmpty();
        assertThat(api.find(PROMOTER)).isEmpty();
        profile.save(PROMOTER, Contracts.PROMOTER);
        assertThat(profile.find(PROMOTER)).contains(Contracts.PROMOTER);
        assertThat(api.find(PROMOTER)).contains(new CompanyProfileView("Mi Promotora SL", "B1", "Calle 1", "ES", "ana@example.com"));
        assertThat(api.find(OTHER)).isEmpty();
    }

    @Test
    void laMarca_conservaElLogoHastaQueSeQuita() throws IOException {
        PromoterBrandingApiService api = new PromoterBrandingApiService(companies, companies);
        assertThat(branding.find(PROMOTER).logo()).isNull();
        assertThat(api.findLogo(PROMOTER)).isEmpty();
        byte[] jpg = image("jpg", 20, 10);
        Logo logo = branding.uploadLogo(PROMOTER, jpg).logo();
        assertThat(logo.contentType()).isEqualTo("image/jpeg");
        assertThat(branding.save(PROMOTER, "#ff3b00", "Pie", false)).isEqualTo(new BrandingWithLogo(new CompanyBranding(logo.id(), "#FF3B00", "Pie"), logo));
        assertThat(api.findLogo(PROMOTER)).contains(jpg);
        assertThat(branding.save(PROMOTER, null, null, true).logo()).isNull();
        assertThat(branding.getLogo(logo.id(), PROMOTER)).as("los contratos antiguos lo siguen usando").isEqualTo(logo);
        assertThatThrownBy(() -> branding.getLogo(logo.id(), OTHER)).isInstanceOf(ContractLogoNotFoundException.class);
    }

    @Test
    void unLogoQueNoVale_seRechaza() throws IOException {
        byte[] png = image("png", 10, 10);
        byte[] damaged = Arrays.copyOf(png, 20);
        byte[] onlyHeader = Arrays.copyOf(png, 40);
        for (byte[] content : List.of("<svg/>".getBytes(), damaged, onlyHeader, new byte[500 * 1024 + 1], image("png", 4001, 1))) {
            assertThatThrownBy(() -> branding.uploadLogo(PROMOTER, content)).isInstanceOf(InvalidLogoException.class);
        }
        assertThat(branding.find(PROMOTER).logo()).isNull();
    }
}
