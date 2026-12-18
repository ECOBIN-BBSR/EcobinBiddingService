package com.ecobin.bidding_service.service;

import com.ecobin.bidding_service.client.PaymentClient;
import com.ecobin.bidding_service.dto.*;
import com.ecobin.bidding_service.entity.Bid;
import com.ecobin.bidding_service.enums.BidStatus;
import com.ecobin.bidding_service.repository.BidRepository;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.ApplicationEventPublisher;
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
    private final ApplicationEventPublisher eventPublisher;
    private final PaymentClient paymentClient;
    private final HttpServletRequest httpServletRequest;

    public BidServiceImpl(
            BidRepository bidRepository,
            ApplicationEventPublisher eventPublisher,
            PaymentClient paymentClient,
            HttpServletRequest httpServletRequest
    ) {
        this.bidRepository = bidRepository;
        this.eventPublisher = eventPublisher;
        this.paymentClient = paymentClient;
        this.httpServletRequest = httpServletRequest;

    }

    // 1. Place a new bid
    @Override
    public BidResponse placeBid(BidRequest request) {

        // Find highest existing bid
        var highestBid = bidRepository
                .findTopByProductIdOrderByBidPriceDesc(
                        request.productId()
                );

        // Validate bid price
        if (highestBid.isPresent()) {

            if (request.bidPrice().compareTo(
                    highestBid.get().getBidPrice()) <= 0) {

                throw new IllegalArgumentException(
                        "Bid price must be greater than current highest bid of "
                                + highestBid.get().getBidPrice()
                );
            }
        }

        // Create bid
        Bid bid = Bid.builder()
                .productId(request.productId())
                .collectorId(request.collectorId())
                .bidPrice(request.bidPrice())
                .status(BidStatus.PENDING)
                .build();

        // Save bid
        Bid savedBid = bidRepository.save(bid);

        // Publish email notification event
        eventPublisher.publishEvent(
                new NewBidPlacedEvent(
                        savedBid.getProductId(),
                        savedBid.getBidPrice(),
                        savedBid.getCreatedAt(),
                        request.recipientEmail()
                )
        );

        return mapToResponse(savedBid);
    }

    // 2. Update an existing pending bid (TO BE IMPLEMENTED IN FUTURE)
    @Override
    @Transactional
    public BidResponse updateBidStatus(
            UUID bidId,
            UpdateBidStatusRequest request
    ) {

        Bid bid = bidRepository.findById(bidId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Bid not found")
                );

        if (bid.getStatus() != BidStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending bids can be updated"
            );
        }

        BidStatus newStatus = request.status();

        if (newStatus != BidStatus.ACCEPTED &&
                newStatus != BidStatus.REJECTED) {
            throw new IllegalArgumentException("Invalid bid status");
        }

        // If seller accepts a bid
        if (newStatus == BidStatus.ACCEPTED) {

            if (request.sellerId() == null ||
                    request.collectorId() == null) {
                throw new IllegalArgumentException(
                        "Seller ID and Collector ID are required"
                );
            }

            // Verify collector belongs to this bid
            if (bid.getCollectorId() != (request.collectorId())) {
                throw new IllegalArgumentException(
                        "Collector ID does not match the bid"
                );
            }

            // Extract JWT
            String authorizationHeader =
                    httpServletRequest.getHeader("Authorization");

            if (authorizationHeader == null ||
                    !authorizationHeader.startsWith("Bearer ")) {
                throw new IllegalStateException("JWT token missing");
            }

            String jwt = authorizationHeader.substring(7);

            // Create payment
            PaymentRequest paymentRequest = new PaymentRequest(
                    bid.getId(),
                    request.sellerId(),
                    request.collectorId()
            );

            paymentClient.createPayment(paymentRequest, jwt);

            // Reject other pending bids
            List<Bid> otherBids =
                    bidRepository.findByProductIdAndIdNot(
                            bid.getProductId(),
                            bid.getId()
                    );

            for (Bid otherBid : otherBids) {
                if (otherBid.getStatus() == BidStatus.PENDING) {
                    otherBid.setStatus(BidStatus.REJECTED);
                }
            }

            bidRepository.saveAll(otherBids);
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