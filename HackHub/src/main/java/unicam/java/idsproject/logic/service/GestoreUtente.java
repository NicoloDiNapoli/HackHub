package unicam.java.idsproject.logic.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import unicam.java.idsproject.controller.DTO.request.AccessoRequest;
import unicam.java.idsproject.controller.DTO.request.RegistrazioneRequest;
import unicam.java.idsproject.logic.service.interfacce.IGestoreUtente;
import unicam.java.idsproject.model.entita.UtenteRegistrato;
import unicam.java.idsproject.model.repository.UtenteRegistratoRepository;

@Service
public class GestoreUtente implements IGestoreUtente {

    @Autowired
    private UtenteRegistratoRepository utenteRegistratoRepository;

    @Override
    public String accedi(AccessoRequest request) {
        if (request.getNomeUtente().isBlank() || request.getPassword().isBlank())
            throw new IllegalArgumentException("Errore, campi mancanti");

        UtenteRegistrato utente = utenteRegistratoRepository.cercaUtenteByNome(request.getNomeUtente());
        if (utente == null){
            throw new IllegalArgumentException("Errore, utente non trovato");
        }else{

            PasswordEncoder encoder = new BCryptPasswordEncoder();
            if (!encoder.matches(request.getPassword(), utente.getPassword())) {
                throw new IllegalArgumentException("Errore, utente o password errati");
            }

            else return "Accesso effettuato con successo";
        }
    }

    @Override
    public String registrati(RegistrazioneRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank())
            throw new IllegalArgumentException("Errore, email non valida");

        if (request.getPassword() == null || request.getPassword().isBlank())
            throw new IllegalArgumentException("Errore, password non valida");

        UtenteRegistrato utente = utenteRegistratoRepository.cercaUtenteByNome(request.getNomeUtente());
        if (utente != null)
            throw new IllegalArgumentException("Errore nome utente già in uso");

        utente = utenteRegistratoRepository.cercaUtenteByEmail(request.getEmail());
        if (utente != null)
            throw new IllegalArgumentException("Errore email già in uso");

        PasswordEncoder encoder = new BCryptPasswordEncoder();
        String passwordCodificata = encoder.encode(request.getPassword());
        utente = new UtenteRegistrato(
                request.getNomeUtente(),
                request.getNome(),
                request.getCognome(),
                request.getEmail(),
                passwordCodificata
        );
        utenteRegistratoRepository.save(utente);
        return "Utente creato con id: " + utente.getIdUtente();
    }
}
