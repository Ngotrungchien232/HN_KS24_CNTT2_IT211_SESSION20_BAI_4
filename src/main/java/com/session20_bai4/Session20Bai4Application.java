package com.session20_bai4;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class Session20Bai4Application {

    public static void main(String[] args) {
        SpringApplication.run(Session20Bai4Application.class, args);
    }

}
