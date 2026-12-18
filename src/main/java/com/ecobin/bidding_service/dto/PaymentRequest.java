package com.ecobin.bidding_service.dto;

import java.util.UUID;

public record PaymentRequest(
        UUID bidId,
        Integer sellerId,
        Integer collectorId
) {}