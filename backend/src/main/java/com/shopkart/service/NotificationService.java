package com.shopkart.service;

import com.shopkart.entity.*;
import com.shopkart.repository.NotificationLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.stream.Collectors;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationLogRepository repo;
    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.mail.from:no-reply@shopkart.local}")
    private String mailFrom;

    @Value("${app.sms.enabled:false}")
    private boolean smsEnabled;

    @Value("${app.sms.twilio.account-sid:}")
    private String twilioSid;

    @Value("${app.sms.twilio.auth-token:}")
    private String twilioToken;

    @Value("${app.sms.twilio.from-number:}")
    private String twilioFrom;

    public NotificationService(NotificationLogRepository repo, @Autowired(required = false) JavaMailSender mailSender) {
        this.repo = repo;
        this.mailSender = mailSender;
    }

    public void notifyOrderEvent(CustomerOrder order, OrderStatus status, String customNote) {
        User user = order.getUser();
        String email = (order.getCustomerEmail() != null && !order.getCustomerEmail().isBlank())
                ? order.getCustomerEmail() : user.getEmail();
        String phone = (order.getCustomerPhone() != null && !order.getCustomerPhone().isBlank())
                ? order.getCustomerPhone() : user.getPhone();

        String eventType = "ORDER_" + status.name();
        String itemsSummary = order.getItems().stream()
                .map(i -> i.getProductName() + " x" + i.getQuantity())
                .collect(Collectors.joining(", "));
        String totalStr = "₹" + order.getTotal().stripTrailingZeros().toPlainString();
        String tracking = order.getTrackingNumber() != null ? order.getTrackingNumber() : ("#" + order.getId());

        String subject = "ShopKart Order #" + order.getId() + " — " + status.getTitle() + " (" + tracking + ")";
        String smsBody = buildSmsBody(user.getName(), order, status, totalStr, tracking);
        String emailBody = buildEmailBody(user.getName(), order, status, totalStr, tracking, itemsSummary, customNote);

        sendAndLogEmail(user, order, eventType, email, subject, emailBody);
        if (phone != null && !phone.isBlank()) {
            sendAndLogSms(user, order, eventType, phone, subject, smsBody);
        }
    }

    private String buildSmsBody(String name, CustomerOrder order, OrderStatus status, String total, String tracking) {
        String firstName = name != null && !name.isBlank() ? name.split(" ")[0] : "Customer";
        String method = order.getPaymentMethod() != null ? order.getPaymentMethod() : "CARD";
        return switch (status) {
            case CONFIRMED -> String.format(
                    "ShopKart: Hi %s, your order #%d (%s) of %s via %s is CONFIRMED! Est. delivery: %s.",
                    firstName, order.getId(), tracking, total, method,
                    order.getEstimatedDelivery() != null ? order.getEstimatedDelivery() : "4 days"
            );
            case PLACED -> String.format(
                    "ShopKart: Hi %s, order #%d (%s) for %s has been placed (%s). Track anytime on ShopKart.",
                    firstName, order.getId(), tracking, total, method
            );
            case SHIPPED -> String.format(
                    "ShopKart: Hi %s, your order #%d (%s) has SHIPPED! Track live with ID %s.",
                    firstName, order.getId(), tracking, tracking
            );
            case OUT_FOR_DELIVERY -> String.format(
                    "ShopKart: Hi %s, order #%d (%s) is OUT FOR DELIVERY today!",
                    firstName, order.getId(), tracking
            );
            case DELIVERED -> String.format(
                    "ShopKart: Hi %s, order #%d (%s) has been DELIVERED. Thank you for shopping with ShopKart!",
                    firstName, order.getId(), tracking
            );
            case CANCELLED -> String.format(
                    "ShopKart: Hi %s, order #%d (%s) has been CANCELLED. Any prepaid amount will be refunded.",
                    firstName, order.getId(), tracking
            );
            default -> String.format(
                    "ShopKart: Hi %s, order #%d (%s) update: %s.",
                    firstName, order.getId(), tracking, status.getTitle()
            );
        };
    }

    private String buildEmailBody(String name, CustomerOrder order, OrderStatus status, String total,
                                  String tracking, String itemsSummary, String customNote) {
        StringBuilder sb = new StringBuilder();
        sb.append("Hi ").append(name != null ? name : "Customer").append(",\n\n");
        sb.append("Your ShopKart order #").append(order.getId()).append(" status is now: ")
          .append(status.getTitle()).append(".\n");
        if (customNote != null && !customNote.isBlank()) {
            sb.append("Note: ").append(customNote).append("\n");
        }
        sb.append("\nOrder Details:\n");
        sb.append("- Tracking ID: ").append(tracking).append("\n");
        sb.append("- Items: ").append(itemsSummary).append("\n");
        sb.append("- Payment Method: ").append(order.getPaymentMethod());
        if (order.getUpiId() != null && !order.getUpiId().isBlank()) {
            sb.append(" (UPI: ").append(order.getUpiId()).append(")");
        }
        sb.append("\n");
        if (order.getTransactionId() != null) {
            sb.append("- Transaction ID: ").append(order.getTransactionId()).append("\n");
        }
        sb.append("- Payment Status: ").append(order.getPaymentStatus()).append("\n");
        sb.append("- Total Amount: ").append(total).append("\n");
        sb.append("- Delivery Address: ").append(order.getShippingAddress()).append("\n");
        if (order.getEstimatedDelivery() != null && status != OrderStatus.CANCELLED) {
            sb.append("- Estimated Delivery: ").append(order.getEstimatedDelivery()).append("\n");
        }
        sb.append("\nThank you for shopping with ShopKart!");
        return sb.toString();
    }

    private void sendAndLogEmail(User user, CustomerOrder order, String eventType, String to, String subject, String body) {
        NotificationLog entry = new NotificationLog();
        entry.setUser(user);
        entry.setOrderId(order.getId());
        entry.setTrackingNumber(order.getTrackingNumber());
        entry.setChannel("EMAIL");
        entry.setRecipient(to);
        entry.setSubject(subject);
        entry.setMessage(body);
        entry.setEventType(eventType);

        if (mailEnabled && mailSender != null) {
            try {
                SimpleMailMessage msg = new SimpleMailMessage();
                msg.setFrom(mailFrom);
                msg.setTo(to);
                msg.setSubject(subject);
                msg.setText(body);
                mailSender.send(msg);
                entry.setStatus("SENT");
                entry.setProvider("SMTP");
                log.info("[EMAIL SENT -> {}] {}", to, subject);
            } catch (Exception ex) {
                entry.setStatus("FAILED");
                entry.setProvider("SMTP (" + ex.getMessage() + ")");
                log.warn("[EMAIL FAILED -> {}] {}", to, ex.getMessage());
            }
        } else {
            entry.setStatus("SIMULATED");
            entry.setProvider("ShopKart Demo Mailer");
            log.info("[EMAIL SIMULATED -> {}] {}", to, subject);
        }
        repo.save(entry);
    }

    private void sendAndLogSms(User user, CustomerOrder order, String eventType, String phone, String subject, String body) {
        NotificationLog entry = new NotificationLog();
        entry.setUser(user);
        entry.setOrderId(order.getId());
        entry.setTrackingNumber(order.getTrackingNumber());
        entry.setChannel("SMS");
        entry.setRecipient(phone);
        entry.setSubject(subject);
        entry.setMessage(body);
        entry.setEventType(eventType);

        if (smsEnabled && !twilioSid.isBlank() && !twilioToken.isBlank() && !twilioFrom.isBlank()) {
            try {
                String form = "To=" + URLEncoder.encode(phone, StandardCharsets.UTF_8)
                        + "&From=" + URLEncoder.encode(twilioFrom, StandardCharsets.UTF_8)
                        + "&Body=" + URLEncoder.encode(body, StandardCharsets.UTF_8);
                String auth = Base64.getEncoder().encodeToString((twilioSid + ":" + twilioToken).getBytes(StandardCharsets.UTF_8));
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create("https://api.twilio.com/2010-04-01/Accounts/" + twilioSid + "/Messages.json"))
                        .header("Authorization", "Basic " + auth)
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(form))
                        .build();
                HttpResponse<String> resp = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                    entry.setStatus("SENT");
                    entry.setProvider("Twilio");
                    log.info("[SMS SENT -> {}] {}", phone, body);
                } else {
                    entry.setStatus("FAILED");
                    entry.setProvider("Twilio HTTP " + resp.statusCode());
                    log.warn("[SMS FAILED -> {}] HTTP {}", phone, resp.statusCode());
                }
            } catch (Exception ex) {
                entry.setStatus("FAILED");
                entry.setProvider("Twilio (" + ex.getMessage() + ")");
                log.warn("[SMS FAILED -> {}] {}", phone, ex.getMessage());
            }
        } else {
            entry.setStatus("SIMULATED");
            entry.setProvider("ShopKart Demo SMS Gateway");
            log.info("[SMS SIMULATED -> {}] {}", phone, body);
        }
        repo.save(entry);
    }
}
