package org.ikigaidigital;

import org.ikigaidigital.domain.TimeDepositCalculator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Clock;

@SpringBootApplication
public class TimeDepositApplication {

    public static void main(String[] args) {
        SpringApplication.run(TimeDepositApplication.class, args);
    }

    @Bean
    TimeDepositCalculator timeDepositCalculator() {
        return new TimeDepositCalculator();
    }

    /** Where "today" comes from; tests can pass a fixed clock instead. */
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}
