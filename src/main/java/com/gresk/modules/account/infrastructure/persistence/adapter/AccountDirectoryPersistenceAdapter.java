package com.gresk.modules.account.infrastructure.persistence.adapter;

import com.gresk.modules.account.domain.model.AccountSummary;
import com.gresk.modules.account.domain.port.out.AccountDirectoryPort;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.UUID;

/**
 * Modelo de lectura que une la cuenta con las tablas {@code users} y {@code promoters}. Filtrar y paginar a la vez por
 * estado (de aquí) y ciudad (del perfil) necesita un JOIN: con las {@code api} de los módulos habría que traerlo todo.
 */
@Repository
@RequiredArgsConstructor
public class AccountDirectoryPersistenceAdapter implements AccountDirectoryPort {

    private final JdbcClient jdbc;

    @Override
    public PageResult<AccountSummary> findUsers(AccountStatus status, String city, PageQuery page) {
        return find("users", status, city, page);
    }

    @Override
    public PageResult<AccountSummary> findPromoters(AccountStatus status, String city, PageQuery page) {
        return find("promoters", status, city, page);
    }

    /** @param profiles nombre de tabla fijo de esta clase, nunca un dato de la petición */
    private PageResult<AccountSummary> find(String profiles, AccountStatus status, String city, PageQuery page) {
        String from = """
                FROM %s p JOIN accounts a ON a.id = p.account_id
                WHERE (CAST(:status AS varchar) IS NULL OR a.status = :status)
                  AND (CAST(:city AS varchar) IS NULL OR p.city = :city)
                """.formatted(profiles);
        String statusName = status == null ? null : status.name();

        long total = jdbc.sql("SELECT COUNT(*) " + from)
                .param("status", statusName, Types.VARCHAR).param("city", city, Types.VARCHAR)
                .query(Long.class).single();
        var content = jdbc.sql("SELECT p.id, p.name, p.email, p.city, a.status, p.created_at " + from
                        + "ORDER BY p.created_at DESC, p.id LIMIT :limit OFFSET :offset")
                .param("status", statusName, Types.VARCHAR).param("city", city, Types.VARCHAR)
                .param("limit", page.size()).param("offset", page.offset())
                .query(AccountDirectoryPersistenceAdapter::toSummary).list();
        return new PageResult<>(content, page, total);
    }

    private static AccountSummary toSummary(ResultSet row, int rowNumber) throws SQLException {
        return new AccountSummary(row.getObject("id", UUID.class), row.getString("name"), row.getString("email"),
                row.getString("city"), AccountStatus.valueOf(row.getString("status")), row.getTimestamp("created_at").toInstant());
    }
}
