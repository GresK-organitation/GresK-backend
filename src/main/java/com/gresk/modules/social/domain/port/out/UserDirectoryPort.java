package com.gresk.modules.social.domain.port.out;

import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.social.domain.model.UserSummary;
import com.gresk.shared.domain.id.UserId;

import java.util.List;

public interface UserDirectoryPort {
    List<UserSummary> search(String query, PageQuery page);
    List<UserSummary> findSummaries(List<UserId> ids);
    boolean existsById(UserId id);
}
