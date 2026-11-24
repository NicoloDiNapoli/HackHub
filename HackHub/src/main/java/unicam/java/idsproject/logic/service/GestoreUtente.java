package unicam.java.idsproject.logic.service;

import lombok.Data;
import unicam.java.idsproject.controller.DTO.request.AccessoRequest;
import unicam.java.idsproject.controller.DTO.request.RegistrazioneRequest;
import unicam.java.idsproject.model.entita.UtenteRegistrato;
import unicam.java.idsproject.model.repository.UtenteRegistratoRepository;

@Data
public class GestoreUtente {

    private UtenteRegistratoRepository utenteRegistratoRepository;

    public String accedi(AccessoRequest request) {
        if (request.getNomeUtente().isBlank() || request.getPassword().isBlank())
            throw new IllegalArgumentException("Errore, campi mancanti");

        UtenteRegistrato utente = utenteRegistratoRepository.cercaUtenteByNome(request.getNomeUtente());
        if (utente == null){
            throw new IllegalArgumentException("Errore, utente non trovato");
        }else{
            //TODO gestire password encoded quando portiamo il prgetto su spring usando la libreria security di spring
            /* vedi esempio sotto:
            PasswordEncoder encoder = new BCryptPasswordEncoder();
            String hash = encoder.encode("miaPassword");
            boolean ok = encoder.matches("miaPassword", hash);
            * */
            if(!request.getPassword().equals(utente.getPassword()))
                throw new IllegalArgumentException("Errore, utente o password errati");
            else return "Accesso effettuato con successo";
        }
    }

    public String registrati(RegistrazioneRequest request){
        if(request.getEmail() == null || request.getEmail().isBlank())
            throw new IllegalArgumentException("Errore, email non valida");

        if(request.getPassword() == null || request.getPassword().isBlank())
            throw new IllegalArgumentException("Errore, password non valida");

        UtenteRegistrato utente = utenteRegistratoRepository.cercaUtenteByNome(request.getNomeUtente());
        if(utente != null)
            throw new IllegalArgumentException("Errore nome utente Già in uso");

        utente = utenteRegistratoRepository.cercaUtenteByEmail(request.getEmail());
        if(utente != null)
            throw new IllegalArgumentException("Errore email già in uso");

        //TODO gestire password encoded quando portiamo il prgetto su spring usando la libreria security di spring
        String password = request.getPassword();
        utente = new UtenteRegistrato(request.getNomeUtente(), request.getNome(), request.getCognome(), request.getEmail(), password);
        utenteRegistratoRepository.save(utente);
        return "Utente creato";
    }
}
