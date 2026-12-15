package com.ecobin.bidding_service.service;

import com.ecobin.bidding_service.dto.BidRequest;
import com.ecobin.bidding_service.dto.BidResponse;
import com.ecobin.bidding_service.entity.Bid;
import com.ecobin.bidding_service.enums.BidStatus;
import com.ecobin.bidding_service.repository.BidRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

    @Override
    public BidResponse updateBidPrice(
            UUID bidId,
            int collectorId,
            BigDecimal newBidPrice
    ) {

        // 1. Find the bid
        Bid bid = bidRepository.findById(bidId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Bid not found")
                );

        // 2. Check ownership
        if (bid.getCollectorId() != collectorId) {
            throw new IllegalStateException(
                    "You are not authorized to update this bid"
            );
        }

        // 3. Only pending bids can be updated
        if (bid.getStatus() != BidStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending bids can be updated"
            );
        }

        // 4. Check the 30-minute time limit
        LocalDateTime currentTime = LocalDateTime.now();

        LocalDateTime updateDeadline = bid.getCreatedAt().plusMinutes(30);

        if (currentTime.isAfter(updateDeadline)) {
            throw new IllegalStateException(
                    "Bid can only be updated within 30 minutes of creation"
            );
        }

        // 5. Validate the new bid price
        if (newBidPrice == null || newBidPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Bid price must be greater than zero"
            );
        }

        // 6. Check the highest bid excluding this bid
        var highestBid = bidRepository
                .findTopByProductIdAndIdNotOrderByBidPriceDesc(
                        bid.getProductId(),
                        bid.getId()
                );

        if (highestBid.isPresent()
                && newBidPrice.compareTo(highestBid.get().getBidPrice()) <= 0) {

            throw new IllegalArgumentException(
                    "Bid price must be greater than the current highest bid of "
                            + highestBid.get().getBidPrice()
            );
        }

        // 7. Update only the bid price
        bid.setBidPrice(newBidPrice);

        // @PreUpdate automatically updates updatedAt
        Bid updatedBid = bidRepository.save(bid);

        return mapToResponse(updatedBid);
    }
}