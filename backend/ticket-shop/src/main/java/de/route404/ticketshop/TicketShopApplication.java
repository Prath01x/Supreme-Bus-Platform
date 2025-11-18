package de.route404.ticketshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

/**
 * Main Spring Boot Application for Ticket-Shop Service.
 * 
 * This service handles:
 * - Booking management (Buchungen)
 * - Seat reservations (Sitzplatzreservierungen)
 * - Integration with Kunden-Management, Busflotten-Verwaltung, and Ticketversand
 */
@SpringBootApplication
public class TicketShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketShopApplication.class, args);
    }
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}

