package com.gresk.modules.rider.infrastructure.scheduling;

import com.gresk.modules.rider.application.port.in.SendRiderAlertsUseCase;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class RiderAlertSchedulerTest {

    @Test
    void lanzaLosAvisos() {
        SendRiderAlertsUseCase send = mock(SendRiderAlertsUseCase.class);
        new RiderAlertScheduler(send).sendAlerts();
        verify(send).execute();
    }
}
