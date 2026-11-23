package unicam.java.idsproject.logic.service;

import lombok.Data;
import unicam.java.idsproject.controller.DTO.request.AccessoRequest;
import unicam.java.idsproject.controller.DTO.request.RegistrazioneRequest;
import unicam.java.idsproject.model.repository.UtenteRegistratoRepository;

@Data
public class GestoreUtente {

    private UtenteRegistratoRepository utenteRegistratoRepository;

    public String accedi(AccessoRequest request){ //TODO DA IMPLEMENTARE
        return null;
    }

    public String registrati(RegistrazioneRequest request){ //TODO DA IMPLEMENTARE
        return null;
    }
}
