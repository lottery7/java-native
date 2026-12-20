package org.example.nativelib.exception;

public class NativeLibraryLoadException extends RuntimeException {
    public NativeLibraryLoadException(String lib, Throwable cause) {
        super("Cannot load native library: " + lib, cause);
    }
}
