package de.route404.busflotten.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.route404.busflotten.model.util.Position;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Service for geocoding addresses to coordinates using OpenStreetMap Nominatim API.
 * Based on implementation from carpooling project (SS25).
 */
@Service
public class GeocodingService {
    private static final String NOMINATIM_URL = "https://nominatim.openstreetmap.org/search";
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private static final Logger logger = LoggerFactory.getLogger(GeocodingService.class);

    public GeocodingService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Converts an address string to geographic coordinates using Nominatim API.
     * 
     * @param address Full address string (e.g., "Gottlieb-Daimler-Straße 47, 67663 Kaiserslautern, Germany")
     * @return Position with longitude and latitude, or (0,0) if geocoding fails
     */
    public Position geocodeAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            logger.warn("Empty address provided for geocoding");
            return new Position(0.0, 0.0);
        }

        String url = NOMINATIM_URL + "?q=" + address + "&format=json&limit=1";
        logger.info("Geocoding request for address: {}", address);

        // Retry up to 3 times with rate limiting
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                // Respect Nominatim rate limit (1 request per second)
                Thread.sleep(1000);
                
                String response = restTemplate.getForObject(url, String.class);
                logger.debug("Nominatim raw response: {}", response);

                // Parse JSON response
                NominatimResponse[] positions = objectMapper.readValue(response, NominatimResponse[].class);

                if (positions != null && positions.length > 0) {
                    double lat = Double.parseDouble(positions[0].lat);
                    double lon = Double.parseDouble(positions[0].lon);
                    logger.info("Successfully geocoded address to coordinates: lat={}, lon={}", lat, lon);
                    return new Position(lon, lat);
                } else {
                    logger.warn("No coordinates found for address: {}, attempt {}/3", address, attempt);
                }

                if (attempt == 3) {
                    logger.error("Failed to geocode after 3 attempts, returning default coordinates (0,0)");
                    return new Position(0.0, 0.0);
                }
            } catch (Exception e) {
                logger.error("Error during geocoding attempt {}/3: {}", attempt, e.getMessage(), e);
                if (attempt == 3) {
                    logger.error("Failed to geocode after 3 attempts due to errors, returning default coordinates (0,0)");
                    return new Position(0.0, 0.0);
                }
            }
            
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                logger.error("Thread interrupted during geocoding delay");
                return new Position(0.0, 0.0);
            }
        }
        return new Position(0.0, 0.0);
    }

    /**
     * Inner class to map Nominatim JSON response.
     */
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    private static class NominatimResponse {
        public String lat;
        public String lon;
        public String display_name;
    }
}
