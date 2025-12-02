package de.route404.ticketshop.api;

import de.route404.ticketshop.ApiIntegrationTestBase;
import de.route404.ticketshop.api.dto.BuchungDtoIn;
import de.route404.ticketshop.api.dto.BuchungDtoOut;
import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.model.enums.Buchungsstatus;
import de.route404.ticketshop.service.BuchungService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class BuchungControllerTest extends ApiIntegrationTestBase {

    @Autowired
    private BuchungDBAccess buchungDBAccess;

    // ➜ wird anstelle des echten Services in den Controller injiziert
    @MockitoBean
    private BuchungService buchungService;

    @Test
    void testGetAllBuchungen_EmptyList() {
        // When
        ResponseEntity<BuchungDtoOut[]> response = restTemplate.getForEntity(
                baseUrl + "/all",
                BuchungDtoOut[].class
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testCreateBuchung_Success() {
        List<BuchungDtoIn.AngebotItem> angebote = List.of(
                new BuchungDtoIn.AngebotItem(1),   // Angebot-ID 1
                new BuchungDtoIn.AngebotItem(2)    // Angebot-ID 2
        );

        // Given – Request DTO
        BuchungDtoIn request = new BuchungDtoIn(
                "CUST001",
                angebote,
                new BigDecimal("99.99"),
                "Pending"
        );

        // Fake-Buchung, die der Service zurückgeben soll
        Buchung fake = new Buchung();
        fake.setBuchungId(123);
        fake.setKundenId("CUST001");
        fake.setGesamtpreis(new BigDecimal("99.99"));
        fake.setBuchungsstatus(Buchungsstatus.Pending);
        fake.setBuchungsdatum(Instant.now());
        fake.setPosten(Collections.emptyList());

        // ➜ Kein externer Call mehr: createBooking wird gemockt
        when(buchungService.createBooking(eq("CUST001"), anyList()))
                .thenReturn(fake);

        // When
        ResponseEntity<BuchungDtoOut> response = restTemplate.postForEntity(
                baseUrl + "/create",
                request,
                BuchungDtoOut.class
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("CUST001", response.getBody().customerId());
        assertEquals(new BigDecimal("99.99"), response.getBody().totalPrice());
        assertEquals("Pending", response.getBody().status());
        assertNotNull(response.getBody().bookingId());
    }

    @Test
    void testGetBuchungById_Found() {
        // Given - Create a booking first (direkt über DB, ohne externen Service)
        Buchung buchung = new Buchung();
        buchung.setKundenId("CUST002");
        buchung.setGesamtpreis(new BigDecimal("150.00"));
        buchung.setBuchungsdatum(Instant.now());
        buchung.setBuchungsstatus(Buchungsstatus.Pending);
        Buchung saved = buchungDBAccess.persist(buchung);

        // When
        ResponseEntity<BuchungDtoOut> response = restTemplate.getForEntity(
                baseUrl + "/" + saved.getBuchungId(),
                BuchungDtoOut.class
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(saved.getBuchungId(), response.getBody().bookingId());
        assertEquals("CUST002", response.getBody().customerId());
    }

    @Test
    void testGetBuchungById_NotFound() {
        // When
        ResponseEntity<BuchungDtoOut> response = restTemplate.getForEntity(
                baseUrl + "/99999",
                BuchungDtoOut.class
        );

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testDeleteBuchung_Success() {
        // Given - Create a booking first (ohne externen Service)
        Buchung buchung = new Buchung();
        buchung.setKundenId("CUST003");
        buchung.setGesamtpreis(new BigDecimal("200.00"));
        buchung.setBuchungsdatum(Instant.now());
        buchung.setBuchungsstatus(Buchungsstatus.Pending);
        Buchung saved = buchungDBAccess.persist(buchung);

        // When
        restTemplate.delete(baseUrl + "/" + saved.getBuchungId());

        // Then - Verify it's deleted
        ResponseEntity<BuchungDtoOut> response = restTemplate.getForEntity(
                baseUrl + "/" + saved.getBuchungId(),
                BuchungDtoOut.class
        );
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testDeleteBuchung_NotFound() {
        // When
        restTemplate.delete(baseUrl + "/99999");

        // Then - Should not throw error, just return 404
        ResponseEntity<Void> response = restTemplate.getForEntity(
                baseUrl + "/99999",
                Void.class
        );
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testCreateBuchung_WithDifferentStatuses() {
        List<BuchungDtoIn.AngebotItem> angebote = List.of(
                new BuchungDtoIn.AngebotItem(1),   // Angebot-ID 1
                new BuchungDtoIn.AngebotItem(2)    // Angebot-ID 2
        );

        // Pending-Buchung vorbereiten
        Buchung pending = new Buchung();
        pending.setBuchungId(201);
        pending.setKundenId("CUST004");
        pending.setGesamtpreis(new BigDecimal("50.00"));
        pending.setBuchungsstatus(Buchungsstatus.Pending);
        pending.setBuchungsdatum(Instant.now());
        pending.setPosten(Collections.emptyList());

        when(buchungService.createBooking(eq("CUST004"), anyList()))
                .thenReturn(pending);

        // Confirmed-Buchung vorbereiten
        Buchung confirmed = new Buchung();
        confirmed.setBuchungId(202);
        confirmed.setKundenId("CUST005");
        confirmed.setGesamtpreis(new BigDecimal("75.00"));
        confirmed.setBuchungsstatus(Buchungsstatus.Confirmed);
        confirmed.setBuchungsdatum(Instant.now());
        confirmed.setPosten(Collections.emptyList());

        when(buchungService.createBooking(eq("CUST005"), anyList()))
                .thenReturn(confirmed);

        // Test Pending status
        BuchungDtoIn pendingRequest = new BuchungDtoIn("CUST004", angebote, new BigDecimal("50.00"), "Pending");
        ResponseEntity<BuchungDtoOut> pendingResponse = restTemplate.postForEntity(
                baseUrl + "/create", pendingRequest, BuchungDtoOut.class
        );
        assertEquals(HttpStatus.OK, pendingResponse.getStatusCode());
        assertEquals("Pending", pendingResponse.getBody().status());

        // Test Confirmed status
        BuchungDtoIn confirmedRequest = new BuchungDtoIn("CUST005", angebote, new BigDecimal("75.00"), "Confirmed");
        ResponseEntity<BuchungDtoOut> confirmedResponse = restTemplate.postForEntity(
                baseUrl + "/create", confirmedRequest, BuchungDtoOut.class
        );
        assertEquals(HttpStatus.OK, confirmedResponse.getStatusCode());
        assertEquals("Confirmed", confirmedResponse.getBody().status());
    }
}
