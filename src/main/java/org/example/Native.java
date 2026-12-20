package org.example;

import java.lang.foreign.Arena;
import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.reflect.Proxy;
import java.nio.file.Path;

public class Native {
    private Native() {
    }

    public static <T> T load(Path libPath, Class<T> libInterface) {
        var linker = Linker.nativeLinker();
        var lookup = SymbolLookup.libraryLookup(libPath, Arena.global());
        var handler = new NativeLibInvocationHandler(linker, lookup);
        var libProxy = Proxy.newProxyInstance(
                libInterface.getClassLoader(),
                new Class<?>[]{libInterface},
                handler
        );
        return libInterface.cast(libProxy);
    }
}
