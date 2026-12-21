package com.smartbank.transaction.config;

import com.smartbank.transaction.service.ServiceJwtService;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AccountFeignConfig {

    @Bean
    public RequestInterceptor accountRequestInterceptor(
            ServiceJwtService serviceJwtService) {

        return requestTemplate -> {
            String token = serviceJwtService.generateServiceToken();

            requestTemplate.header(
                    "Authorization",
                    "Bearer " + token
            );
        };
    }
}