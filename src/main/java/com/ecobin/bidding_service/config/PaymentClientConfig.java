package com.ecobin.bidding_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class PaymentClientConfig {

    @Bean
    public RestClient paymentRestClient(
            @Value("${payment.service.url}") String paymentUrl
    ) {
        return RestClient.builder()
                .baseUrl(paymentUrl)
                .build();
    }
}