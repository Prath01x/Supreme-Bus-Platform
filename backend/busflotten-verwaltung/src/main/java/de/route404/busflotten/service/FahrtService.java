package de.route404.busflotten.service;

import de.route404.busflotten.api.dto.FahrtDtoOut;
import de.route404.busflotten.model.FahrtDBAccess;
import de.route404.busflotten.model.entities.Fahrt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FahrtService {

    private final FahrtDBAccess fahrtDBAccess;

    public FahrtService(FahrtDBAccess fahrtDBAccess) {
        this.fahrtDBAccess = fahrtDBAccess;
    }

    @Transactional(readOnly = true)
    public FahrtDtoOut getFahrtDtoById(int id) {
        Fahrt fahrt = fahrtDBAccess.getById(id);
        if (fahrt == null) {
            return null;
        }
        return new FahrtDtoOut(fahrt);
    }

    @Transactional(readOnly = true)
    public List<FahrtDtoOut> getAllFahrten() {
        return fahrtDBAccess.getAll().stream()
                .map(FahrtDtoOut::new)
                .collect(Collectors.toList());
    }
}