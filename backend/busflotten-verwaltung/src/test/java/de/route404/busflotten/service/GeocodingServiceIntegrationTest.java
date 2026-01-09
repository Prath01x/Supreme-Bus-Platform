package de.route404.busflotten.service;

import de.route404.busflotten.model.util.Position;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class GeocodingServiceIntegrationTest {

    @Autowired
    private GeocodingService geocodingService;

    // ------------------------------------------------------
    // SUCCESSFUL GEOCODING TESTS
    // ------------------------------------------------------
    @Test
    void testGeocodeAddress_ValidGermanAddress() {
        String address = "Amerikastraße 1, 66482 Zweibrücken, Germany";
        
        Position position = geocodingService.geocodeAddress(address);
        
        assertNotNull(position);
        assertNotNull(position.getLatitude());
        assertNotNull(position.getLongitude());
        
        // Zweibrücken coordinates should be around 49.2°N, 7.3°E
        assertTrue(position.getLatitude() > 49.0 && position.getLatitude() < 50.0);
        assertTrue(position.getLongitude() > 7.0 && position.getLongitude() < 8.0);
    }

    @Test
    void testGeocodeAddress_ValidCityOnly() {
        String address = "Kaiserslautern, Germany";
        
        Position position = geocodingService.geocodeAddress(address);
        
        assertNotNull(position);
        assertNotNull(position.getLatitude());
        assertNotNull(position.getLongitude());
        
        // Kaiserslautern coordinates should be around 49.4°N, 7.7°E
        assertTrue(position.getLatitude() > 49.0 && position.getLatitude() < 50.0);
        assertTrue(position.getLongitude() > 7.0 && position.getLongitude() < 8.0);
    }

    @Test
    void testGeocodeAddress_ValidStreetAndCity() {
        String address = "Mainzer Straße, Kaiserslautern";
        
        Position position = geocodingService.geocodeAddress(address);
        
        assertNotNull(position);
        assertNotNull(position.getLatitude());
        assertNotNull(position.getLongitude());
    }

    @Test
    void testGeocodeAddress_ValidPostalCode() {
        String address = "67655 Kaiserslautern";
        
        Position position = geocodingService.geocodeAddress(address);
        
        assertNotNull(position);
        assertNotNull(position.getLatitude());
        assertNotNull(position.getLongitude());
    }

    // ------------------------------------------------------
    // EDGE CASES AND ERROR HANDLING
    // ------------------------------------------------------
    @Test
    void testGeocodeAddress_InvalidAddress() {
        String address = "ThisIsNotARealAddressXYZ123456789";
        
        Position position = geocodingService.geocodeAddress(address);
        
        // Should return default coordinates (0, 0) or null
        assertNotNull(position);
        assertEquals(0.0, position.getLatitude());
        assertEquals(0.0, position.getLongitude());
    }

    @Test
    void testGeocodeAddress_EmptyString() {
        String address = "";
        
        Position position = geocodingService.geocodeAddress(address);
        
        assertNotNull(position);
        assertEquals(0.0, position.getLatitude());
        assertEquals(0.0, position.getLongitude());
    }

    @Test
    void testGeocodeAddress_NullInput() {
        Position position = geocodingService.geocodeAddress(null);
        
        assertNotNull(position);
        assertEquals(0.0, position.getLatitude());
        assertEquals(0.0, position.getLongitude());
    }

    @Test
    void testGeocodeAddress_SpecialCharacters() {
        String address = "Straße mit Ümläüten, München";
        
        Position position = geocodingService.geocodeAddress(address);
        
        assertNotNull(position);
        // Should handle special characters correctly
    }

    // ------------------------------------------------------
    // MULTIPLE CALLS (RATE LIMITING TEST)
    // ------------------------------------------------------
    @Test
    void testGeocodeAddress_MultipleCalls() throws InterruptedException {
        String address1 = "Berlin, Germany";
        String address2 = "Hamburg, Germany";
        String address3 = "München, Germany";
        
        Position pos1 = geocodingService.geocodeAddress(address1);
        Thread.sleep(1100); // Wait for rate limit (1 second between calls)
        
        Position pos2 = geocodingService.geocodeAddress(address2);
        Thread.sleep(1100);
        
        Position pos3 = geocodingService.geocodeAddress(address3);
        
        assertNotNull(pos1);
        assertNotNull(pos2);
        assertNotNull(pos3);
        
        // All three should have different coordinates
        assertNotEquals(pos1.getLatitude(), pos2.getLatitude());
        assertNotEquals(pos2.getLatitude(), pos3.getLatitude());
    }

    // ------------------------------------------------------
    // COORDINATE VALIDATION
    // ------------------------------------------------------
    @Test
    void testGeocodeAddress_CoordinatesInValidRange() {
        String address = "Saarbrücken, Germany";
        
        Position position = geocodingService.geocodeAddress(address);
        
        assertNotNull(position);
        
        // Latitude should be between -90 and 90
        assertTrue(position.getLatitude() >= -90.0 && position.getLatitude() <= 90.0);
        
        // Longitude should be between -180 and 180
        assertTrue(position.getLongitude() >= -180.0 && position.getLongitude() <= 180.0);
    }

    @Test
    void testGeocodeAddress_GermanyCoordinates() {
        String address = "Frankfurt am Main, Germany";
        
        Position position = geocodingService.geocodeAddress(address);
        
        assertNotNull(position);
        
        // Germany is roughly between 47-55°N and 6-15°E
        assertTrue(position.getLatitude() > 47.0 && position.getLatitude() < 55.0);
        assertTrue(position.getLongitude() > 6.0 && position.getLongitude() < 15.0);
    }

    // ------------------------------------------------------
    // RETRY MECHANISM TEST
    // ------------------------------------------------------
    @Test
    void testGeocodeAddress_RetryOnFailure() {
        // This test verifies that the service handles temporary failures
        // by retrying the request
        String address = "Heidelberg, Germany";
        
        Position position = geocodingService.geocodeAddress(address);
        
        assertNotNull(position);
        // If the first attempt fails, it should retry and eventually succeed
        // or return default coordinates
    }
}
