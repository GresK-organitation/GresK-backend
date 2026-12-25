package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.application.dto.FollowRequestDetails;
import com.gresk.modules.social.application.port.in.ListFollowRequestsUseCase;
import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListFollowRequestsService implements ListFollowRequestsUseCase {

    private final FollowRequestRepository requests;
    private final UserDirectory directory;

    @Override
    public PageResult<FollowRequestDetails> execute(UUID targetId, PageQuery page) {
        PageResult<FollowRequest> pending = requests.findPendingFor(UserId.of(targetId), page);
        Map<UserId, UserView> requesters = directory.byId(pending.map(FollowRequest::getRequesterId).content());
        return pending.map(request -> new FollowRequestDetails(requesters.get(request.getRequesterId()), request.getRequestedAt()));
    }
}
