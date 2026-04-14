package com.example.expense_service.service;

import com.example.expense_service.event.ExpenseEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaProducerService.class);
    private static final String TOPIC = "expense-topic";

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void publishExpenseEvent(ExpenseEvent event) {
        try {
            kafkaTemplate.send(TOPIC, event);
            logger.info("✅ Event published successfully: {}", event.getEventType());
        } catch (Exception e) {
            logger.error("❌ Failed to publish event: {}", e.getMessage());
        }
    }

    public void publishExpenseCreated(Long userId, java.math.BigDecimal amount, 
                                String category, String description, 
                                java.time.LocalDateTime expenseDate) {
        ExpenseEvent event = ExpenseEvent.expenseCreated(userId, amount, category, description, expenseDate);
        publishExpenseEvent(event);
    }

    public void publishExpenseDeleted(Long userId, Long expenseId) {
        ExpenseEvent event = ExpenseEvent.expenseDeleted(userId, expenseId);
        publishExpenseEvent(event);
    }
}
