package org.example.nativelib.exception;

public class NativeFunctionNotFoundException extends RuntimeException {
    public NativeFunctionNotFoundException(String funcName) {
        super("Cannot find native function: " + funcName);
    }
}
