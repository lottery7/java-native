package org.example;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        var mathLib = Native.load(Path.of(System.getProperty("example.library")), ExampleLib.class);
        System.out.printf("Loaded library %s%n", mathLib);
        System.out.println(mathLib.makeCalculation(2, 3.5, 4.0f));
    }
}
