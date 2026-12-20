package org.example;

import org.example.nativelib.Native;
import org.example.nativelib.annotation.NativeName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NativeIntegrationTest {
    private static final boolean MAC = System.getProperty("os.name").startsWith("Mac");
    private static final String LIB_C = MAC ? "libSystem.B.dylib" : "libc.so.6";
    private static final String EXAMPLE = System.getProperty("example.library");

    interface LibC {
        int abs(int value);

        @NativeName("getpid")
        int processId();
    }

    @Test
    void alternatesCallsBetweenSystemAndExampleLibraries() {
        var libc = Native.load(LIB_C, LibC.class);
        var example = Native.load(EXAMPLE, ExampleLib.class);
        for (int n : new int[]{-42, 17}) {
            int value = libc.abs(n);
            assertEquals(Math.abs(n) + 1.5, example.calculate(value, 3.0, 0.5f));
            assertEquals(ProcessHandle.current().pid(), libc.processId());
        }
    }
}
