package com.gresk.modules.expense.infrastructure.persistence;

import com.gresk.modules.expense.domain.model.ContractFee;
import com.gresk.modules.expense.domain.model.ExpenseRecord;
import com.gresk.modules.expense.domain.model.ExpenseStatus;
import com.gresk.modules.expense.domain.port.out.ExpenseRepositoryPort;
import com.gresk.modules.finance.domain.model.valueobject.CostSubcategory;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class JdbcExpenseRepository implements ExpenseRepositoryPort {

    private final JdbcTemplate jdbc;

    // Contratos que son un gasto: actuaciones vivas con caché, vinculadas a la producción o a su evento público.
    private static final String FROM_CONTRACTS = """
             FROM contracts c
             JOIN shows s ON s.promoter_id = c.promoter_id
                         AND (c.show_id = s.id OR (c.show_id IS NULL AND c.linked_event_id = s.linked_marketplace_event_id))
            """;
    private static final String COUNTS_AS_EXPENSE = """
             WHERE c.type = 'PERFORMANCE' AND c.fee_amount IS NOT NULL
               AND c.status NOT IN ('CANCELLED', 'VOIDED')
               AND c.promoter_id = ?
            """;
    // La liquidación vigente (la última sin anular) del acuerdo activo del contrato.
    private static final String CURRENT_SETTLEMENT = """
             LEFT JOIN LATERAL (
                   SELECT x.* FROM settlements x JOIN settlement_agreements a ON a.id = x.settlement_agreement_id
                    WHERE a.linked_contract_id = c.id AND a.status = 'ACTIVE' AND x.status <> 'VOIDED'
                    ORDER BY x.calculated_at DESC LIMIT 1) st ON TRUE
            """;

    private static final RowMapper<ExpenseRecord> RECORD = (rs, n) -> new ExpenseRecord(
            uuid(rs, "id"), uuid(rs, "promoter_id"), uuid(rs, "show_id"), uuid(rs, "contract_id"),
            CostSubcategory.valueOf(rs.getString("category")), rs.getString("beneficiary"), rs.getString("concept"),
            rs.getBigDecimal("budget_amount"), rs.getBigDecimal("budget_percentage"), rs.getBigDecimal("actual_amount"),
            rs.getBigDecimal("vat_rate"), rs.getBigDecimal("withholding_rate"), date(rs, "due_date"),
            ExpenseStatus.valueOf(rs.getString("status")), rs.getString("note"), rs.getString("invoice_number"),
            rs.getString("iban"), rs.getString("document_key"), rs.getString("document_name"),
            uuid(rs, "email_attachment_id"), date(rs, "paid_date"), rs.getString("payment_method"));

    @Override
    public void lockProduction(UUID showId, UUID promoterId) {
        jdbc.query("SELECT id FROM shows WHERE id = ? AND promoter_id = ? FOR NO KEY UPDATE", (rs, n) -> null, showId, promoterId);
    }

    @Override
    public List<Production> productions(UUID promoterId, UUID showId) {
        return jdbc.query("""
                SELECT s.id, s.name, s.status, s.scheduled_date, s.linked_marketplace_event_id,
                       COALESCE(t.sold, 0) AS sold, COALESCE(t.used, 0) AS used, COALESCE(t.gross, 0) AS gross,
                       COALESCE(e.currency, 'EUR') AS currency,
                       s.settlement_actual_attendance, s.settlement_actual_revenue, s.settlement_actual_costs,
                       s.settlement_net_result, s.settlement_settled_at
                  FROM shows s
             LEFT JOIN events e ON e.id = s.linked_marketplace_event_id
             LEFT JOIN LATERAL (
                       SELECT COUNT(*) AS sold, COUNT(*) FILTER (WHERE k.status = 'USED') AS used,
                              SUM(COALESCE(k.price_paid, e.amount)) AS gross
                         FROM tickets k WHERE k.event_id = e.id AND k.status IN ('PURCHASED', 'USED')) t ON TRUE
                 WHERE s.promoter_id = ? AND (?::uuid IS NULL OR s.id = ?::uuid)
                 ORDER BY s.scheduled_date DESC NULLS LAST""",
                (rs, n) -> {
                    var settledAt = rs.getTimestamp("settlement_settled_at");
                    var date = rs.getTimestamp("scheduled_date");
                    return new Production(uuid(rs, "id"), rs.getString("name"), rs.getString("status"),
                            date == null ? null : date.toInstant(), uuid(rs, "linked_marketplace_event_id"),
                            rs.getInt("sold"), rs.getInt("used"), rs.getBigDecimal("gross"), rs.getString("currency"),
                            settledAt == null ? null : new Closing(rs.getInt("settlement_actual_attendance"),
                                    rs.getBigDecimal("settlement_actual_revenue"), rs.getBigDecimal("settlement_actual_costs"),
                                    rs.getBigDecimal("settlement_net_result"), settledAt.toInstant()));
                }, promoterId, showId, showId);
    }

    @Override
    public Optional<UUID> showOfEvent(UUID eventId, UUID promoterId) {
        return jdbc.query("SELECT id FROM shows WHERE linked_marketplace_event_id = ? AND promoter_id = ? ORDER BY created_at LIMIT 1",
                (rs, n) -> uuid(rs, "id"), eventId, promoterId).stream().findFirst();
    }

    @Override
    public List<ExpenseRecord> records(UUID promoterId, UUID showId) {
        return jdbc.query("""
                SELECT * FROM production_expenses
                 WHERE promoter_id = ? AND (?::uuid IS NULL OR show_id = ?::uuid)
                 ORDER BY created_at, beneficiary, id""", RECORD, promoterId, showId, showId);
    }

    @Override
    public List<ContractFee> contractFees(UUID promoterId, UUID showId) {
        String filter = " AND (?::uuid IS NULL OR s.id = ?::uuid)";
        Object[] args = {promoterId, showId, showId};
        Map<UUID, List<ContractFee.Installment>> installments = new HashMap<>();
        jdbc.query("""
                SELECT COALESCE(pi.linked_contract_id, sa.linked_contract_id) AS contract, pi.*
                  FROM payment_installments pi
             LEFT JOIN settlements st            ON st.id = pi.linked_settlement_id
             LEFT JOIN settlement_agreements sa  ON sa.id = st.settlement_agreement_id
                 WHERE pi.status <> 'CANCELLED'
                   AND COALESCE(pi.linked_contract_id, sa.linked_contract_id) IN (SELECT c.id """ + " " + FROM_CONTRACTS + COUNTS_AS_EXPENSE + filter + """
                ) ORDER BY pi.due_date, pi.id""",
                rs -> {
                    installments.computeIfAbsent(uuid(rs, "contract"), k -> new ArrayList<>()).add(new ContractFee.Installment(
                            uuid(rs, "id"), rs.getString("purpose"), rs.getString("description"), rs.getBigDecimal("amount"),
                            date(rs, "due_date"), rs.getString("status"), date(rs, "paid_date"),
                            rs.getBigDecimal("wht_withheld_amount")));
                }, args);

        return jdbc.query("""
                SELECT c.id, s.id AS show_id, c.reference_number, c.status, c.party_b_name, c.fee_amount,
                       c.wht_type, c.wht_rate_percentage, c.signed_pdf_asset_id,
                       st.id AS st_id, st.status AS st_status, st.deal_type, st.net_box_office,
                       st.guaranteed_component, st.percentage_component, st.artist_payable_amount
                """ + FROM_CONTRACTS + CURRENT_SETTLEMENT + COUNTS_AS_EXPENSE + filter + " ORDER BY c.fee_amount DESC, c.id",
                (rs, n) -> new ContractFee(uuid(rs, "id"), uuid(rs, "show_id"), rs.getString("reference_number"),
                        rs.getString("status"), rs.getString("party_b_name"), rs.getBigDecimal("fee_amount"),
                        rs.getString("wht_type"), rs.getBigDecimal("wht_rate_percentage"),
                        rs.getString("signed_pdf_asset_id") != null,
                        uuid(rs, "st_id") == null ? null : new ContractFee.Settlement(uuid(rs, "st_id"), rs.getString("st_status"),
                                rs.getString("deal_type"), rs.getBigDecimal("net_box_office"),
                                rs.getBigDecimal("guaranteed_component"), rs.getBigDecimal("percentage_component"),
                                rs.getBigDecimal("artist_payable_amount")),
                        installments.getOrDefault(uuid(rs, "id"), List.of())), args);
    }

    @Override
    public Optional<ExpenseRecord> findRecord(UUID id, UUID promoterId) {
        return jdbc.query("SELECT * FROM production_expenses WHERE id = ? AND promoter_id = ?", RECORD, id, promoterId)
                .stream().findFirst();
    }

    @Override
    public void save(ExpenseRecord e) {
        jdbc.update("""
                INSERT INTO production_expenses (id, promoter_id, show_id, contract_id, category, beneficiary, concept,
                        budget_amount, budget_percentage, actual_amount, vat_rate, withholding_rate, due_date, status,
                        note, invoice_number, iban, document_key, document_name, email_attachment_id, paid_date, payment_method)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET
                        category = EXCLUDED.category, beneficiary = EXCLUDED.beneficiary, concept = EXCLUDED.concept,
                        budget_amount = EXCLUDED.budget_amount, budget_percentage = EXCLUDED.budget_percentage,
                        actual_amount = EXCLUDED.actual_amount, vat_rate = EXCLUDED.vat_rate,
                        withholding_rate = EXCLUDED.withholding_rate, due_date = EXCLUDED.due_date, status = EXCLUDED.status,
                        note = EXCLUDED.note, invoice_number = EXCLUDED.invoice_number, iban = EXCLUDED.iban,
                        document_key = EXCLUDED.document_key, document_name = EXCLUDED.document_name,
                        email_attachment_id = EXCLUDED.email_attachment_id, paid_date = EXCLUDED.paid_date,
                        payment_method = EXCLUDED.payment_method, updated_at = now()
                  WHERE production_expenses.promoter_id = EXCLUDED.promoter_id""",
                e.id(), e.promoterId(), e.showId(), e.contractId(), e.category().name(), e.beneficiary(), e.concept(),
                e.budgetAmount(), e.budgetPercentage(), e.actualAmount(), e.vatRate(), e.withholdingRate(), e.dueDate(),
                e.status().name(), e.note(), e.invoiceNumber(), e.iban(), e.documentKey(), e.documentName(),
                e.emailAttachmentId(), e.paidDate(), e.paymentMethod());
    }

    @Override
    public void delete(UUID id, UUID promoterId) {
        jdbc.update("DELETE FROM production_expenses WHERE id = ? AND promoter_id = ?", id, promoterId);
    }

    @Override
    public Map<String, String> rememberedIbans(UUID promoterId) {
        Map<String, String> ibans = new HashMap<>();
        jdbc.query("""
                SELECT DISTINCT ON (LOWER(beneficiary)) LOWER(beneficiary) AS who, iban FROM production_expenses
                 WHERE promoter_id = ? AND iban IS NOT NULL ORDER BY LOWER(beneficiary), updated_at DESC""",
                rs -> { ibans.put(rs.getString("who"), rs.getString("iban")); }, promoterId);
        return ibans;
    }

    @Override
    public List<SimulatedCost> simulatedCosts(UUID showId) {
        return jdbc.query("""
                SELECT i->>'category' AS category, i->>'label' AS label,
                       ROUND((i->>'amount')::numeric * CASE WHEN i->>'nature' = 'VARIABLE_PER_ATTENDEE'
                             THEN COALESCE(s.confirmed_capacity * s.expected_sellout_percent / 100.0, 0) ELSE 1 END, 2) AS amount
                  FROM shows s CROSS JOIN LATERAL jsonb_array_elements(
                       CASE WHEN jsonb_typeof(s.cost_line_items) = 'array' THEN s.cost_line_items ELSE '[]'::jsonb END) i
                 WHERE s.id = ?""",
                (rs, n) -> new SimulatedCost(rs.getString("category"), rs.getString("label"), rs.getBigDecimal("amount")), showId);
    }

    @Override
    public Optional<String> attachmentName(UUID attachmentId, UUID showId, UUID promoterId) {
        return jdbc.query("""
                SELECT a.filename FROM email_attachments a JOIN email_messages m ON m.id = a.email_id
                 WHERE a.id = ? AND a.promoter_id = ? AND m.show_id = ? AND a.review_status <> 'BLOCKED'""",
                (rs, n) -> rs.getString(1), attachmentId, promoterId, showId).stream().findFirst();
    }

    private static UUID uuid(ResultSet rs, String col) throws SQLException {
        return rs.getObject(col, UUID.class);
    }

    private static LocalDate date(ResultSet rs, String col) throws SQLException {
        return rs.getObject(col, LocalDate.class);
    }
}
