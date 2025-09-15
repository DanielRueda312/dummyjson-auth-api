package com.example.dummyjsonauthapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class DummyjsonAuthApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(DummyjsonAuthApiApplication.class, args);
    }

}

