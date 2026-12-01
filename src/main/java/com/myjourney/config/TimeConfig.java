package com.myjourney.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

// Single injectable source of "now" so date logic can be tested against a
// fixed instant instead of the wall clock.
@Configuration
public class TimeConfig {

    // System clock in the JVM's default zone (UTC inside the prod container).
    // Per-user calendar dates are derived from this in UserDateService.
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
