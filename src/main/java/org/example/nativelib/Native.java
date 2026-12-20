package org.example.nativelib;

import org.example.nativelib.exception.NativeLibraryLoadException;

import java.lang.foreign.Arena;
import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.reflect.Proxy;

public class Native {
    private Native() {
    }

    public static <T> T load(String lib, Class<T> libInterface) {
        var linker = Linker.nativeLinker();
        SymbolLookup lookup;
        try {
            lookup = SymbolLookup.libraryLookup(lib, Arena.global());
        } catch (IllegalArgumentException e) {
            throw new NativeLibraryLoadException(lib, e);
        }
        var handler = new NativeLibInvocationHandler(linker, lookup);
        var libProxy = Proxy.newProxyInstance(
                libInterface.getClassLoader(),
                new Class<?>[]{libInterface},
                handler
        );
        return libInterface.cast(libProxy);
    }
}
