package com.example.instructions.exception;

public class TradeProcessingException extends Exception {

    public TradeProcessingException(String message) {
        super(message);
    }

    public TradeProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}