package unicam.java.idsproject.logic.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import unicam.java.idsproject.controller.DTO.request.ValutaSottomissioneRequest;
import unicam.java.idsproject.logic.service.interfacce.IGestoreValutazione;
import unicam.java.idsproject.model.repository.HackathonRepository;
import unicam.java.idsproject.model.repository.SottomissioneRepository;
import unicam.java.idsproject.model.entita.Hackathon;
import unicam.java.idsproject.model.entita.Sottomissione;
import unicam.java.idsproject.model.enumerazione.StatoHackathon;
import unicam.java.idsproject.model.entita.Valutazione;

@Service
public class GestoreValutazione implements IGestoreValutazione {
    @Autowired
    private SottomissioneRepository sottomissioneRepository;
    @Autowired
    private HackathonRepository hackathonRepository;

    @Override
    public String valutaSottomissione(Long idHackathon, Long idTeam, Long idGiudice, ValutaSottomissioneRequest request) {
        if(request.getVoto() < 0 || request.getVoto() > 10)
            throw new IllegalArgumentException("Errore, voto fuori intervallo (0 - 10)");

        Hackathon hackathon = hackathonRepository.cercaHackathonId(idHackathon);
        if(hackathon == null)
            throw new NullPointerException("Errore, non trovato");
        if(hackathon.getStato() != StatoHackathon.IN_VALUTAZIONE)
            throw new IllegalArgumentException("Errore, non in fase di valutazione");
        if(!hackathon.getGiudice().getUtente().getIdUtente().equals(idGiudice))
            throw new IllegalArgumentException("Errore, giudice non assegnato all'Hackathon");

        Sottomissione sottomissione = sottomissioneRepository.cercaSottomissione(idHackathon, idTeam);
        if(sottomissione == null)
            throw new NullPointerException("Errore, sottomissione non trovata");

        Valutazione valutazione = new Valutazione(request.getGiudizio(), request.getVoto(), hackathon.getGiudice());
        sottomissione.setValutazione(valutazione);
        sottomissioneRepository.save(sottomissione);
        return "Valutazione inserita con successo";
    }
}