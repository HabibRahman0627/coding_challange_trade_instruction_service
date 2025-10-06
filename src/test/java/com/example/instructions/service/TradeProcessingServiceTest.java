package com.example.instructions.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.instructions.exception.TradeProcessingException;
import com.example.instructions.kafka.TradeKafkaPublisher;
import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import com.example.instructions.model.TradeInput;
import com.example.instructions.storage.InMemoryTradeStorage;
import com.example.instructions.validator.TradeValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TradeProcessingServiceTest {

    @Mock
    private com.example.instructions.service.TransformationService transformationService;

    @Mock
    private TradeValidator tradeValidator;

    @Mock
    private TradeKafkaPublisher kafkaPublisher;

    @Mock
    private InMemoryTradeStorage tradeStorage;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private TradeProcessingService tradeProcessingService;

    private TradeInput tradeInput;
    private CanonicalTrade canonicalTrade;
    private PlatformTrade platformTrade;

    @BeforeEach
    void setUp() {
        tradeInput = TradeInput.builder()
                .tradeId("TRD001")
                .accountNumber("1234567890")
                .securityId("AAPL123")
                .tradeType("BUY")
                .quantity(100)
                .price(new BigDecimal("150.50"))
                .tradeDate("2024-01-15")
                .build();

        canonicalTrade = CanonicalTrade.builder()
                .tradeId("TRD001")
                .maskedAccountNumber("******7890")
                .normalizedSecurityId("AAPL123")
                .normalizedTradeType("B")
                .quantity(100)
                .price(new BigDecimal("150.50"))
                .totalValue(new BigDecimal("15050.00"))
                .source("TEST")
                .build();

        platformTrade = PlatformTrade.builder()
                .transactionId("TRD001")
                .build();
    }

    @Test
    void testProcessTrade_Success() throws TradeProcessingException {
        // Given
        doNothing().when(tradeValidator).validate(any());
        when(transformationService.toCanonical(any(), anyString())).thenReturn(canonicalTrade);
        when(transformationService.toPlatformFormat(any())).thenReturn(platformTrade);
        doNothing().when(tradeStorage).store(any());
        doNothing().when(kafkaPublisher).publishTrade(any());

        // When
        String result = tradeProcessingService.processTrade(tradeInput, "TEST");

        // Then
        assertEquals("TRD001", result);
        verify(tradeValidator).validate(tradeInput);
        verify(transformationService).toCanonical(tradeInput, "TEST");
        verify(tradeStorage).store(canonicalTrade);
        verify(transformationService).toPlatformFormat(canonicalTrade);
        verify(kafkaPublisher).publishTrade(platformTrade);
    }

    @Test
    void testProcessTrade_ValidationFails() throws TradeProcessingException {
        // Given
        doThrow(new TradeProcessingException("Invalid trade"))
                .when(tradeValidator).validate(any());

        // When & Then
        assertThrows(TradeProcessingException.class,
                () -> tradeProcessingService.processTrade(tradeInput, "TEST"));

        verify(tradeValidator).validate(tradeInput);
        verify(transformationService, never()).toCanonical(any(), anyString());
    }
}