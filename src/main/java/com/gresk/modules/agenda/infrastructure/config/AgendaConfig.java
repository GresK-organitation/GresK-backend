package com.gresk.modules.agenda.infrastructure.config;

import com.gresk.modules.agenda.infrastructure.adapter.CalendarTokenCipher;
import com.gresk.modules.agenda.infrastructure.adapter.google.GoogleCalendarProperties;
import com.gresk.modules.agenda.infrastructure.adapter.outlook.OutlookProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({GoogleCalendarProperties.class, OutlookProperties.class})
public class AgendaConfig {

    @Bean
    CalendarTokenCipher calendarTokenCipher(@Value("${gresk.agenda.calendar-sync.encryption-key:}") String key) {
        return new CalendarTokenCipher(key);
    }
}
