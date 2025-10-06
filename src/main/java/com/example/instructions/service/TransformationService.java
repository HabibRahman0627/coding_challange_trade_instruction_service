package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import com.example.instructions.model.TradeInput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransformationService {

    private final MaskingService maskingService;

    private static final Map<String, String> TRADE_TYPE_MAPPING = new HashMap<>();
    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");

    static {
        TRADE_TYPE_MAPPING.put("BUY", "B");
        TRADE_TYPE_MAPPING.put("SELL", "S");
        TRADE_TYPE_MAPPING.put("B", "B");
        TRADE_TYPE_MAPPING.put("S", "S");
        TRADE_TYPE_MAPPING.put("PURCHASE", "B");
        TRADE_TYPE_MAPPING.put("SALE", "S");
    }

    //Transform input to canonical format
    public CanonicalTrade toCanonical(TradeInput input, String source) {
        log.debug("Transforming trade {} to canonical format", input.getTradeId());

        BigDecimal totalValue = input.getPrice()
                .multiply(new BigDecimal(input.getQuantity()));

        return CanonicalTrade.builder()
                .tradeId(input.getTradeId())
                .maskedAccountNumber(maskingService.maskAccountNumber(input.getAccountNumber()))
                .normalizedSecurityId(normalizeSecurityId(input.getSecurityId()))
                .normalizedTradeType(normalizeTradeType(input.getTradeType()))
                .quantity(input.getQuantity())
                .price(input.getPrice())
                .totalValue(totalValue)
                .tradeDate(input.getTradeDate())
                .settlementDate(input.getSettlementDate())
                .broker(input.getBroker())
                .counterparty(input.getCounterparty())
                .processedAt(LocalDateTime.now())
                .source(source)
                .build();
    }

    //Transform canonical to platform-specific format
    public PlatformTrade toPlatformFormat(CanonicalTrade canonical) {
        log.debug("Transforming canonical trade {} to platform format", canonical.getTradeId());

        return PlatformTrade.builder()
                .transactionId(canonical.getTradeId())
                .account(PlatformTrade.Account.builder()
                        .accountId(canonical.getMaskedAccountNumber())
                        .accountType("TRADING")
                        .build())
                .instrument(PlatformTrade.Instrument.builder()
                        .securityIdentifier(canonical.getNormalizedSecurityId())
                        .instrumentType("EQUITY")
                        .build())
                .transactionDetails(PlatformTrade.TransactionDetails.builder()
                        .action(mapTradeTypeToAction(canonical.getNormalizedTradeType()))
                        .quantity(canonical.getQuantity())
                        .unitPrice(canonical.getPrice())
                        .totalAmount(canonical.getTotalValue())
                        .transactionDate(canonical.getTradeDate())
                        .settlementDate(canonical.getSettlementDate())
                        .brokerName(canonical.getBroker())
                        .counterpartyName(canonical.getCounterparty())
                        .build())
                .metadata(PlatformTrade.Metadata.builder()
                        .processedTimestamp(canonical.getProcessedAt().format(TIMESTAMP_FORMATTER))
                        .sourceSystem(canonical.getSource())
                        .version("1.0")
                        .build())
                .build();
    }

    //Normalize security ID to uppercase and validate format
    private String normalizeSecurityId(String securityId) {
        if (securityId == null) {
            throw new IllegalArgumentException("Security ID cannot be null");
        }

        String normalized = securityId.trim().toUpperCase();

        // Basic validation - adjust regex based on your security ID format
        if (!normalized.matches("^[A-Z0-9]{6,12}$")) {
            log.warn("Security ID {} may not match expected format", normalized);
        }

        return normalized;
    }

    //Normalize trade type to standard codes
    private String normalizeTradeType(String tradeType) {
        if (tradeType == null) {
            throw new IllegalArgumentException("Trade type cannot be null");
        }

        String normalized = TRADE_TYPE_MAPPING.get(tradeType.trim().toUpperCase());

        if (normalized == null) {
            log.warn("Unknown trade type: {}, defaulting to original", tradeType);
            return tradeType.trim().toUpperCase();
        }

        return normalized;
    }

    // Map normalized trade type to platform action
    private String mapTradeTypeToAction(String normalizedType) {
        return switch (normalizedType) {
            case "B" -> "BUY";
            case "S" -> "SELL";
            default -> normalizedType;
        };
    }
}