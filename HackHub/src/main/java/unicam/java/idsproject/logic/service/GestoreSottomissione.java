package unicam.java.idsproject.logic.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import unicam.java.idsproject.controller.DTO.request.InviaSottomissioneRequest;
import unicam.java.idsproject.logic.service.interfacce.IGestoreSottomissione;
import unicam.java.idsproject.model.enumerazione.StatoHackathon;
import unicam.java.idsproject.model.repository.HackathonRepository;
import unicam.java.idsproject.model.repository.RegistrazioneRepository;
import unicam.java.idsproject.model.repository.SottomissioneRepository;
import unicam.java.idsproject.model.entita.Hackathon;
import unicam.java.idsproject.model.entita.Registrazione;
import unicam.java.idsproject.model.entita.Sottomissione;
import java.util.ArrayList;
import java.util.List;

@Service
public class GestoreSottomissione implements IGestoreSottomissione {
    @Autowired
    private HackathonRepository hackathonRepository;
    @Autowired
    private RegistrazioneRepository registrazioneRepository;
    @Autowired
    private SottomissioneRepository sottomissioneRepository;

    @Override
    public String inviaSottomissione(Long idTeam, Long idHackathon, InviaSottomissioneRequest request){
        if(request.getLinkGit() == null || request.getLinkGit().isBlank())
            throw new IllegalArgumentException("Errore, linkGit inesistente");

        Hackathon hackathon = hackathonRepository.cercaHackathonId(idHackathon);

        if (hackathon == null )
            throw new IllegalArgumentException("Errore, hackathon inesistente");

        if(hackathon.getStato() != StatoHackathon.IN_CORSO)
            throw new IllegalArgumentException("Errore, hackathon non in corso");

        Registrazione registrazione = registrazioneRepository.cercaTeamIscritto(idTeam, idHackathon);
        if(registrazione == null)
            throw new NullPointerException("Errore, team non iscritto all'hackathon");

        if(registrazione.getSottomissione() == null){
            Sottomissione sottomissione = new Sottomissione(request.getLinkGit(), request.getTitolo());
            sottomissione.setRegistrazione(registrazione);
            sottomissioneRepository.save(sottomissione);

            registrazione.setSottomissione(sottomissione);
            registrazioneRepository.save(registrazione);
        }else{
            Sottomissione vecchiaSottomissione = registrazione.getSottomissione();

            vecchiaSottomissione.setLinkGit(request.getLinkGit());
            vecchiaSottomissione.setTitolo(request.getTitolo());

            sottomissioneRepository.save(vecchiaSottomissione);
        }

        return "Sottomissione inviata con successo";
    }

    @Override
    public List<Sottomissione> visualizzaSottomissioni(Long idUtente){
        List<Hackathon> hackathonList = hackathonRepository.cercaHackathonByIdUtenteStaff(idUtente);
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
