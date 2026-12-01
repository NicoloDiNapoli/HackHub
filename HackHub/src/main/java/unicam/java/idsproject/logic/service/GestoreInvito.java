package unicam.java.idsproject.logic.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import unicam.java.idsproject.model.repository.InvitoRepository;
import unicam.java.idsproject.model.repository.TeamRepository;
import unicam.java.idsproject.model.repository.UtenteRegistratoRepository;
import unicam.java.idsproject.model.entita.Invito;
import unicam.java.idsproject.model.entita.Team;
import unicam.java.idsproject.model.entita.UtenteRegistrato;

import java.util.List;

@Service
public class GestoreInvito {
    @Autowired
    private UtenteRegistratoRepository utenteRegistratoRepository;
    @Autowired
    private InvitoRepository invitoRepository;
    @Autowired
    private TeamRepository teamRepository;

    public List<Invito> visualizzaInviti(Long idUtenteRegistrato){
        return invitoRepository.cercaInviti(idUtenteRegistrato);
    }

    public String gestisciInvito(Long idInvito, Long idUtenteRegistrato, boolean scelta){
        Invito invito = invitoRepository.cercaInvito(idInvito);
        if(invito == null)
            throw new IllegalArgumentException("Invito non trovato");

        UtenteRegistrato utente = utenteRegistratoRepository.cercaUtenteId(idUtenteRegistrato);

        if(!scelta) {
            invitoRepository.delete(invito);
            return "Invito rifiutato";
        }

        if(!utente.getInviti().contains(invito))
            throw new IllegalArgumentException("Errore, noon puoi gestire questo invito");

        if(utente.getTeam() != null)
            throw new IllegalArgumentException("Errore, l'utente appartiene ad un team");

//        utente.setTeam(invito.getTeam());
//        utenteRegistratoRepository.save(utente);
//        invitoRepository.delete(invito);
        utente.getInviti().remove(invito);
        utente.setTeam(invito.getTeam());
        utenteRegistratoRepository.save(utente);
        return "Invito accettato";
    }

    public String invitaUtente(String nomeUtente, Long idTeam){
        Team team = teamRepository.cercaTeamById(idTeam);
        if(team == null)
            throw new NullPointerException("Errore, team inesistente");

        UtenteRegistrato utente = utenteRegistratoRepository.cercaUtenteByNome(nomeUtente);

        if(utente == null)
            throw new IllegalArgumentException("Errore, utente non trovato");

        if(utente.getTeam() != null)
            throw new IllegalArgumentException("Errore, l'utente appartiene ad un team");

        team.getInviti().forEach(invito -> {
            if(invito.getInvitato().equals(utente))
                throw new IllegalArgumentException("Errore, utente già invitato nel team");
        });

        Invito invito = new Invito(team, utente);
        invitoRepository.save(invito);

        return "Invito inviato con successo";
    }

}
