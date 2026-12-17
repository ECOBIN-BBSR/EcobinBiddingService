package com.ecobin.bidding_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record NewBidPlacedEvent(
        UUID productId,
        BigDecimal bidPrice,
        LocalDateTime createdAt,
        String recipientEmail
) {}