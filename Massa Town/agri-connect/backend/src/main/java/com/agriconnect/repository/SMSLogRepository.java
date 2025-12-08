package com.agriconnect.repository;

import com.agriconnect.entity.SMSLog;
import com.agriconnect.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SMSLogRepository extends JpaRepository<SMSLog, Long> {
    List<SMSLog> findByOrder(Order order);
    List<SMSLog> findByRecipientNumber(String recipientNumber);
}
