package de.route404.busflotten.api;

import de.route404.busflotten.api.dto.HaltestelleDtoIn;
import de.route404.busflotten.api.dto.HaltestelleDtoOut;
import de.route404.busflotten.api.dto.PositionDto;
import de.route404.busflotten.model.util.Position;
import de.route404.busflotten.service.GeocodingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class HaltestelleControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @MockitoBean
    private GeocodingService geocodingService;

    private String baseUrl;

    @BeforeEach
    void setup() {
        baseUrl = "http://localhost:" + port + "/api/haltestellen";
    }

    // ------------------------------------------------------
    // CREATE WITH COORDINATES
    // ------------------------------------------------------
    @Test
    void testCreateHaltestelle_WithCoordinates() {
        PositionDto position = new PositionDto(7.7683, 49.4521); // longitude, latitude
        HaltestelleDtoIn request = new HaltestelleDtoIn(
                "Hauptbahnhof Kaiserslautern",
                "Kaiserslautern",
                position,
                null
        );

        ResponseEntity<HaltestelleDtoOut> response = 
                restTemplate.postForEntity(baseUrl, request, HaltestelleDtoOut.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Hauptbahnhof Kaiserslautern", response.getBody().name());
        assertEquals("Kaiserslautern", response.getBody().stadt());
        assertEquals(49.4521, response.getBody().positionDto().latitude());
        assertEquals(7.7683, response.getBody().positionDto().longitude());
    }

    // ------------------------------------------------------
    // CREATE WITH ADDRESS (GEOCODING)
    // ------------------------------------------------------
    @Test
    void testCreateHaltestelle_WithAddress() {
        String address = "Bahnhofstraße 1, 67655 Kaiserslautern";
        
        // Mock geocoding service
        Position mockPosition = new Position(7.7683, 49.4521); // longitude, latitude
        when(geocodingService.geocodeAddress(address)).thenReturn(mockPosition);

        HaltestelleDtoIn request = new HaltestelleDtoIn(
                "Bahnhof Kaiserslautern",
                "Kaiserslautern",
                null,
                address
        );

        ResponseEntity<HaltestelleDtoOut> response = 
                restTemplate.postForEntity(baseUrl, request, HaltestelleDtoOut.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Bahnhof Kaiserslautern", response.getBody().name());
        assertEquals(49.4521, response.getBody().positionDto().latitude());
        assertEquals(7.7683, response.getBody().positionDto().longitude());
    }

    // ------------------------------------------------------
    // CREATE WITH BOTH ADDRESS AND COORDINATES (ADDRESS PRIORITY)
    // ------------------------------------------------------
    @Test
    void testCreateHaltestelle_AddressTakesPriority() {
        String address = "Mainzer Straße, Kaiserslautern";
        PositionDto manualPosition = new PositionDto(7.0, 49.0); // longitude, latitude
        
        // Mock geocoding service with different coordinates
        Position geocodedPosition = new Position(7.7683, 49.4521);
        when(geocodingService.geocodeAddress(address)).thenReturn(geocodedPosition);

        HaltestelleDtoIn request = new HaltestelleDtoIn(
                "Test Haltestelle",
                "Kaiserslautern",
                manualPosition,
                address
        );

        ResponseEntity<HaltestelleDtoOut> response = 
                restTemplate.postForEntity(baseUrl, request, HaltestelleDtoOut.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        
        // Should use geocoded coordinates, not manual ones
        assertEquals(49.4521, response.getBody().positionDto().latitude());
        assertEquals(7.7683, response.getBody().positionDto().longitude());
    }

    // ------------------------------------------------------
    // UPDATE WITH ADDRESS
    // ------------------------------------------------------
    @Test
    void testUpdateHaltestelle_WithAddress() {
        // First create a Haltestelle
        PositionDto initialPosition = new PositionDto(7.0, 49.0); // longitude, latitude
        HaltestelleDtoIn createRequest = new HaltestelleDtoIn(
                "Initial Haltestelle",
                "Kaiserslautern",
                initialPosition,
                null
        );

        ResponseEntity<HaltestelleDtoOut> createResponse = 
                restTemplate.postForEntity(baseUrl, createRequest, HaltestelleDtoOut.class);

        Integer haltestelleId = createResponse.getBody().id();

        // Now update with address
        String newAddress = "Amerikastraße 1, Zweibrücken";
        Position geocodedPosition = new Position(7.3639, 49.2477);
        when(geocodingService.geocodeAddress(newAddress)).thenReturn(geocodedPosition);

        HaltestelleDtoIn updateRequest = new HaltestelleDtoIn(
                "Updated Haltestelle",
                "Zweibrücken",
                null,
                newAddress
        );

        HttpEntity<HaltestelleDtoIn> entity = new HttpEntity<>(updateRequest);
        ResponseEntity<HaltestelleDtoOut> updateResponse = 
                restTemplate.exchange(baseUrl + "/" + haltestelleId, 
                        HttpMethod.PUT, entity, HaltestelleDtoOut.class);

        assertEquals(HttpStatus.OK, updateResponse.getStatusCode());
        assertNotNull(updateResponse.getBody());
        assertEquals("Updated Haltestelle", updateResponse.getBody().name());
        assertEquals("Zweibrücken", updateResponse.getBody().stadt());
        assertEquals(49.2477, updateResponse.getBody().positionDto().latitude());
        assertEquals(7.3639, updateResponse.getBody().positionDto().longitude());
    }

    // ------------------------------------------------------
    // GET ALL HALTESTELLEN
    // ------------------------------------------------------
    @Test
    void testGetAllHaltestellen() {
        // Create multiple Haltestellen
        createTestHaltestelle("Haltestelle 1", "Stadt 1", 49.0, 7.0);
        createTestHaltestelle("Haltestelle 2", "Stadt 2", 49.1, 7.1);
        createTestHaltestelle("Haltestelle 3", "Stadt 3", 49.2, 7.2);

        ResponseEntity<HaltestelleDtoOut[]> response = 
                restTemplate.getForEntity(baseUrl + "/all", HaltestelleDtoOut[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length >= 3);
    }

    // ------------------------------------------------------
    // GET BY ID
    // ------------------------------------------------------
    @Test
    void testGetHaltestelleById() {
        HaltestelleDtoOut created = createTestHaltestelle("Test Haltestelle", "Test Stadt", 49.5, 7.5);

        ResponseEntity<HaltestelleDtoOut> response = 
                restTemplate.getForEntity(baseUrl + "/" + created.id(), HaltestelleDtoOut.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(created.id(), response.getBody().id());
        assertEquals("Test Haltestelle", response.getBody().name());
    }

    @Test
    void testGetHaltestelleById_NotFound() {
        ResponseEntity<HaltestelleDtoOut> response = 
                restTemplate.getForEntity(baseUrl + "/99999", HaltestelleDtoOut.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // ------------------------------------------------------
    // DELETE
    // ------------------------------------------------------
    @Test
    void testDeleteHaltestelle() {
        HaltestelleDtoOut created = createTestHaltestelle("To Delete", "Delete Stadt", 49.6, 7.6);

        restTemplate.delete(baseUrl + "/" + created.id());

        ResponseEntity<HaltestelleDtoOut> response = 
                restTemplate.getForEntity(baseUrl + "/" + created.id(), HaltestelleDtoOut.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // ------------------------------------------------------
    // ERROR HANDLING
    // ------------------------------------------------------
    @Test
    void testCreateHaltestelle_InvalidGeocodingFallback() {
        String invalidAddress = "ThisIsNotARealAddress12345";
        
        // Mock geocoding service to return default coordinates
        Position defaultPosition = new Position(0.0, 0.0);
        when(geocodingService.geocodeAddress(invalidAddress)).thenReturn(defaultPosition);

        HaltestelleDtoIn request = new HaltestelleDtoIn(
                "Invalid Address Haltestelle",
                "Unknown",
                null,
                invalidAddress
        );

        ResponseEntity<HaltestelleDtoOut> response = 
                restTemplate.postForEntity(baseUrl, request, HaltestelleDtoOut.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        // Should use default coordinates
        assertEquals(0.0, response.getBody().positionDto().latitude());
        assertEquals(0.0, response.getBody().positionDto().longitude());
    }

    @Test
    void testCreateHaltestelle_MissingBothAddressAndCoordinates() {
        HaltestelleDtoIn request = new HaltestelleDtoIn(
                "Missing Data Haltestelle",
                "Test Stadt",
                null,
                null
        );

        // The controller validates and returns 400 BAD_REQUEST when both are missing
        ResponseEntity<HaltestelleDtoOut> response = 
                restTemplate.postForEntity(baseUrl, request, HaltestelleDtoOut.class);

        // Should return 400 BAD_REQUEST
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // ------------------------------------------------------
    // HELPER METHODS
    // ------------------------------------------------------
    private HaltestelleDtoOut createTestHaltestelle(String name, String stadt, double lat, double lon) {
        PositionDto position = new PositionDto(lon, lat); // PositionDto takes (longitude, latitude)
        HaltestelleDtoIn request = new HaltestelleDtoIn(name, stadt, position, null);

        ResponseEntity<HaltestelleDtoOut> response = 
                restTemplate.postForEntity(baseUrl, request, HaltestelleDtoOut.class);

        return response.getBody();
    }
}
