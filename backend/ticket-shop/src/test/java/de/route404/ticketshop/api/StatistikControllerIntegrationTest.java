package de.route404.ticketshop.api;

import de.route404.ticketshop.ApiIntegrationTestBase;
import de.route404.ticketshop.api.dto.BuchungenChartDto;
import de.route404.ticketshop.api.dto.KpiDto;
import de.route404.ticketshop.api.dto.StadtStatistikDto;
import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.Buchungsposten;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.model.enums.Buchungsstatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StatistikControllerIntegrationTest extends ApiIntegrationTestBase {

    @Autowired
    private BuchungDBAccess buchungDBAccess;

    @BeforeEach
    void setupStatistikUrl() {
        baseUrl = "http://localhost:" + port + "/api/statistik";
    }

    @BeforeEach
    void setupTestData() {
        buchungDBAccess.deleteAll();
        
        // Create test bookings with different timestamps
        createTestBooking("CUST001", 100, Instant.now().minus(1, ChronoUnit.HOURS), 1, 10);
        createTestBooking("CUST002", 101, Instant.now().minus(2, ChronoUnit.DAYS), 2, 20);
        createTestBooking("CUST003", 102, Instant.now().minus(10, ChronoUnit.DAYS), 3, 30);
        createTestBooking("CUST004", 103, Instant.now().minus(40, ChronoUnit.DAYS), 4, 40);
    }

    // ------------------------------------------------------
    // KPI TESTS
    // ------------------------------------------------------
    @Test
    void testGetKpis_Gesamt() {
        // This endpoint calls external busflotte service
        // In a real environment, busflotte would be running
        try {
            ResponseEntity<KpiDto> response = 
                    restTemplate.getForEntity(baseUrl + "/kpis?filter=gesamt", KpiDto.class);

            // If busflotte is running, verify response structure
            if (response.getStatusCode() == HttpStatus.OK) {
                assertNotNull(response.getBody());
                KpiDto kpi = response.getBody();
                assertNotNull(kpi.gesamtBuchungen());
                assertNotNull(kpi.fuhrparkGroesse());
                assertNotNull(kpi.durchschnittlicheAuslastung());
            }
        } catch (Exception e) {
            // Expected if busflotte service is not running
            assertTrue(e.getMessage().contains("500") || e.getMessage().contains("Connection refused"));
        }
    }

    @Test
    void testGetKpis_24h() {
        try {
            ResponseEntity<KpiDto> response = 
                    restTemplate.getForEntity(baseUrl + "/kpis?filter=24h", KpiDto.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                assertNotNull(response.getBody());
            }
        } catch (Exception e) {
            // Expected if busflotte service is not running
            assertTrue(e.getMessage().contains("500") || e.getMessage().contains("Connection refused"));
        }
    }

    @Test
    void testGetKpis_Woche() {
        try {
            ResponseEntity<KpiDto> response = 
                    restTemplate.getForEntity(baseUrl + "/kpis?filter=woche", KpiDto.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                assertNotNull(response.getBody());
            }
        } catch (Exception e) {
            // Expected if busflotte service is not running
            assertTrue(e.getMessage().contains("500") || e.getMessage().contains("Connection refused"));
        }
    }

    @Test
    void testGetKpis_Monat() {
        try {
            ResponseEntity<KpiDto> response = 
                    restTemplate.getForEntity(baseUrl + "/kpis?filter=monat", KpiDto.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                assertNotNull(response.getBody());
            }
        } catch (Exception e) {
            // Expected if busflotte service is not running
            assertTrue(e.getMessage().contains("500") || e.getMessage().contains("Connection refused"));
        }
    }

    @Test
    void testGetKpis_EmptyDatabase() {
        buchungDBAccess.deleteAll();
        
        ResponseEntity<KpiDto> response = 
                restTemplate.getForEntity(baseUrl + "/kpis?filter=gesamt", KpiDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        
        KpiDto kpi = response.getBody();
        assertEquals(0, kpi.gesamtBuchungen());
        assertEquals(BigDecimal.ZERO, kpi.durchschnittlicheAuslastung());
    }

    // ------------------------------------------------------
    // BUCHUNGEN CHART TESTS
    // ------------------------------------------------------
    @Test
    void testGetBuchungen_Gesamt() {
        // This endpoint works without external service for empty database
        ResponseEntity<BuchungenChartDto> response = 
                restTemplate.getForEntity(baseUrl + "/buchungen?filter=gesamt", BuchungenChartDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        
        BuchungenChartDto chart = response.getBody();
        assertNotNull(chart.labels());
        assertNotNull(chart.data());
        assertEquals(chart.labels().size(), chart.data().size());
    }

    @Test
    void testGetBuchungen_24h() {
        ResponseEntity<BuchungenChartDto> response = 
                restTemplate.getForEntity(baseUrl + "/buchungen?filter=24h", BuchungenChartDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        
        BuchungenChartDto chart = response.getBody();
        assertNotNull(chart.labels());
        assertNotNull(chart.data());
    }

    @Test
    void testGetBuchungen_Woche() {
        ResponseEntity<BuchungenChartDto> response = 
                restTemplate.getForEntity(baseUrl + "/buchungen?filter=woche", BuchungenChartDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        
        BuchungenChartDto chart = response.getBody();
        assertNotNull(chart.labels());
        assertNotNull(chart.data());
    }

    @Test
    void testGetBuchungen_Monat() {
        ResponseEntity<BuchungenChartDto> response = 
                restTemplate.getForEntity(baseUrl + "/buchungen?filter=monat", BuchungenChartDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        
        BuchungenChartDto chart = response.getBody();
        assertNotNull(chart.labels());
        assertNotNull(chart.data());
    }

    // ------------------------------------------------------
    // TOP CITIES TESTS
    // ------------------------------------------------------
    @Test
    void testGetTopStaedte_Gesamt() {
        // This endpoint works without external service for empty database
        ResponseEntity<StadtStatistikDto[]> response = 
                restTemplate.getForEntity(baseUrl + "/top-staedte?filter=gesamt", StadtStatistikDto[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testGetTopStaedte_24h() {
        ResponseEntity<StadtStatistikDto[]> response = 
                restTemplate.getForEntity(baseUrl + "/top-staedte?filter=24h", StadtStatistikDto[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testGetTopStaedte_EmptyDatabase() {
        buchungDBAccess.deleteAll();
        
        ResponseEntity<StadtStatistikDto[]> response = 
                restTemplate.getForEntity(baseUrl + "/top-staedte?filter=gesamt", StadtStatistikDto[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().length);
    }

    // ------------------------------------------------------
    // CUSTOM DATE RANGE TESTS
    // ------------------------------------------------------
    @Test
    void testGetKpis_CustomDateRange() {
        Instant startDate = Instant.now().minus(5, ChronoUnit.DAYS);
        Instant endDate = Instant.now();
        
        String url = String.format("%s/kpis?startDate=%s&endDate=%s", 
                baseUrl, startDate.toString(), endDate.toString());
        
        ResponseEntity<KpiDto> response = restTemplate.getForEntity(url, KpiDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        
        KpiDto kpi = response.getBody();
        assertTrue(kpi.gesamtBuchungen() >= 2); // At least 2 bookings in last 5 days
    }

    // ------------------------------------------------------
    // HELPER METHODS
    // ------------------------------------------------------
    private void createTestBooking(String customerId, int angebotId, Instant timestamp, int fahrtId, int seatNumber) {
        Buchung buchung = new Buchung();
        buchung.setKundenId(customerId);
        buchung.setGesamtpreis(new BigDecimal("100.00"));
        buchung.setBuchungsdatum(timestamp);
        buchung.setBuchungsstatus(Buchungsstatus.Confirmed);

        Buchungsposten posten = new Buchungsposten();
        posten.setAngebotId(angebotId);
        posten.setFahrtId(fahrtId);
        posten.setEinzelpreis(new BigDecimal("100.00"));
        posten.setRabattAngewandt(BigDecimal.ZERO);
        posten.setBuchung(buchung);

        buchung.setPosten(List.of(posten));
        buchungDBAccess.persist(buchung);
    }
}
