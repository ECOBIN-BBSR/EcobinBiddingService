package com.ecobin.bidding_service.email;

import com.ecobin.bidding_service.dto.NewBidPlacedEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
public class BidEmailListener {

    private final EmailService emailService;

    public BidEmailListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleNewBid(NewBidPlacedEvent event) {

        try {
            emailService.sendNewBidNotification(
                    event.bidPrice(),
                    event.createdAt(),
                    event.recipientEmail()
            );

            System.out.println("New bid notification email sent!");

        } catch (Exception e) {

                System.err.println("Failed to send bid notification: "
                        + e.getMessage());

                e.printStackTrace();
            }
        }
    }
