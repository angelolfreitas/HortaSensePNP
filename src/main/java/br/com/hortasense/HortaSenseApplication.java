package br.com.hortasense;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HortaSenseApplication {
    public static void main(String[] args) {
        SpringApplication.run(HortaSenseApplication.class, args);
    }
}
