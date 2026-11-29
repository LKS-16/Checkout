package br.edu.delivery.promocoes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "br.edu.delivery")
public class PromocoesApplication {
    public static void main(String[] args) {
        SpringApplication.run(PromocoesApplication.class, args);
    }
}
