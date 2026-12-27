package com.innbank.innbank_api.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;


@Configuration
@EnableFeignClients(basePackages = "com.innbank.innbank_api.client")
public class FeignConfig {
}
