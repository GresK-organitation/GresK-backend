package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.application.dto.FollowRequestView;
import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.modules.social.domain.model.UserSummary;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.domain.port.out.UserDirectoryPort;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListIncomingFollowRequestsService {

    private final FollowRequestRepository followRequestRepository;
    private final UserDirectoryPort userDirectoryPort;

    public List<FollowRequestView> execute(UserId targetId, int page, int size) {
        List<FollowRequest> requests = followRequestRepository.findPendingIncoming(targetId, PageRequest.of(page, size));
        if (requests.isEmpty()) {
            return List.of();
        }

        List<UserId> requesterIds = requests.stream().map(FollowRequest::getRequesterId).toList();
        Map<UserId, UserSummary> summaries = userDirectoryPort.findSummaries(requesterIds).stream()
                .collect(Collectors.toMap(UserSummary::id, Function.identity()));

        return requests.stream()
                .map(r -> new FollowRequestView(summaries.get(r.getRequesterId()), r.getCreatedAt()))
                .toList();
    }
}
