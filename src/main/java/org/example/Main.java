package org.example;

import org.example.nativelib.Native;

public class Main {
    public static void main(String[] args) {
        var mathLib = Native.load(System.getProperty("example.library"), ExampleLib.class);
        System.out.printf("Loaded library %s%n", mathLib);
        System.out.println(mathLib.calculate(2, 3.5, 4.0f));
    }
}
