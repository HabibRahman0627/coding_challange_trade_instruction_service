package com.example.instructions.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CanonicalTrade {

    private String tradeId;
    private String maskedAccountNumber;
    private String normalizedSecurityId;
    private String normalizedTradeType;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal totalValue;
    private String tradeDate;
    private String settlementDate;
    private String broker;
    private String counterparty;
    private LocalDateTime processedAt;
    private String source;
}