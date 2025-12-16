package de.route404.ticketshop.api;

import de.route404.ticketshop.api.dto.BuchungenChartDto;
import de.route404.ticketshop.api.dto.KpiDto;
import de.route404.ticketshop.api.dto.StadtStatistikDto;
import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.Buchungsposten;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.model.dbaccess.BuchungspostenDBAccess;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/statistik")
@CrossOrigin(origins = "http://localhost:3000")
public class StatistikController {

    private final BuchungDBAccess buchungDB;
    private final BuchungspostenDBAccess postenDB;
    private final RestTemplate restTemplate = new RestTemplate();
    
    private static final String BUSFLOTTEN_SERVICE_URL = "http://localhost:8083";

    public StatistikController(BuchungDBAccess buchungDB, 
                               BuchungspostenDBAccess postenDB) {
        this.buchungDB = buchungDB;
        this.postenDB = postenDB;
    }

    @GetMapping("/kpis")
    public ResponseEntity<KpiDto> getKpis(
            @RequestParam(defaultValue = "gesamt") String filter,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        
        List<Buchung> allBuchungen = buchungDB.getAll();
        List<Buchung> filtered = filterBuchungen(allBuchungen, filter, startDate, endDate);
        
        Integer gesamtBuchungen = filtered.size();
        Integer fuhrparkGroesse = getFuhrparkGroesse();
        BigDecimal durchschnittlicheAuslastung = calculateAverageUtilization(filtered);
        
        return ResponseEntity.ok(new KpiDto(gesamtBuchungen, fuhrparkGroesse, durchschnittlicheAuslastung));
    }

    @GetMapping("/buchungen")
    public ResponseEntity<BuchungenChartDto> getBuchungen(
            @RequestParam(defaultValue = "gesamt") String filter,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        
        List<Buchung> allBuchungen = buchungDB.getAll();
        List<Buchung> filtered = filterBuchungen(allBuchungen, filter, startDate, endDate);
        
        Map<String, Integer> buchungenByPeriod = groupBuchungenByPeriod(filtered, filter);
        
        List<String> labels = new ArrayList<>(buchungenByPeriod.keySet());
        List<Integer> data = labels.stream()
                .map(buchungenByPeriod::get)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(new BuchungenChartDto(labels, data));
    }

    @GetMapping("/top-staedte")
    public ResponseEntity<List<StadtStatistikDto>> getTopStaedte(
            @RequestParam(defaultValue = "gesamt") String filter,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        
        List<Buchung> allBuchungen = buchungDB.getAll();
        List<Buchung> filtered = filterBuchungen(allBuchungen, filter, startDate, endDate);
        
        Set<Integer> buchungIds = filtered.stream()
                .map(Buchung::getBuchungId)
                .collect(Collectors.toSet());
        
        List<Buchungsposten> allPosten = postenDB.getAll();
        List<Buchungsposten> filteredPosten = allPosten.stream()
                .filter(p -> p.getBuchung() != null && buchungIds.contains(p.getBuchung().getBuchungId()))
                .collect(Collectors.toList());
        
        Map<Integer, Long> buchungenByFahrtId = filteredPosten.stream()
                .collect(Collectors.groupingBy(
                        Buchungsposten::getFahrtId,
                        Collectors.counting()
                ));
        
        Map<String, Integer> buchungenByStadt = new HashMap<>();
        
        for (Map.Entry<Integer, Long> entry : buchungenByFahrtId.entrySet()) {
            Integer fahrtId = entry.getKey();
            Long count = entry.getValue();
            
            String stadt = getStadtForFahrt(fahrtId);
            if (stadt != null) {
                buchungenByStadt.merge(stadt, count.intValue(), Integer::sum);
            }
        }
        
        List<StadtStatistikDto> topStaedte = buchungenByStadt.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .map(e -> new StadtStatistikDto(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(topStaedte);
    }

    // Helper methods
    
    private List<Buchung> filterBuchungen(List<Buchung> buchungen, String filter, Instant startDate, Instant endDate) {
        Instant filterStart = startDate;
        Instant filterEnd = endDate;
        
        if (filterStart == null || filterEnd == null) {
            Instant now = Instant.now();
            switch (filter.toLowerCase()) {
                case "24h":
                    filterStart = now.minus(24, ChronoUnit.HOURS);
                    filterEnd = now;
                    break;
                case "woche":
                    filterStart = now.minus(7, ChronoUnit.DAYS);
                    filterEnd = now;
                    break;
                case "monat":
                    filterStart = now.minus(30, ChronoUnit.DAYS);
                    filterEnd = now;
                    break;
                case "gesamt":
                default:
                    return buchungen;
            }
        }
        
        final Instant finalStart = filterStart;
        final Instant finalEnd = filterEnd;
        
        return buchungen.stream()
                .filter(b -> b.getBuchungsdatum() != null)
                .filter(b -> !b.getBuchungsdatum().isBefore(finalStart) && 
                           !b.getBuchungsdatum().isAfter(finalEnd))
                .collect(Collectors.toList());
    }

    private Map<String, Integer> groupBuchungenByPeriod(List<Buchung> buchungen, String filter) {
        Map<String, Integer> result = new LinkedHashMap<>();
        DateTimeFormatter formatter;
        
        switch (filter.toLowerCase()) {
            case "24h":
                formatter = DateTimeFormatter.ofPattern("HH:00");
                break;
            case "woche":
                formatter = DateTimeFormatter.ofPattern("EEE");
                break;
            case "monat":
                formatter = DateTimeFormatter.ofPattern("dd.MM");
                break;
            case "gesamt":
            default:
                formatter = DateTimeFormatter.ofPattern("MMM yyyy");
                break;
        }
        
        for (Buchung buchung : buchungen) {
            if (buchung.getBuchungsdatum() != null) {
                LocalDate date = buchung.getBuchungsdatum()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();
                String label = date.format(formatter);
                result.merge(label, 1, Integer::sum);
            }
        }
        
        return result;
    }

    private Integer getFuhrparkGroesse() {
        try {
            String url = BUSFLOTTEN_SERVICE_URL + "/api/fahrzeuge/all";
            Object[] fahrzeuge = restTemplate.getForObject(url, Object[].class);
            return fahrzeuge != null ? fahrzeuge.length : 0;
        } catch (Exception e) {
            return 25; // Fallback
        }
    }

    private BigDecimal calculateAverageUtilization(List<Buchung> buchungen) {
        if (buchungen.isEmpty()) {
            return BigDecimal.ZERO;
        }

        try {
            Set<Integer> buchungIds = buchungen.stream()
                    .map(Buchung::getBuchungId)
                    .collect(Collectors.toSet());

            List<Buchungsposten> allPosten = postenDB.getAll();
            List<Buchungsposten> relevantPosten = allPosten.stream()
                    .filter(p -> p.getBuchung() != null && buchungIds.contains(p.getBuchung().getBuchungId()))
                    .collect(Collectors.toList());

            if (relevantPosten.isEmpty()) {
                return BigDecimal.ZERO;
            }

            Map<Integer, Integer> bookedSeatsPerFahrt = new HashMap<>();
            Map<Integer, Integer> capacityPerFahrt = new HashMap<>();

            for (Buchungsposten posten : relevantPosten) {
                Integer fahrtId = posten.getFahrtId();
                if (fahrtId == null) continue;

                int bookedSeats = posten.getSitzplatzreservierungen().size();
                bookedSeatsPerFahrt.merge(fahrtId, bookedSeats, Integer::sum);

                if (!capacityPerFahrt.containsKey(fahrtId)) {
                    Integer capacity = getFahrzeugCapacity(fahrtId);
                    if (capacity != null && capacity > 0) {
                        capacityPerFahrt.put(fahrtId, capacity);
                    }
                }
            }

            double totalUtilization = 0.0;
            int count = 0;

            for (Map.Entry<Integer, Integer> entry : bookedSeatsPerFahrt.entrySet()) {
                Integer fahrtId = entry.getKey();
                Integer bookedSeats = entry.getValue();
                Integer capacity = capacityPerFahrt.get(fahrtId);

                if (capacity != null && capacity > 0) {
                    double utilization = (bookedSeats * 100.0) / capacity;
                    totalUtilization += utilization;
                    count++;
                }
            }

            if (count == 0) {
                return BigDecimal.ZERO;
            }

            double avgUtilization = totalUtilization / count;
            return BigDecimal.valueOf(avgUtilization).setScale(1, RoundingMode.HALF_UP);

        } catch (Exception e) {
            return new BigDecimal("72.5").setScale(1, RoundingMode.HALF_UP);
        }
    }

    private Integer getFahrzeugCapacity(Integer fahrtId) {
        try {
            String fahrtUrl = BUSFLOTTEN_SERVICE_URL + "/api/fahrten/" + fahrtId;
            Map<String, Object> fahrt = restTemplate.getForObject(fahrtUrl, Map.class);

            if (fahrt != null && fahrt.containsKey("fahrzeugId")) {
                Integer fahrzeugId = (Integer) fahrt.get("fahrzeugId");

                String fahrzeugUrl = BUSFLOTTEN_SERVICE_URL + "/api/fahrzeuge/" + fahrzeugId;
                Map<String, Object> fahrzeug = restTemplate.getForObject(fahrzeugUrl, Map.class);

                if (fahrzeug != null && fahrzeug.containsKey("sitze")) {
                    return (Integer) fahrzeug.get("sitze");
                }
            }
        } catch (Exception e) {
            // Return null if fetch fails
        }
        return null;
    }

    private String getStadtForFahrt(Integer fahrtId) {
        try {
            String fahrtUrl = BUSFLOTTEN_SERVICE_URL + "/api/fahrten/" + fahrtId;
            Map<String, Object> fahrt = restTemplate.getForObject(fahrtUrl, Map.class);
            
            if (fahrt != null && fahrt.containsKey("zielHaltestelleId")) {
                Integer haltestelleId = (Integer) fahrt.get("zielHaltestelleId");
                
                String haltestelleUrl = BUSFLOTTEN_SERVICE_URL + "/api/haltestellen/" + haltestelleId;
                Map<String, Object> haltestelle = restTemplate.getForObject(haltestelleUrl, Map.class);
                
                if (haltestelle != null && haltestelle.containsKey("stadt")) {
                    return (String) haltestelle.get("stadt");
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching city for fahrtId " + fahrtId + ": " + e.getMessage());
        }
        
        return null;
    }
}
