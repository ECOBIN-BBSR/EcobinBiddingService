package com.ecobin.bidding_service.client;

import com.ecobin.bidding_service.dto.PaymentRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class PaymentClient {

    private final RestClient restClient;

    public PaymentClient(RestClient paymentRestClient) {
        this.restClient = paymentRestClient;
    }

    public String createPayment(
            PaymentRequest request,
            String jwt
    ) {

        return restClient.post()
                .uri("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_PLAIN)
                .header("Authorization", "Bearer " + jwt)
                .body(request)
                .retrieve()
                .body(String.class);
    }
}