package com.group5.movietheater;

import com.group5.movietheater.config.DotenvLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.scheduling.annotation.EnableScheduling;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@SpringBootApplication
@SecurityScheme(name = "api", scheme = "bearer", type = SecuritySchemeType.HTTP, in = SecuritySchemeIn.HEADER)
// http://localhost:8080/swagger-ui/index.html#/
@EnableScheduling

public class MovieTheaterApplication {

    public static void main(String[] args) {
        DotenvLoader.loadEnv();
        SpringApplication.run(MovieTheaterApplication.class, args);
    }
}
