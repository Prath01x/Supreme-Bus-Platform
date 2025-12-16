package de.route404.busflotten.api.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/osrm/route/v1")
@CrossOrigin(origins = "http://localhost:63342")
public class OsrmProxyController {

    private final RestTemplate rest = new RestTemplate();

    @GetMapping("/{profile}/{coords:.+}")
    public ResponseEntity<String> route(
            @PathVariable("profile") String profile,
            @PathVariable("coords") String coords,
            HttpServletRequest request
    ) {
        String qs = request.getQueryString(); // roh, inkl. hints=;
        String url = "https://router.project-osrm.org/route/v1/" + profile + "/" + coords
                + (qs != null ? "?" + qs : "");

        HttpHeaders h = new HttpHeaders();
        h.set(HttpHeaders.USER_AGENT, "busflotte-local-proxy");
        HttpEntity<Void> entity = new HttpEntity<>(h);

        try {
            ResponseEntity<String> r = rest.exchange(url, HttpMethod.GET, entity, String.class);
            return ResponseEntity.status(r.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(r.getBody());
        } catch (HttpStatusCodeException ex) {
            // OSRM 4xx/5xx sauber weitergeben statt 500 im Proxy
            return ResponseEntity.status(ex.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(ex.getResponseBodyAsString());
        }
    }
}


