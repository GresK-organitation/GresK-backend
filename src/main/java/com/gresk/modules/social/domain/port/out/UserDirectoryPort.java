package com.gresk.modules.social.domain.port.out;

import com.gresk.modules.social.domain.model.UserSummary;
import com.gresk.modules.user.domain.model.UserId;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface UserDirectoryPort {
    List<UserSummary> search(String query, PageRequest pageRequest);
    List<UserSummary> findSummaries(List<UserId> ids);
    boolean existsById(UserId id);
}
