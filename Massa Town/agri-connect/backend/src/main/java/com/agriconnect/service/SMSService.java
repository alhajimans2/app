package com.agriconnect.service;

import com.agriconnect.entity.SMSLog;
import com.agriconnect.entity.Order;
import com.agriconnect.repository.SMSLogRepository;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SMSService {
    
    private final SMSLogRepository smsLogRepository;
    
    @Value("${twilio.account-sid}")
    private String accountSid;
    
    @Value("${twilio.auth-token}")
    private String authToken;
    
    @Value("${twilio.phone-number}")
    private String fromPhoneNumber;
    
    public void sendOrderConfirmationSMS(Order order, String recipientNumber) {
        try {
            String message = String.format(
                "Order Confirmed! Order #%s for %s has been placed. Amount: %s. We'll notify you with delivery updates.",
                order.getOrderNumber(),
                order.getProduct().getName(),
                order.getTotalAmount()
            );
            sendSMS(recipientNumber, message, order, "ORDER_CONFIRMATION");
        } catch (Exception e) {
            log.error("Error sending order confirmation SMS", e);
        }
    }
    
    public void sendOrderStatusSMS(Order order, String recipientNumber, String status) {
        try {
            String message = String.format(
                "Order Update: Your order #%s is now %s. Thank you for using Agri-Connect!",
                order.getOrderNumber(),
                status
            );
            sendSMS(recipientNumber, message, order, "ORDER_STATUS_UPDATE");
        } catch (Exception e) {
            log.error("Error sending order status SMS", e);
        }
    }
    
    public void sendDeliveryNotificationSMS(Order order, String recipientNumber) {
        try {
            String message = String.format(
                "Your order #%s has been delivered! Thank you for shopping with Agri-Connect.",
                order.getOrderNumber()
            );
            sendSMS(recipientNumber, message, order, "DELIVERY_NOTIFICATION");
        } catch (Exception e) {
            log.error("Error sending delivery notification SMS", e);
        }
    }
    
    private void sendSMS(String recipientNumber, String messageBody, Order order, String messageType) {
        if (accountSid == null || accountSid.isEmpty()) {
            log.warn("Twilio not configured, SMS would be sent to: {}", recipientNumber);
            logSMS(recipientNumber, messageBody, messageType, order, SMSLog.SMSStatus.PENDING, null, null);
            return;
        }
        
        try {
            Twilio.init(accountSid, authToken);
            Message message = Message.creator(
                    new PhoneNumber(fromPhoneNumber),
                    new PhoneNumber(recipientNumber),
                    messageBody
            ).create();
            
            logSMS(recipientNumber, messageBody, messageType, order, SMSLog.SMSStatus.SENT, message.getSid(), null);
            log.info("SMS sent successfully to {}", recipientNumber);
        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", recipientNumber, e.getMessage());
            logSMS(recipientNumber, messageBody, messageType, order, SMSLog.SMSStatus.FAILED, null, e.getMessage());
        }
    }
    
    private void logSMS(String recipientNumber, String messageBody, String messageType, Order order, 
                        SMSLog.SMSStatus status, String twilioSid, String errorMessage) {
        SMSLog smsLog = SMSLog.builder()
            .recipientNumber(recipientNumber)
            .messageBody(messageBody)
            .messageType(messageType)
            .status(status)
            .twilioMessageSid(twilioSid)
            .errorMessage(errorMessage)
            .order(order)
            .build();
        smsLogRepository.save(smsLog);
    }
}
