package com.ecobin.bidding_service.dto;

import com.ecobin.bidding_service.enums.BidStatus;

public record UpdateBidStatusRequest(
        BidStatus status,
        Integer sellerId,
        Integer collectorId
) {
}