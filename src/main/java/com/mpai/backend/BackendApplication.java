package com.mpai.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync // Email සහ අනෙකුත් background tasks වේගවත් කිරීමට මෙය අත්‍යවශ්‍යයි
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
        System.out.println("--------------------------------------");
        System.out.println("  mpAI Pro Backend is running! 🚀    ");
        System.out.println("--------------------------------------");
    }

}