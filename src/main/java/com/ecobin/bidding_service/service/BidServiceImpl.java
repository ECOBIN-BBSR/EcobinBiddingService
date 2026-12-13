package com.ecobin.bidding_service.service;

import com.ecobin.bidding_service.dto.BidRequest;
import com.ecobin.bidding_service.dto.BidResponse;
import com.ecobin.bidding_service.entity.Bid;
import com.ecobin.bidding_service.enums.BidStatus;
import com.ecobin.bidding_service.repository.BidRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class BidServiceImpl implements BidService {

    private final BidRepository bidRepository;

    public BidServiceImpl(BidRepository bidRepository) {
        this.bidRepository = bidRepository;
    }

    // 1. Place a new bid
    @Override
    public BidResponse placeBid(BidRequest request) {

        // Find the highest existing bid for this product
        var highestBid = bidRepository
                .findTopByProductIdOrderByBidPriceDesc(request.productId());

        // Validate the new bid
        if (highestBid.isPresent()) {

            if (request.bidPrice().compareTo(
                    highestBid.get().getBidPrice()) <= 0) {

                throw new IllegalArgumentException(
                        "Bid price must be greater than the current highest bid of "
                                + highestBid.get().getBidPrice()
                );
            }
        }

        // Create new bid
        Bid bid = Bid.builder()
                .productId(request.productId())
                .collectorId(request.collectorId())
                .bidPrice(request.bidPrice())
                .status(BidStatus.PENDING)
                .build();

        // Save bid
        Bid savedBid = bidRepository.save(bid);

        return mapToResponse(savedBid);
    }

    // 2. Update an existing pending bid (TO BE IMPLEMENTED IN FUTURE)
    @Override
    public BidResponse updateBidStatus(
            UUID bidId,
            BidStatus newStatus
    ) {

        Bid bid = bidRepository.findById(bidId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Bid not found"));

        if (bid.getStatus() != BidStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending bids can be updated");
        }

        bid.setStatus(newStatus);

        Bid updatedBid = bidRepository.save(bid);

        return mapToResponse(updatedBid);
    }

    // 3. Get bid by ID
    @Override
    @Transactional(readOnly = true)
    public BidResponse getBidById(UUID bidId) {

        Bid bid = bidRepository.findById(bidId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Bid not found"));

        return mapToResponse(bid);
    }

    // 4. Get all bids for a product
    @Override
    @Transactional(readOnly = true)
    public List<BidResponse> getBidsByProduct(UUID productId) {

        return bidRepository.findByProductId(productId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // 5. Get all bids by a collector
    @Override
    @Transactional(readOnly = true)
    public List<BidResponse> getBidsByCollector(int collectorId) {

        return bidRepository.findByCollectorId(collectorId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // 6. Get highest bid for a product
    @Override
    @Transactional(readOnly = true)
    public BidResponse getHighestBidByProduct(UUID productId) {

        Bid highestBid = bidRepository
                .findTopByProductIdOrderByBidPriceDesc(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No bids found for this product"
                        )
                );

        return mapToResponse(highestBid);
    }

    // Convert Entity to Response DTO
    private BidResponse mapToResponse(Bid bid) {

        return new BidResponse(
                        bid.getId(),
                        bid.getProductId(),
                        bid.getCollectorId(),
                        bid.getBidPrice(),
                        bid.getStatus(),
                        bid.getPreBook(),
                        bid.getCreatedAt(),
                        bid.getUpdatedAt()
                );
    }
}