package org.example.nativelib;

import org.example.nativelib.annotation.NativeName;
import org.example.nativelib.exception.NativeFunctionNotFoundException;
import org.example.nativelib.exception.UnsupportedNativeTypeException;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

class NativeLibInvocationHandler implements InvocationHandler {
    private static final Map<Class<?>, ValueLayout> LAYOUT_MAP = Map.of(
            int.class, ValueLayout.JAVA_INT,
            long.class, ValueLayout.JAVA_LONG,
            float.class, ValueLayout.JAVA_FLOAT,
            double.class, ValueLayout.JAVA_DOUBLE
    );

    private static ValueLayout toLayout(Class<?> type) {
        var layout = LAYOUT_MAP.get(type);
        if (layout == null) {
            throw new UnsupportedNativeTypeException(type);
        }
        return layout;
    }

    private final Linker linker;
    private final SymbolLookup lookup;
    private final ConcurrentMap<Method, MethodHandle> methodHandleCache = new ConcurrentHashMap<>();

    public NativeLibInvocationHandler(Linker linker, SymbolLookup lookup) {
        this.linker = linker;
        this.lookup = lookup;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            return handleObjectMethod(proxy, method, args);
        }
        return handleLibraryMethod(method, args);
    }

    private MethodHandle computeMethodHandle(Method method) {
        var parameterLayouts = Arrays.stream(method.getParameterTypes())
                .map(NativeLibInvocationHandler::toLayout)
                .toArray(ValueLayout[]::new);
        var descriptor = method.getReturnType() == void.class
                ? FunctionDescriptor.ofVoid(parameterLayouts)
                : FunctionDescriptor.of(toLayout(method.getReturnType()), parameterLayouts);
        var nativeNameAnnotation = method.getAnnotation(NativeName.class);
        var funcName = nativeNameAnnotation == null ? method.getName() : nativeNameAnnotation.value();
        var funcAddress = lookup.find(funcName).orElseThrow(() -> new NativeFunctionNotFoundException(funcName));
        return linker.downcallHandle(funcAddress, descriptor);
    }

    private Object handleLibraryMethod(Method method, Object[] args) throws Throwable {
        var handle = methodHandleCache.computeIfAbsent(method, this::computeMethodHandle);
        return handle.invokeWithArguments(args);
    }

    private static Object handleObjectMethod(Object proxy, Method method, Object[] args) {
        return switch (method.getName()) {
            case "equals" -> proxy == args[0];
            case "hashCode" -> System.identityHashCode(proxy);
            case "toString" -> proxy.getClass().getInterfaces()[0].getName();
            default -> throw new AssertionError(method);
        };
    }
}
