package org.example;

public interface ExampleLib {
    @NativeName("calculate")
    double makeCalculation(int a, double b, float c);
}
