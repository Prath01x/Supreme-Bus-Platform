package de.route404.ticketversand;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TicketversandApplication{

    public static void main(String[] args) {
        SpringApplication.run(TicketversandApplication.class, args);
    }

}