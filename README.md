# Нативные библиотеки

Сигнатуры функций динамической библиотеки описываются в Java-интерфейсе. `Native.load` загружает библиотеку по имени или пути и возвращает реализацию интерфейса.

```java
public interface StandardLibrary {
    int abs(int value);

    @NativeName("getpid")
    int getProcessId();
}
```

```java
StandardLibrary libc = Native.load("libc.so.6", StandardLibrary.class);

libc.abs(-42); // 42
libc.getProcessId();
```

Аннотация `@NativeName` позволяет явно указать имя нативной функции. При отсутствии аннотации используется имя Java-метода.

| Java-тип | Нативное представление |
|---|---|
| `int` | `int32_t` |
| `long` | `int64_t` |
| `float` | `float` |
| `double` | `double` |
| `void` | `void` (только для результата) |

За соответствие Java-сигнатуры фактической сигнатуре нативной функции отвечает пользователь. Ошибка в описании может привести к аварийному завершению JVM.
