package org.example.nativelib;

import org.example.nativelib.annotation.NativeName;
import org.example.nativelib.exception.NativeFunctionNotFoundException;
import org.example.nativelib.exception.UnsupportedNativeTypeException;
import org.junit.jupiter.api.Test;

import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class NativeLibInvocationHandlerTest {
    interface TestLib {
        @NativeName("abs")
        int absolute(int value);

        int missing();

        int badArgument(boolean value);

        boolean badResult();
    }

    private final List<String> lookups = new ArrayList<>();
    private final Linker linker = Linker.nativeLinker();
    private final SymbolLookup lookup = name -> {
        lookups.add(name);
        return name.equals("abs") ? linker.defaultLookup().find(name) : Optional.empty();
    };

    private TestLib testProxy() {
        return (TestLib) Proxy.newProxyInstance(
                TestLib.class.getClassLoader(),
                new Class<?>[]{TestLib.class},
                new NativeLibInvocationHandler(linker, lookup)
        );
    }

    @Test
    void resolvesAnnotatedNameOnceAndUsesFreshArguments() {
        var lib = testProxy();
        assertEquals(42, lib.absolute(-42));
        assertEquals(7, lib.absolute(7));
        assertEquals(List.of("abs"), lookups);
    }

    @Test
    void reportsMissingFunctionByMethodName() {
        var error = assertThrows(NativeFunctionNotFoundException.class, testProxy()::missing);
        assertEquals(List.of("missing"), lookups);
        assertTrue(error.getMessage().contains("missing"));
    }

    @Test
    void rejectsUnsupportedArgumentBeforeLookup() {
        var lib = testProxy();
        var error = assertThrows(UnsupportedNativeTypeException.class, () -> lib.badArgument(true));
        assertTrue(error.getMessage().contains("boolean"));
        assertTrue(lookups.isEmpty());
    }

    @Test
    void rejectsUnsupportedResultBeforeLookup() {
        var error = assertThrowsExactly(UnsupportedNativeTypeException.class, testProxy()::badResult);
        assertTrue(error.getMessage().contains("boolean"));
        assertTrue(lookups.isEmpty());
    }

    @Test
    void equalsUsesProxyIdentity() {
        var lib = testProxy();
        assertEquals(lib, lib);
        assertNotEquals(lib, testProxy());
        assertFalse(lib.equals(null));
        assertTrue(lookups.isEmpty());
    }

    @Test
    void hashCodeUsesProxyIdentity() {
        var lib = testProxy();
        assertEquals(System.identityHashCode(lib), lib.hashCode());
        assertTrue(lookups.isEmpty());
    }

    @Test
    void toStringReturnsInterfaceName() {
        assertEquals(TestLib.class.getName(), testProxy().toString());
        assertTrue(lookups.isEmpty());
    }
}
