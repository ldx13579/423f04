package com.poverty;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.poverty.mapper")
public class PovertyAlleviationApplication {

    public static void main(String[] args) {
        SpringApplication.run(PovertyAlleviationApplication.class, args);
    }
}
