package com.varsha.kaiburr.taskservice.service;

import org.springframework.stereotype.Component;
import java.util.Set;

@Component
public class CommandValidator {
    private static final Set<String> ALLOWED = Set.of("echo", "dir", "cd", "date", "time");

    public void validate(String command) {
        if (command == null || command.isBlank()) {
            throw new IllegalArgumentException("Command cannot be blank");
        }
        String first = command.trim().split("\\s+")[0].toLowerCase();
        if (!ALLOWED.contains(first)) {
            throw new IllegalArgumentException("Command not allowed: " + first);
        }
        if (command.matches(".*[|;&><`$()].*")) {
            throw new IllegalArgumentException("Unsafe operators not allowed");
        }
    }
}
