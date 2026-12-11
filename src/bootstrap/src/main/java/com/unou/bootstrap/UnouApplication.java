package com.unou.bootstrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.unou")
public class UnouApplication {

    public static void main(String[] args) {
        SpringApplication.run(UnouApplication.class, args);
    }
}
