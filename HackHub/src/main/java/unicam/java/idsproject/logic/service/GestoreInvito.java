package unicam.java.idsproject.logic.service;



import lombok.Data;
import unicam.java.idsproject.model.repository.InvitoRepository;
import unicam.java.idsproject.model.repository.TeamRepository;
import unicam.java.idsproject.model.repository.UtenteRegistratoRepository;
import unicam.java.idsproject.model.entita.Invito;
import unicam.java.idsproject.model.entita.Team;
import unicam.java.idsproject.model.entita.UtenteRegistrato;

import java.util.List;

@Data
public class GestoreInvito {
    private UtenteRegistratoRepository utenteRegistratoRepository;
    private InvitoRepository invitoRepository;
    private TeamRepository teamRepository;

    //TODO DA CONTROLLARE
    public List<Invito> visualizzaInviti(Long idUtenteRegistrato){
        List<Invito> inviti = invitoRepository.cercaInviti(idUtenteRegistrato);

        if(inviti == null)
            return null;

        return inviti;
    }

    //TODO DA CONTROLLARE
    public String gestisciInvito(Long idInvito, Long idUtenteRegistrato, boolean scelta){

        Invito invito = invitoRepository.findById(idInvito).orElse(null); //TODO DA CORREGGERE
        if(invito == null)
            throw new IllegalArgumentException("Invito non trovato");

        if(!scelta) {
            invitoRepository.delete(invito);
            return "Invito rifiutato";
        }

        UtenteRegistrato utente = utenteRegistratoRepository.cercaUtenteId(idUtenteRegistrato);
        if(utente.getTeam() != null)
            throw new IllegalArgumentException("Errore, l'utente appartiene ad un team");

        utente.setTeam(invito.getTeam());
        utenteRegistratoRepository.save(utente);
        invitoRepository.delete(invito);

        return "Invito accettato";
    }

    //TODO DA CONTROLLARE
    public String invitaUtente(String nomeUtente, Long idTeam){
        UtenteRegistrato utente = utenteRegistratoRepository.cercaUtenteByNome(nomeUtente);
        Team team = teamRepository.findById(idTeam).orElse(null); //TODO DA CORREGGERE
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
