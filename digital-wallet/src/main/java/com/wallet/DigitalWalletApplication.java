package com.wallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class DigitalWalletApplication {

    public static void main(String[] args) {
        // Use canonical IANA ID so PostgreSQL accepts the startup TimeZone parameter on Windows.
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        SpringApplication.run(DigitalWalletApplication.class, args);
    }
}
