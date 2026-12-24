package com.momiq;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Uygulamanın başlangıç noktası. */
@SpringBootApplication
@EnableScheduling
public class MomiqUygulamasi {

    public static void main(String[] args) {
        SpringApplication.run(MomiqUygulamasi.class, args);
    }
}
