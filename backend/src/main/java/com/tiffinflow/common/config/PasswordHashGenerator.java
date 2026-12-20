package com.tiffinflow.common.config;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.io.Console;

public class PasswordHashGenerator {

    public static void main(String[] args) {
        Console console = System.console();

        if (console == null) {
            throw new IllegalStateException(
                    "Run this program from a terminal."
            );
        }

        char[] password = console.readPassword("Enter customer PIN: ");

        try {
            BCryptPasswordEncoder encoder =
                    new BCryptPasswordEncoder(12);

            String hash = encoder.encode(
                    new String(password)
            );

            System.out.println("BCrypt hash:");
            System.out.println(hash);

        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }
}