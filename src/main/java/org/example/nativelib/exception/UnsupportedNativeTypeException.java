package org.example.nativelib.exception;

public class UnsupportedNativeTypeException extends RuntimeException {
    public UnsupportedNativeTypeException(Class<?> type) {
        super("Unsupported native type: " + type.getTypeName());
    }
}
