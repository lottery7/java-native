package org.example;

public class NativeFunctionNotFoundException extends RuntimeException {
    public NativeFunctionNotFoundException(String funcName) {
        super("Can't find native function: " + funcName);
    }
}
