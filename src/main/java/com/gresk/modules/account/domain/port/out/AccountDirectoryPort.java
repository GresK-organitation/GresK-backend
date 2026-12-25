package com.gresk.modules.account.domain.port.out;

import com.gresk.modules.account.domain.model.AccountSummary;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

/** Cuentas con los datos de su perfil, para administración. Un filtro {@code null} no se aplica. */
public interface AccountDirectoryPort {

    PageResult<AccountSummary> findUsers(AccountStatus status, String city, PageQuery page);

    PageResult<AccountSummary> findPromoters(AccountStatus status, String city, PageQuery page);
}
