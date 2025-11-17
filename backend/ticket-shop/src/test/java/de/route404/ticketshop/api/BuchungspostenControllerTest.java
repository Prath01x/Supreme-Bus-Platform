package de.route404.ticketshop.api;

import de.route404.ticketshop.api.dto.BuchungspostenDtoIn;
import de.route404.ticketshop.api.dto.BuchungspostenDtoOut;
import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.model.enums.Buchungsstatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for BuchungspostenController
 * Tests booking items management
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class BuchungspostenControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private BuchungDBAccess buchungDBAccess;

    private String baseUrl;
    private Buchung testBuchung;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/buchungsposten";
        
        // Create a test booking for foreign key
        testBuchung = new Buchung();
        testBuchung.setKundenId("CUST_TEST");
        testBuchung.setGesamtpreis(new BigDecimal("100.00"));
        testBuchung.setBuchungsdatum(Instant.now());
        testBuchung.setBuchungsstatus(Buchungsstatus.Pending);
        testBuchung = buchungDBAccess.persist(testBuchung);
    }

    @Test
    void testGetAllBuchungsposten() {
        // When
        ResponseEntity<BuchungspostenDtoOut[]> response = restTemplate.getForEntity(
                baseUrl + "/all",
                BuchungspostenDtoOut[].class
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testCreateBuchungsposten_Success() {
        // Given
        BuchungspostenDtoIn request = new BuchungspostenDtoIn(
                testBuchung.getBuchungId(),
                100,
                new BigDecimal("49.99"),
                new BigDecimal("5.00")
        );

        // When
        ResponseEntity<BuchungspostenDtoOut> response = restTemplate.postForEntity(
                baseUrl + "/create",
                request,
                BuchungspostenDtoOut.class
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(100, response.getBody().rideId());
        assertEquals(new BigDecimal("49.99"), response.getBody().unitPrice());
        assertEquals(new BigDecimal("5.00"), response.getBody().discountApplied());
    }

    @Test
    void testCreateBuchungsposten_InvalidBookingId() {
        // Given
        BuchungspostenDtoIn request = new BuchungspostenDtoIn(
                99999, // Non-existent booking ID
                100,
                new BigDecimal("49.99"),
                new BigDecimal("0.00")
        );

        // When
        ResponseEntity<BuchungspostenDtoOut> response = restTemplate.postForEntity(
                baseUrl + "/create",
                request,
                BuchungspostenDtoOut.class
        );

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testGetBuchungspostenById_Found() {
        // Given - Create a buchungsposten first
        BuchungspostenDtoIn request = new BuchungspostenDtoIn(
                testBuchung.getBuchungId(),
                200,
                new BigDecimal("75.00"),
                new BigDecimal("10.00")
        );
        ResponseEntity<BuchungspostenDtoOut> created = restTemplate.postForEntity(
                baseUrl + "/create",
                request,
                BuchungspostenDtoOut.class
        );

        // When
        ResponseEntity<BuchungspostenDtoOut> response = restTemplate.getForEntity(
                baseUrl + "/" + created.getBody().postenId(),
                BuchungspostenDtoOut.class
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(created.getBody().postenId(), response.getBody().postenId());
    }

    @Test
    void testDeleteBuchungsposten_Success() {
        // Given - Create a buchungsposten first
        BuchungspostenDtoIn request = new BuchungspostenDtoIn(
                testBuchung.getBuchungId(),
                300,
                new BigDecimal("60.00"),
                new BigDecimal("0.00")
        );
        ResponseEntity<BuchungspostenDtoOut> created = restTemplate.postForEntity(
                baseUrl + "/create",
                request,
                BuchungspostenDtoOut.class
        );

        // When
        restTemplate.delete(baseUrl + "/" + created.getBody().postenId());

        // Then - Verify it's deleted
        ResponseEntity<BuchungspostenDtoOut> response = restTemplate.getForEntity(
                baseUrl + "/" + created.getBody().postenId(),
                BuchungspostenDtoOut.class
        );
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
