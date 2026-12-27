package com.innbank.innbank_api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import feign.Retryer;


@Configuration
@EnableFeignClients(basePackages = "com.innbank.innbank_api.client")
public class FeignConfig {


    @Bean
    public Retryer retryer(
            @Value("${tipo-cambio.retryer.period:500}") long period,
            @Value("${tipo-cambio.retryer.max-period:2000}") long maxPeriod,
            @Value("${tipo-cambio.retryer.max-attempts:3}") int maxAttempts) {
        return new Retryer.Default(period, maxPeriod, maxAttempts);
    }
}