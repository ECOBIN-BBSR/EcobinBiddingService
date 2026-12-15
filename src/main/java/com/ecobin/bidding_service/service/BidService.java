package com.ecobin.bidding_service.service;

import com.ecobin.bidding_service.dto.BidRequest;
import com.ecobin.bidding_service.dto.BidResponse;
import com.ecobin.bidding_service.enums.BidStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface BidService {

    BidResponse placeBid(BidRequest request);

    // 2. Update an existing pending bid (TO BE IMPLEMENTED IN FUTURE)
    BidResponse updateBidStatus(
            UUID bidId,
            BidStatus newStatus
    );

    BidResponse getBidById(UUID bidId);

    List<BidResponse> getBidsByProduct(UUID productId);

    List<BidResponse> getBidsByCollector(int collectorId);

    BidResponse getHighestBidByProduct(UUID productId);

    BidResponse updateBidPrice(
            UUID bidId,
            int collectorId,
            BigDecimal newBidPrice
    );
}