package com.example.instructions.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.instructions.model.TradeInput;
import com.example.instructions.service.TradeProcessingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class TradeKafkaListener {

    private final TradeProcessingService tradeProcessingService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${trade.kafka.topics.inbound}", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(String message) {
        log.info("Received message from Kafka: {}", message);

        try {
            TradeInput tradeInput = objectMapper.readValue(message, TradeInput.class);
            tradeProcessingService.processTrade(tradeInput, "KAFKA_INBOUND");
            log.info("Successfully processed Kafka message for trade: {}", tradeInput.getTradeId());

        } catch (Exception e) {
            log.error("Error processing Kafka message: {}", message, e);
            // In production, consider sending to DLQ (Dead Letter Queue)
        }
    }
}