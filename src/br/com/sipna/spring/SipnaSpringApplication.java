package br.com.sipna.spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "br.com.sipna")
public class SipnaSpringApplication {

    public static void main(String[] args) {
        SpringApplication.run(SipnaSpringApplication.class, args);
    }
}
