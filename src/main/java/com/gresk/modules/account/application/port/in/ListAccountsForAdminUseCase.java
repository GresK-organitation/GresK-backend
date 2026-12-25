package com.gresk.modules.account.application.port.in;

import com.gresk.modules.account.application.query.ListAccountsQuery;
import com.gresk.modules.account.domain.model.AccountSummary;
import com.gresk.shared.domain.PageResult;

/** Los listados del panel de administración, de la cuenta más nueva a la más antigua. */
public interface ListAccountsForAdminUseCase {

    PageResult<AccountSummary> users(ListAccountsQuery query);

    PageResult<AccountSummary> promoters(ListAccountsQuery query);
}
