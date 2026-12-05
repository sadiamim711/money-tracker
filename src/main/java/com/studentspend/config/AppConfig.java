package com.studentspend.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    /**
     * Money Tracker is built around Bangladesh's calendar (UTC+6), including the
     * Saturday-to-Friday spending week. Using an application clock keeps date
     * calculations consistent even if the server itself runs in another zone.
     */
    @Bean
    public Clock applicationClock() {
        return Clock.system(ZoneId.of("Asia/Dhaka"));
    }
}
