package com.ngtest;

import org.testng.annotations.Test;

public class SmokeTest {

    @Test(groups = "smoke")
    public void verificarAmbiente() {
        System.out.println("=== SMOKE TEST ===");
        System.out.println("Java: " + System.getProperty("java.version"));
        System.out.println("OS: " + System.getProperty("os.name"));
        System.out.println("User: " + System.getProperty("user.name"));
        System.out.println("Build tool: Gradle OK");
        System.out.println("TestNG OK");
        System.out.println("==================");
    }
}
