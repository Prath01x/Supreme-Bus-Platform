package de.route404.ticketshop.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BuchungFertig {

    private final BuchungService buchungService;

    public BuchungFertig(BuchungService buchungService) {
        this.buchungService = buchungService;
    }

    @Scheduled(fixedRate = 60_000) // jede Minute
    public void markCompleted() {
        int n = buchungService.completeFinishedBookings();
    }
}
