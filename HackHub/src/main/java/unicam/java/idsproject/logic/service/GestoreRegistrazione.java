package unicam.java.idsproject.logic.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import unicam.java.idsproject.logic.service.interfacce.IGestoreRegistrazione;
import unicam.java.idsproject.model.repository.HackathonRepository;
import unicam.java.idsproject.model.repository.RegistrazioneRepository;
import unicam.java.idsproject.model.repository.TeamRepository;
import unicam.java.idsproject.model.entita.Hackathon;
import unicam.java.idsproject.model.entita.Registrazione;
import unicam.java.idsproject.model.enumerazione.StatoHackathon;
import unicam.java.idsproject.model.entita.Team;

import java.time.LocalDateTime;

@Service
public class GestoreRegistrazione implements IGestoreRegistrazione {
    @Autowired
    private TeamRepository teamRepository;
    @Autowired
    private HackathonRepository hackathonRepository;
    @Autowired
    private RegistrazioneRepository registrazioneRepository;


    @Override
    public String iscriviTeam(Long idHackathon, Long idTeam) {
        Hackathon hackathon = hackathonRepository.cercaHackathonId(idHackathon);
        if(hackathon == null)
            throw new NullPointerException("Errore, Hackathon non trovato");

        Team team = teamRepository.cercaTeamById(idTeam);
        if(team == null)
            throw new NullPointerException("Errore, Team non trovato");

        if(hackathon.getStato() != StatoHackathon.IN_ISCRIZIONE)
            throw new IllegalArgumentException("Errore, hackathon non in iscrizione");

        if(hackathon.getDimensioneTeamMax() < team.getMembri().size())
            throw new IllegalArgumentException("Errore, dimensione team non rispettata");

        boolean membroStaffNelTeam = team.getMembri().stream().anyMatch(membro -> {
            Long idUtente = membro.getIdUtente();
            if (idUtente == null) return false;

            boolean organizzatore = hackathon.getOrganizzatore() != null
                    && hackathon.getOrganizzatore().getUtente() != null
                    && idUtente.equals(hackathon.getOrganizzatore().getUtente().getIdUtente());
            boolean giudice = hackathon.getGiudice() != null
                    && hackathon.getGiudice().getUtente() != null
                    && idUtente.equals(hackathon.getGiudice().getUtente().getIdUtente());
            boolean mentore = hackathon.getMentori().stream()
                    .anyMatch(m -> m.getUtente() != null && idUtente.equals(m.getUtente().getIdUtente()));

            return organizzatore || giudice || mentore;
        });
        if (membroStaffNelTeam)
            throw new IllegalArgumentException("Errore, un membro dello staff non può iscriversi con un team al proprio hackathon");

        if(registrazioneRepository.cercaTeamIscritto(idTeam, idHackathon) != null)
            throw new IllegalArgumentException("Errore, team già iscritto");

        Registrazione registrazione = new Registrazione(LocalDateTime.now(), team, hackathon);
        registrazioneRepository.save(registrazione);

        return "Team iscritto con successo";
    }

}
