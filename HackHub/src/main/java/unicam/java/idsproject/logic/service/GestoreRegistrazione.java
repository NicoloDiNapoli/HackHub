package unicam.java.idsproject.logic.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import unicam.java.idsproject.model.repository.HackathonRepository;
import unicam.java.idsproject.model.repository.RegistrazioneRepository;
import unicam.java.idsproject.model.repository.TeamRepository;
import unicam.java.idsproject.model.entita.Hackathon;
import unicam.java.idsproject.model.entita.Registrazione;
import unicam.java.idsproject.model.enumerazione.StatoHackathon;
import unicam.java.idsproject.model.entita.Team;

import java.time.LocalDateTime;

@Service
public class GestoreRegistrazione {
    @Autowired
    private TeamRepository teamRepository;
    @Autowired
    private HackathonRepository hackathonRepository;
    @Autowired
    private RegistrazioneRepository registrazioneRepository;


    public String iscriviTeam(Long idHackathon, Long idTeam) {
        Hackathon hackathon = hackathonRepository.cercaHackathonId(idHackathon);
        if(hackathon == null)
            throw new NullPointerException("Errore, Hackathon non trovato");

        Team team = teamRepository.cercaTeamById(idTeam);
        if(team == null)
            throw new NullPointerException("Errore, Team non trovato");

        if(hackathon.getStato() != StatoHackathon.IN_ISCRIZIONE || hackathon.getDimensioneTeamMax() < team.getMembri().size())
            throw new IllegalArgumentException("Errore, vincoli non rispettati");

        if(registrazioneRepository.cercaTeamIscritto(idTeam, idHackathon) != null)
            throw new IllegalArgumentException("Errore, team già iscritto");

        Registrazione registrazione = new Registrazione(LocalDateTime.now(), team, hackathon);
        registrazioneRepository.save(registrazione);

        return "Team iscritto cobn successo";
    }

}
