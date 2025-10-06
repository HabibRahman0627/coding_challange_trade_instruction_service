package com.example.instructions.validator;

import com.example.instructions.exception.TradeProcessingException;
import com.example.instructions.model.TradeInput;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
@Slf4j
public class TradeValidator {

    private static final Pattern TRADE_ID_PATTERN = Pattern.compile("^[A-Z0-9-]{5,20}$");
    private static final Pattern ACCOUNT_PATTERN = Pattern.compile("^[0-9]{8,16}$");
    private static final Pattern SECURITY_ID_PATTERN = Pattern.compile("^[A-Z0-9]{6,12}$");

    public void validate(TradeInput trade) throws TradeProcessingException {
        List<String> errors = new ArrayList<>();

        // Validate trade ID
        if (trade.getTradeId() == null || trade.getTradeId().isBlank()) {
            errors.add("Trade ID is required");
        } else if (!TRADE_ID_PATTERN.matcher(trade.getTradeId()).matches()) {
            errors.add("Trade ID format is invalid");
        }

        // Validate account number
        if (trade.getAccountNumber() == null || trade.getAccountNumber().isBlank()) {
            errors.add("Account number is required");
        } else if (!ACCOUNT_PATTERN.matcher(trade.getAccountNumber()).matches()) {
            errors.add("Account number must be 8-16 digits");
        }

        // Validate security ID
        if (trade.getSecurityId() == null || trade.getSecurityId().isBlank()) {
            errors.add("Security ID is required");
        } else if (!SECURITY_ID_PATTERN.matcher(trade.getSecurityId().toUpperCase()).matches()) {
            errors.add("Security ID format is invalid");
        }

        // Validate trade type
        if (trade.getTradeType() == null || trade.getTradeType().isBlank()) {
            errors.add("Trade type is required");
        }

        // Validate quantity
        if (trade.getQuantity() == null || trade.getQuantity() <= 0) {
            errors.add("Quantity must be positive");
        }

        // Validate price
        if (trade.getPrice() == null || trade.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            errors.add("Price must be positive");
        }

        if (!errors.isEmpty()) {
            String errorMessage = String.join("; ", errors);
            log.error("Validation failed for trade {}: {}", trade.getTradeId(), errorMessage);
            throw new TradeProcessingException("Validation failed: " + errorMessage);
        }
    }
}