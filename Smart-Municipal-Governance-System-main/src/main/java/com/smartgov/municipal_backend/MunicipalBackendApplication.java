package com.smartgov.municipal_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// CRITICAL FIX: Tell Spring to scan the 'api' package as well as the 'municipal_backend' package.
@SpringBootApplication(scanBasePackages = {"com.smartgov.municipal_backend", "com.smartgov.api"})
public class MunicipalBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(MunicipalBackendApplication.class, args);
    }
}