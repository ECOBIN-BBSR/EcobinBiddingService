package com.ecobin.bidding_service.controller;

import com.ecobin.bidding_service.dto.BidRequest;
import com.ecobin.bidding_service.dto.BidResponse;
import com.ecobin.bidding_service.dto.UpdateBidRequest;
import com.ecobin.bidding_service.dto.UpdateBidStatusRequest;
import com.ecobin.bidding_service.service.BidService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bids")
public class BidController {

    private final BidService bidService;

    public BidController(BidService bidService) {
        this.bidService = bidService;
    }

    // 1. Place a new bid
    @PostMapping
    public ResponseEntity<BidResponse> placeBid(
            @Valid @RequestBody BidRequest request) {

        BidResponse response = bidService.placeBid(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Update an existing bid status
    @PutMapping("/{bidId}/status")
    public ResponseEntity<BidResponse> updateBidStatus(
            @PathVariable UUID bidId,
            @RequestBody UpdateBidStatusRequest request
    ) {
        BidResponse response = bidService.updateBidStatus(
                bidId,
                request.status()
        );

        return ResponseEntity.ok(response);
    }

    // 3. Get a bid by ID
    @GetMapping("/{bidId}")
    public ResponseEntity<BidResponse> getBidById(
            @PathVariable UUID bidId) {

        return ResponseEntity.ok(
                bidService.getBidById(bidId)
        );
    }

    // 4. Get all bids for a product
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<BidResponse>> getBidsByProduct(
            @PathVariable UUID productId) {

        return ResponseEntity.ok(
                bidService.getBidsByProduct(productId)
        );
    }

    // 5. Get all bids by a collector
    @GetMapping("/collector/{collectorId}")
    public ResponseEntity<List<BidResponse>> getBidsByCollector(
            @PathVariable int collectorId) {

        return ResponseEntity.ok(
                bidService.getBidsByCollector(collectorId)
        );
    }

    // 6. Get highest bid for a product
    @GetMapping("/product/{productId}/highest")
    public ResponseEntity<BidResponse> getHighestBidByProduct(
            @PathVariable UUID productId) {

        return ResponseEntity.ok(
                bidService.getHighestBidByProduct(productId)
        );
    }
    // 7. Update bid price within 30 minutes
    @PutMapping("/{bidId}/price")
    public ResponseEntity<BidResponse> updateBidPrice(
            @PathVariable UUID bidId,
            @RequestParam int collectorId,
            @Valid @RequestBody UpdateBidRequest request
    ) {

        BidResponse response = bidService.updateBidPrice(
                bidId,
                collectorId,
                request.bidPrice()
        );

        return ResponseEntity.ok(response);
    }
}