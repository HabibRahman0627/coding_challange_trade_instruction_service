package com.example.instructions.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.instructions.model.PlatformTrade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
@RequiredArgsConstructor
public class TradeKafkaPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${trade.kafka.topics.outbound}")
    private String outboundTopic;

    @Async
    public void publishTrade(PlatformTrade trade) {
        try {
            String message = objectMapper.writeValueAsString(trade);

            CompletableFuture<SendResult<String, String>> future =
                    kafkaTemplate.send(outboundTopic, trade.getTransactionId(), message);

            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Failed to publish trade {} to Kafka", trade.getTransactionId(), ex);
                } else {
                    log.info("Successfully published trade {} to topic {} at offset {}",
                            trade.getTransactionId(),
                            outboundTopic,
                            result.getRecordMetadata().offset());
                }
            });

        } catch (Exception e) {
            log.error("Error serializing trade for Kafka: {}", trade.getTransactionId(), e);
        }
    }
}