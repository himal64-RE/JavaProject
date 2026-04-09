package com.example.pms.main;

/**
 * Launcher class — this is the class you set as the Run target in IntelliJ.
 *
 * WHY this exists:
 * In Java 11+, if you run a class that directly extends javafx.application.Application
 * without JavaFX on the module path, the JVM throws:
 *   "Error: JavaFX runtime components are missing"
 *
 * The fix is to run a plain class (no JavaFX parent) that simply calls MainApp.main().
 * The JVM then loads JavaFX through the classpath correctly.
 */
public class Launcher {
    public static void main(String[] args) {
        MainApp.main(args);
    }
}
