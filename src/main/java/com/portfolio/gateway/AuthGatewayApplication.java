package com.portfolio.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// En Gateway NO usamos @EnableSpringDataWebSupport
// porque es una aplicación reactiva (WebFlux)
// tampoco necesitamos @EnableFeignClients
@SpringBootApplication
public class AuthGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthGatewayApplication.class, args);
    }
}