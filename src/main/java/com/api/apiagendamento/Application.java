package com.api.apiagendamento;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.api.apiagendamento.Repository")
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

}
