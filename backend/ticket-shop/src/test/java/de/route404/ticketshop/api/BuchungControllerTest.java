package de.route404.ticketshop.api;

import de.route404.ticketshop.ApiIntegrationTestBase;
import de.route404.ticketshop.api.dto.BuchungDtoIn;
import de.route404.ticketshop.api.dto.BuchungDtoOut;
import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.Buchungsposten;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class BuchungControllerTest extends ApiIntegrationTestBase {

    @Autowired
    private BuchungDBAccess buchungDBAccess;

    // wird anstelle des echten Services in den Controller injiziert
    @MockitoBean
    private BuchungService buchungService;

    // ------------------------------------------------------
    // GET ALL
    // ------------------------------------------------------
    @Test
    void testGetAllBuchungen_EmptyList() {

        buchungDBAccess.deleteAll(); // ← WICHTIG

        ResponseEntity<BuchungDtoOut[]> response =
                restTemplate.getForEntity(baseUrl + "/all", BuchungDtoOut[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().length);
    }


    // ------------------------------------------------------
    // CREATE
    // ------------------------------------------------------
    @Test
    void testCreateBuchung_Success() {

        BuchungDtoIn request = new BuchungDtoIn(
                "CUST001",
                42
        );

        // Fake-Buchung inkl. Posten
        Buchung buchung = new Buchung();
        buchung.setBuchungId(123);
        buchung.setKundenId("CUST001");
        buchung.setGesamtpreis(new BigDecimal("99.99"));
        buchung.setBuchungsstatus(Buchungsstatus.Confirmed);
        buchung.setBuchungsdatum(Instant.now());

        Buchungsposten posten = new Buchungsposten();
        posten.setAngebotId(42);
        posten.setFahrtId(10);
        posten.setEinzelpreis(new BigDecimal("99.99"));
        posten.setRabattAngewandt(BigDecimal.ZERO);
        posten.setBuchung(buchung);

        buchung.setPosten(List.of(posten));

        when(buchungService.createBooking("CUST001", 42))
                .thenReturn(buchung);

        ResponseEntity<BuchungDtoOut> response =
                restTemplate.postForEntity(baseUrl + "/create", request, BuchungDtoOut.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        assertEquals("CUST001", response.getBody().customerId());
        assertEquals(new BigDecimal("99.99"), response.getBody().totalPrice());
        assertEquals("Confirmed", response.getBody().status());

        assertNotNull(response.getBody().posten());
        assertEquals(1, response.getBody().posten().size());
        assertEquals(42, response.getBody().posten().getFirst().angebotId());
    }

    // ------------------------------------------------------
    // GET BY ID
    // ------------------------------------------------------
    @Test
    void testGetBuchungById_Found() {

        Buchung buchung = new Buchung();
        buchung.setKundenId("CUST002");
        buchung.setGesamtpreis(new BigDecimal("150.00"));
        buchung.setBuchungsdatum(Instant.now());
        buchung.setBuchungsstatus(Buchungsstatus.Pending);

        Buchungsposten posten = new Buchungsposten();
        posten.setAngebotId(77);
        posten.setFahrtId(20);
        posten.setEinzelpreis(new BigDecimal("150.00"));
        posten.setRabattAngewandt(BigDecimal.ZERO);
        posten.setBuchung(buchung);

        buchung.setPosten(List.of(posten));

        Buchung saved = buchungDBAccess.persist(buchung);

        ResponseEntity<BuchungDtoOut> response =
                restTemplate.getForEntity(baseUrl + "/" + saved.getBuchungId(), BuchungDtoOut.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        assertEquals(saved.getBuchungId(), response.getBody().bookingId());
        assertEquals("CUST002", response.getBody().customerId());
        assertEquals(77, response.getBody().posten().getFirst().angebotId());
    }

    @Test
    void testGetBuchungById_NotFound() {

        ResponseEntity<BuchungDtoOut> response =
                restTemplate.getForEntity(baseUrl + "/99999", BuchungDtoOut.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // ------------------------------------------------------
    // DELETE
    // ------------------------------------------------------
    @Test
    void testDeleteBuchung_Success() {

        Buchung buchung = new Buchung();
        buchung.setKundenId("CUST003");
        buchung.setGesamtpreis(new BigDecimal("200.00"));
        buchung.setBuchungsdatum(Instant.now());
        buchung.setBuchungsstatus(Buchungsstatus.Pending);

        Buchungsposten posten = new Buchungsposten();
        posten.setAngebotId(99);
        posten.setFahrtId(30);
        posten.setEinzelpreis(new BigDecimal("200.00"));
        posten.setRabattAngewandt(BigDecimal.ZERO);
        posten.setBuchung(buchung);

        buchung.setPosten(List.of(posten));

        Buchung saved = buchungDBAccess.persist(buchung);

        restTemplate.delete(baseUrl + "/" + saved.getBuchungId());

        ResponseEntity<BuchungDtoOut> response =
                restTemplate.getForEntity(baseUrl + "/" + saved.getBuchungId(), BuchungDtoOut.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testDeleteBuchung_NotFound() {

        restTemplate.delete(baseUrl + "/99999");

        ResponseEntity<BuchungDtoOut> response =
                restTemplate.getForEntity(baseUrl + "/99999", BuchungDtoOut.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}

