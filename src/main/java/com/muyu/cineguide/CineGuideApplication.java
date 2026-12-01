package com.muyu.cineguide;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.muyu.cineguide.mapper")
@SpringBootApplication
public class CineGuideApplication {

    public static void main(String[] args) {
        SpringApplication.run(CineGuideApplication.class, args);
    }

}
