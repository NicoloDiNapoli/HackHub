package unicam.java.idsproject.logic.service;

import lombok.Data;
import unicam.java.idsproject.controller.DTO.request.InviaSottomissioneRequest;
import unicam.java.idsproject.model.enumerazione.StatoHackathon;
import unicam.java.idsproject.model.repository.HackathonRepository;
import unicam.java.idsproject.model.repository.RegistrazioneRepository;
import unicam.java.idsproject.model.repository.SottomissioneRepository;
import unicam.java.idsproject.model.repository.TeamRepository;
import unicam.java.idsproject.model.entita.Hackathon;
import unicam.java.idsproject.model.entita.Registrazione;
import unicam.java.idsproject.model.entita.Sottomissione;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class GestoreSottomissione {

    private HackathonRepository hackathonRepository;
    private RegistrazioneRepository registrazioneRepository;
    private SottomissioneRepository sottomissioneRepository;

    public String inviaSottomissione(Long idTeam, Long idHackathon, InviaSottomissioneRequest request){
        if(request.getFile() == null || request.getFile().isBlank())
            throw new IllegalArgumentException("Errore, file inesistente");

        Hackathon hackathon = hackathonRepository.cercaHackathonId(idHackathon);

        if (hackathon == null )
            throw new IllegalArgumentException("Errore, scadenza superata");

        if(hackathon.getStato() != StatoHackathon.IN_CORSO)
            throw new IllegalArgumentException("Errore, hackathon non in corso");

        Registrazione registrazione = registrazioneRepository.cercaTeamIscritto(idTeam, idHackathon);
        if(registrazione == null)
            throw new NullPointerException("Errore, team non iscritto all'hackathon");

        if(registrazione.getSottomissione() == null){
            Sottomissione sottomissione = new Sottomissione(request.getFile(), request.getTitolo());
            sottomissioneRepository.save(sottomissione);

            registrazione.setSottomissione(sottomissione);
            registrazioneRepository.save(registrazione);
        }else{
            Sottomissione vecchiaSottomissione = registrazione.getSottomissione();

            vecchiaSottomissione.setFile(request.getFile());
            vecchiaSottomissione.setTitolo(request.getTitolo());

            sottomissioneRepository.save(vecchiaSottomissione);
        }

        return "Sottomissione inviata con successo";
    }


    public List<Sottomissione> visualizzaSottomissioni(Long idUtenteRegistrato){
        List<Hackathon> hackathonList = hackathonRepository.cercaHackathonByIdUtenteStaff(idUtenteRegistrato);
        if(hackathonList.isEmpty())
            throw new NullPointerException("Errore, nessun hackathon trovato");

        List<Sottomissione> sottomissioni = new ArrayList<>();
        hackathonList.forEach(hackathon -> {
            hackathon.getRegistrazioni().forEach(registrazione -> {
                if(registrazione.getSottomissione() != null)
                    sottomissioni.add(registrazione.getSottomissione());
            });
        });

        return sottomissioni;
    }

}
