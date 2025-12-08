package com.agriconnect.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sms_logs")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SMSLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String recipientNumber;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String messageBody;
    
    @Column(nullable = false)
    private String messageType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SMSStatus status;
    
    @Column(length = 500)
    private String errorMessage;
    
    @Column
    private String twilioMessageSid;
    
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    public enum SMSStatus {
        SENT, FAILED, PENDING, DELIVERED
    }
}
