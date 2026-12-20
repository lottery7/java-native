package org.example.nativelib;

import org.example.ExampleLib;
import org.example.nativelib.exception.NativeLibraryLoadException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class NativeTest {
    private static final String EXAMPLE = System.getProperty("example.library");

    @Test
    void loadRejectsMissingLibrary(@TempDir Path dir) {
        var path = dir.resolve(System.mapLibraryName("missing"));
        var error = assertThrows(NativeLibraryLoadException.class, () -> Native.load(path.toString(), ExampleLib.class));
        assertTrue(error.getMessage().contains(path.getFileName().toString()));
        assertInstanceOf(IllegalArgumentException.class, error.getCause());
    }

    @Test
    void loadRejectsInvalidLibrary(@TempDir Path dir) throws IOException {
        var path = Files.writeString(dir.resolve(System.mapLibraryName("invalid")), "invalid");
        assertThrowsExactly(NativeLibraryLoadException.class, () -> Native.load(path.toString(), ExampleLib.class));
    }

    @Test
    void calculateAcceptsMixedArguments() {
        var lib = Native.load(EXAMPLE, ExampleLib.class);
        assertEquals(16.0, lib.calculate(2, 3.5, 4.0f));
    }

    @Test
    void identity64PreservesAllBits() {
        var lib = Native.load(EXAMPLE, ExampleLib.class);
        for (long value : new long[]{5_000_000_000L, Long.MIN_VALUE, Long.MAX_VALUE}) {
            assertEquals(value, lib.identity64(value));
        }
    }

    @Test
    void halfAcceptsAndReturnsFloat() {
        var lib = Native.load(EXAMPLE, ExampleLib.class);
        assertEquals(-1.25f, lib.half(-2.5f));
    }

    @Test
    void readValueReturnsLastValueStoredByVoidCall() {
        var lib = Native.load(EXAMPLE, ExampleLib.class);
        for (int value : new int[]{Integer.MIN_VALUE, 0, Integer.MAX_VALUE}) {
            lib.storeValue(value);
            assertEquals(value, lib.readValue());
        }
    }
}
