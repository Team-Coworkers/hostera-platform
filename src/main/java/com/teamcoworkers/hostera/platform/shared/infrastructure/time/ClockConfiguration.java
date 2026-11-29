package com.teamcoworkers.hostera.platform.shared.infrastructure.time;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Provides the system clock in UTC; the time zone of the properties is applied by {@link ZonedPropertyClock}. */
@Configuration
public class ClockConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
