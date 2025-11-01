package de.route404.kundenmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class KundenManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(KundenManagementApplication.class, args);
    }

}
