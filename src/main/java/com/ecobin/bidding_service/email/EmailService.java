
package com.ecobin.bidding_service.email;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendNewBidNotification(
            BigDecimal bidPrice,
            LocalDateTime createdAt,
            String recipientEmail
    ) throws MessagingException {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

        String formattedDateTime = createdAt
                .atZone(ZoneId.systemDefault())
                .withZoneSameInstant(ZoneId.of("Asia/Kolkata"))
                .format(formatter);

        String subject = "New Bid Received - Ecobin";

        String htmlBody = """
                <!DOCTYPE html>
                <html>
                <body style="margin:0; padding:0; background-color:#f4f7f4;
                             font-family:Arial, Helvetica, sans-serif;">

                    <table width="100%%" cellpadding="0" cellspacing="0"
                           style="padding:30px 10px; background-color:#f4f7f4;">
                        <tr>
                            <td align="center">

                                <table width="600" cellpadding="0" cellspacing="0"
                                       style="max-width:600px; width:100%%;
                                              background:#ffffff;
                                              border-radius:12px;
                                              overflow:hidden;">

                                    <!-- Header -->
                                    <tr>
                                        <td style="background-color:#15803d;
                                                   padding:30px;
                                                   text-align:center;">
                                            <h1 style="color:#ffffff;
                                                       margin:0;
                                                       font-size:28px;">
                                                ECOBIN
                                            </h1>
                                            <p style="color:#dcfce7;
                                                      margin:8px 0 0;
                                                      font-size:14px;">
                                                Making Recycling Rewarding
                                            </p>
                                        </td>
                                    </tr>

                                    <!-- Main Content -->
                                    <tr>
                                        <td style="padding:35px 30px;">

                                            <h2 style="color:#15803d;
                                                       font-size:22px;
                                                       margin-top:0;">
                                                New Bid Received!
                                            </h2>

                                            <p style="color:#374151;
                                                      font-size:15px;
                                                      line-height:1.7;">
                                                Hello,
                                            </p>

                                            <p style="color:#374151;
                                                      font-size:15px;
                                                      line-height:1.7;">
                                                Good news! A collector has placed
                                                a new bid on your product listed
                                                on Ecobin.
                                            </p>

                                            <h3 style="color:#15803d;
                                                       font-size:16px;
                                                       margin-top:28px;">
                                                Bid Details
                                            </h3>

                                            <table width="100%%"
                                                   cellpadding="12"
                                                   cellspacing="0"
                                                   style="background:#f0fdf4;
                                                          border-radius:8px;
                                                          font-size:14px;">

                                                <tr>
                                                    <td style="color:#166534;">
                                                        Bid Amount
                                                    </td>
                                                    <td align="right"
                                                        style="font-weight:bold;
                                                               color:#15803d;">
                                                        Rs. %s
                                                    </td>
                                                </tr>

                                                <tr>
                                                    <td style="color:#166534;">
                                                        Bid Date & Time
                                                    </td>
                                                    <td align="right"
                                                        style="color:#374151;">
                                                        %s IST
                                                    </td>
                                                </tr>

                                                <tr>
                                                    <td style="color:#166534;">
                                                        Bid Status
                                                    </td>
                                                    <td align="right">
                                                        <span style="background:#fef3c7;
                                                                     color:#92400e;
                                                                     padding:5px 12px;
                                                                     border-radius:20px;
                                                                     font-weight:bold;">
                                                            PENDING
                                                        </span>
                                                    </td>
                                                </tr>

                                            </table>

                                            <p style="color:#374151;
                                                      font-size:15px;
                                                      line-height:1.7;
                                                      margin-top:28px;">
                                                Log in to your Ecobin dashboard
                                                to view the bid and manage
                                                your listing.
                                            </p>

                                            <p style="color:#374151;
                                                      font-size:15px;
                                                      line-height:1.7;">
                                                Thank you for choosing Ecobin!
                                            </p>

                                            <p style="color:#15803d;
                                                      font-weight:bold;
                                                      margin-bottom:0;">
                                                Team Ecobin
                                            </p>

                                        </td>
                                    </tr>

                                    <!-- Footer -->
                                    <tr>
                                        <td style="background:#f0fdf4;
                                                   padding:20px;
                                                   text-align:center;">

                                            <p style="color:#166534;
                                                      font-size:13px;
                                                      margin:0;">
                                                ecobin.team@gmail.com
                                            </p>

                                            <p style="color:#6b7280;
                                                      font-size:12px;
                                                      margin:10px 0 0;">
                                                © Ecobin. All rights reserved.
                                            </p>

                                        </td>
                                    </tr>

                                </table>

                            </td>
                        </tr>
                    </table>

                </body>
                </html>
                """.formatted(bidPrice, formattedDateTime);

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom("ecobin.admin@gmail.com");
        helper.setTo(recipientEmail);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);

        mailSender.send(message);
    }
}
