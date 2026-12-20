package com.javaplayground.cli;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class HelloRunner implements CommandLineRunner {
    @Override
    public void run(String... args) {
        String name = args.length > 0 ? args[0] : "Java developer";
        System.out.println("Hello, " + name + "!");
    }
}
