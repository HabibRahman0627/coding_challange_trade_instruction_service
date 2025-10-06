package com.example.instructions.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlatformTrade {

    @JsonProperty("transaction_id")
    private String transactionId;

    @JsonProperty("account")
    private Account account;

    @JsonProperty("instrument")
    private Instrument instrument;

    @JsonProperty("transaction_details")
    private TransactionDetails transactionDetails;

    @JsonProperty("metadata")
    private Metadata metadata;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Account {
        @JsonProperty("account_id")
        private String accountId;

        @JsonProperty("account_type")
        private String accountType;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Instrument {
        @JsonProperty("security_identifier")
        private String securityIdentifier;

        @JsonProperty("instrument_type")
        private String instrumentType;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransactionDetails {
        @JsonProperty("action")
        private String action;

        @JsonProperty("quantity")
        private Integer quantity;

        @JsonProperty("unit_price")
        private BigDecimal unitPrice;

        @JsonProperty("total_amount")
        private BigDecimal totalAmount;

        @JsonProperty("transaction_date")
        private String transactionDate;

        @JsonProperty("settlement_date")
        private String settlementDate;

        @JsonProperty("broker_name")
        private String brokerName;

        @JsonProperty("counterparty_name")
        private String counterpartyName;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Metadata {
        @JsonProperty("processed_timestamp")
        private String processedTimestamp;

        @JsonProperty("source_system")
        private String sourceSystem;

        @JsonProperty("version")
        private String version;
    }
}