package com.medcart.order.exception;

public class InventoryServiceException extends RuntimeException {
    public InventoryServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    public InventoryServiceException(String message) {
        super(message);
    }
}
