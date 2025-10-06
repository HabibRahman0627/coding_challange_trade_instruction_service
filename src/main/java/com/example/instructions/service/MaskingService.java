package com.example.instructions.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MaskingService {

    private static final int VISIBLE_DIGITS = 4;
    private static final char MASK_CHAR = '*';

    public String maskAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.length() <= VISIBLE_DIGITS) {
            return accountNumber;
        }

        int maskLength = accountNumber.length() - VISIBLE_DIGITS;
        String masked = MASK_CHAR + "".repeat(Math.max(0, maskLength - 1));
        String visible = accountNumber.substring(accountNumber.length() - VISIBLE_DIGITS);

        String result = masked + visible;
        log.debug("Masked account number: {} chars -> {}", accountNumber.length(), result);
        return result;
    }

    public boolean isMasked(String value) {
        return value != null && value.contains(String.valueOf(MASK_CHAR));
    }
}