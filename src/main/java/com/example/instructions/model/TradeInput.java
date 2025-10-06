package com.example.instructions.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeInput {

    @NotBlank(message = "Trade ID is required")
    @JsonProperty("trade_id")
    private String tradeId;

    @NotBlank(message = "Account number is required")
    @JsonProperty("account_number")
    private String accountNumber;

    @NotBlank(message = "Security ID is required")
    @JsonProperty("security_id")
    private String securityId;

    @NotBlank(message = "Trade type is required")
    @JsonProperty("trade_type")
    private String tradeType;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    @JsonProperty("quantity")
    private Integer quantity;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    @JsonProperty("price")
    private BigDecimal price;

    @JsonProperty("trade_date")
    private String tradeDate;

    @JsonProperty("settlement_date")
    private String settlementDate;

    @JsonProperty("broker")
    private String broker;

    @JsonProperty("counterparty")
    private String counterparty;
}