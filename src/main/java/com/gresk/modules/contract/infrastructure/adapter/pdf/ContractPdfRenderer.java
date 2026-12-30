package com.gresk.modules.contract.infrastructure.adapter.pdf;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.ContractClause;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import com.gresk.modules.contract.domain.model.valueobject.FinancialTerms;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.domain.port.out.ContractPdfRendererPort;
import com.gresk.modules.contract.domain.service.ContractTokens;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.function.UnaryOperator;

/** Decide qué lleva el PDF de un contrato y en qué orden. Cómo se ve cada pieza es cosa de {@link ContractPdfLayout}. */
@Component
public class ContractPdfRenderer implements ContractPdfRendererPort {

    @Override
    public byte[] render(Contract contract, String artistName, Logo logo) {
        ContractLayout layout = contract.getLayout() != null ? contract.getLayout() : ContractLayout.branded(CompanyBranding.none());
        UnaryOperator<String> resolve = text -> {
            String resolved = ContractTokens.resolve(text, contract, artistName);
            return resolved == null ? "" : resolved;
        };
        try (ByteArrayOutputStream out = new ByteArrayOutputStream(); ContractPdfLayout page = new ContractPdfLayout(out, layout)) {
            if (logo != null) page.logo(logo.content());
            page.header(layout.title() != null ? layout.title() : ContractPdfTexts.title(contract.getType()), "Ref: " + contract.getReferenceNumber());
            if (layout.intro() != null) page.intro(resolve.apply(layout.intro()));
            terms(page, contract.getTerms(), resolve);
            page.close();
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("No se ha podido generar el PDF del contrato " + contract.getId(), e);
        }
    }

    private static void terms(ContractPdfLayout page, ContractTerms terms, UnaryOperator<String> resolve) {
        page.section("PARTES CONTRATANTES");
        page.sideBySide("PARTE A", ContractPdfTexts.party(terms.partyA()), "PARTE B", ContractPdfTexts.party(terms.partyB()));
        if (terms.performance() != null) {
            page.section("DETALLES DE LA ACTUACIÓN");
            ContractPdfTexts.performance(terms.performance()).forEach(page::text);
        }
        if (terms.financial() != null) {
            page.section("CONDICIONES ECONÓMICAS");
            financial(page, terms.financial());
        }
        if (!terms.clauses().isEmpty()) {
            page.section("CLÁUSULAS");
            clauses(page, terms.clauses(), resolve);
        }
        page.signatures(ContractPdfTexts.placeAndDate(terms), "Firma · Parte A", "Firma · Parte B");
    }

    private static void financial(ContractPdfLayout page, FinancialTerms terms) {
        if (terms.feeAmount() != null) page.strong("Caché: " + ContractTokens.money(terms.feeAmount(), terms.feeCurrency()));
        if (!terms.paymentTerms().isEmpty()) {
            page.table(new float[]{4, 1, 2}, List.of("Concepto", "%", "Método"),
                    terms.paymentTerms().stream().map(ContractPdfTexts::payment).toList());
        }
        if (terms.withholdingTax() != null && terms.withholdingTax().applies()) {
            page.text(ContractPdfTexts.withholding(terms.withholdingTax(), terms.feeCurrency()));
        }
    }

    private static void clauses(ContractPdfLayout page, List<ContractClause> clauses, UnaryOperator<String> resolve) {
        int number = 1;
        for (ContractClause clause : clauses) {
            page.clause(number++ + ". " + resolve.apply(clause.title()), resolve.apply(clause.content()));
        }
    }
}
