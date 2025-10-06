package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import com.example.instructions.model.TradeInput;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransformationServiceTest {

    @Mock
    private MaskingService maskingService;

    @InjectMocks
    private TransformationService transformationService;

    private TradeInput tradeInput;

    @BeforeEach
    void setUp() {
        tradeInput = TradeInput.builder()
                .tradeId("TRD001")
                .accountNumber("1234567890")
                .securityId("aapl123")
                .tradeType("BUY")
                .quantity(100)
                .price(new BigDecimal("150.50"))
                .tradeDate("2024-01-15")
                .settlementDate("2024-01-17")
                .broker("Goldman Sachs")
                .counterparty("Morgan Stanley")
                .build();
    }

    @Test
    void testToCanonical_Success() {
        // Given
        when(maskingService.maskAccountNumber(anyString())).thenReturn("******7890");

        // When
        CanonicalTrade result = transformationService.toCanonical(tradeInput, "TEST");

        // Then
        assertNotNull(result);
        assertEquals("TRD001", result.getTradeId());
        assertEquals("******7890", result.getMaskedAccountNumber());
        assertEquals("AAPL123", result.getNormalizedSecurityId());
        assertEquals("B", result.getNormalizedTradeType());
        assertEquals(100, result.getQuantity());
        assertEquals(new BigDecimal("15050.00"), result.getTotalValue());
        assertEquals("TEST", result.getSource());
        assertNotNull(result.getProcessedAt());
    }

    @Test
    void testToCanonical_NormalizesSellType() {
        // Given
        tradeInput.setTradeType("SELL");
        when(maskingService.maskAccountNumber(anyString())).thenReturn("******7890");

        // When
        CanonicalTrade result = transformationService.toCanonical(tradeInput, "TEST");

        // Then
        assertEquals("S", result.getNormalizedTradeType());
    }

    @Test
    void testToPlatformFormat_Success() {
        // Given
        CanonicalTrade canonical = CanonicalTrade.builder()
                .tradeId("TRD001")
                .maskedAccountNumber("******7890")
                .normalizedSecurityId("AAPL123")
                .normalizedTradeType("B")
                .quantity(100)
                .price(new BigDecimal("150.50"))
                .totalValue(new BigDecimal("15050.00"))
                .tradeDate("2024-01-15")
                .settlementDate("2024-01-17")
                .broker("Goldman Sachs")
                .counterparty("Morgan Stanley")
                .source("TEST")
                .processedAt(java.time.LocalDateTime.now())
                .build();

        // When
        PlatformTrade result = transformationService.toPlatformFormat(canonical);

        // Then
        assertNotNull(result);
        assertEquals("TRD001", result.getTransactionId());
        assertEquals("******7890", result.getAccount().getAccountId());
        assertEquals("AAPL123", result.getInstrument().getSecurityIdentifier());
        assertEquals("BUY", result.getTransactionDetails().getAction());
        assertEquals(100, result.getTransactionDetails().getQuantity());
        assertEquals(new BigDecimal("150.50"), result.getTransactionDetails().getUnitPrice());
        assertEquals("TEST", result.getMetadata().getSourceSystem());
    }

    @Test
    void testToCanonical_ThrowsExceptionForNullSecurityId() {
        // Given
        tradeInput.setSecurityId(null);
        when(maskingService.maskAccountNumber(anyString())).thenReturn("******7890");

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> transformationService.toCanonical(tradeInput, "TEST"));
    }
}