package com.portal.prioritisation.config;

import com.portal.prioritisation.service.PriorityCalculator;
import com.portal.prioritisation.service.ScoringWeights;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class AppConfig {

    /** Single source of time for the whole application; tests replace it with a fixed clock. */
    @Bean
    public Clock clock(@Value("${portal.time-zone:Asia/Kolkata}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }

    @Bean
    public PriorityCalculator priorityCalculator() {
        return new PriorityCalculator(ScoringWeights.DEFAULT);
    }
}
