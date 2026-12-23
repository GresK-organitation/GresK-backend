package com.gresk.modules.social.domain.model;

import com.gresk.modules.social.domain.exception.CannotFollowSelfException;
import com.gresk.modules.social.domain.exception.FollowRequestNotFoundException;
import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FollowRequestTest {

    private final FollowRequest request = FollowRequest.create(UserId.of(UUID.randomUUID()), UserId.of(UUID.randomUUID()));

    @Test
    void nacePendienteYSoloSeContestaUnaVez() {
        assertThat(request.isPending()).isTrue();
        assertThat(request.getRespondedAt()).isNull();

        request.accept();

        assertThat(request.getStatus()).isEqualTo(FollowRequestStatus.ACCEPTED);
        assertThat(request.getRespondedAt()).isNotNull();
        assertThatThrownBy(request::accept).isInstanceOf(FollowRequestNotFoundException.class);
        assertThatThrownBy(request::reject).isInstanceOf(FollowRequestNotFoundException.class);
    }

    @Test
    void trasContestarlaSePuedeReabrir() {
        request.reject();
        request.reopen();

        assertThat(request.isPending()).isTrue();
        assertThat(request.getRespondedAt()).isNull();
    }

    @Test
    void reabrirUnaPendienteNoLaCambia() {
        Instant asked = request.getRequestedAt();
        request.reopen();
        assertThat(request.getRequestedAt()).isEqualTo(asked);
    }

    @Test
    void nadieSePideSeguirseASiMismo() {
        UserId me = UserId.of(UUID.randomUUID());
        assertThatThrownBy(() -> FollowRequest.create(me, me)).isInstanceOf(CannotFollowSelfException.class);
    }
}
