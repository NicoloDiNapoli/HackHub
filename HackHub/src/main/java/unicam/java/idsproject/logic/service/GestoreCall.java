package unicam.java.idsproject.logic.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import unicam.java.idsproject.controller.DTO.request.InviaRichiestSupportoRequest;
import unicam.java.idsproject.controller.DTO.request.ProponiCallRequest;
import unicam.java.idsproject.designPattern.adapter.CalendarService;
import unicam.java.idsproject.logic.service.interfacce.IGestoreCall;
import unicam.java.idsproject.model.entita.*;
import unicam.java.idsproject.model.enumerazione.StatoHackathon;
import unicam.java.idsproject.model.enumerazione.StatoRichiesta;
import unicam.java.idsproject.model.repository.*;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GestoreCall  implements IGestoreCall {
    @Autowired
    private CallRepository callRepository;
    @Autowired
    private RichiestaSupportoRepository richiestaSupportoRepository;
    @Autowired
    private HackathonRepository hackathonRepository;
    @Autowired
    private UtenteRegistratoRepository utenteRegistratoRepository;
    @Autowired
    private RegistrazioneRepository registrazioneRepository;
    @Autowired
    private CalendarService calendarService;
    private static final long DURATA_SLOT_MINUTI = 30;

    @Override
    public String gestisciCall(Long idCall, Long idUtente, boolean scelta){
        Call call = callRepository.cercaCallId(idCall);
        if(call == null)
            throw new NullPointerException("Errore, call non trovata");

        if(call.getRichiestaSupporto().getStato() != StatoRichiesta.CALL_PROPOSTA)
            throw new IllegalArgumentException("Errore, richiesta non proposta");

        RichiestaSupporto richiesta = call.getRichiestaSupporto();

        Team team = richiesta.getRegistrazione().getTeam();

        if (team.getMembri().stream().noneMatch(m -> m.getIdUtente().equals(idUtente)))
            throw new IllegalArgumentException("Errore, l'utente non appartiene al team");

        if(scelta){
            richiesta.setStato(StatoRichiesta.CALL_ACCETTATA);
            richiestaSupportoRepository.save(richiesta);
            return "Call accettata";
        }else{
            calendarService.liberaSlot(call.getMentore().getUtente().getNomeUtente(),call.getData());
            richiesta.setCall(null);
            callRepository.delete(call);
            richiesta.setStato(StatoRichiesta.IN_ATTESA);
            richiestaSupportoRepository.save(richiesta);
            return "Call rifiutata";
        }
    }

    @Override
    public String inviaRichiestaSupporto(Long idTeam, Long idHackathon, InviaRichiestSupportoRequest request){
        if(request.getDescrizione() == null || request.getDescrizione().isBlank())
            throw new IllegalArgumentException("Errore, descrizione non valida");

        Hackathon hackathon = hackathonRepository.cercaHackathonId(idHackathon);

        if(hackathon == null)
            throw new IllegalArgumentException("Errore, hackathon non trovato");

        if(hackathon.getStato() != StatoHackathon.IN_CORSO)
            throw new IllegalArgumentException("Errore, hackathon non in corso");

        Registrazione registrazione = registrazioneRepository.cercaTeamIscritto(idTeam, idHackathon);

        if(registrazione == null)
            throw new NullPointerException("Errore, team non iscritto");

        RichiestaSupporto richiestaSupporto = new RichiestaSupporto(request.getDescrizione(), LocalDateTime.now(), registrazione, StatoRichiesta.IN_ATTESA);
        richiestaSupportoRepository.save(richiestaSupporto);

        return "Richiesta creata con successo";
    }

    @Override
    public List<RichiestaSupporto> visualizzaRichieste(Long idMentore, Long idHackathon){
        Hackathon hackathon = hackathonRepository.cercaHackathonId(idHackathon);
        if(hackathon == null) throw new NullPointerException("Errore, hackathon non trovato");

        if(hackathon.getStato() != StatoHackathon.IN_CORSO)
            throw new IllegalArgumentException("Errore, hackathon non in corso");

        Mentore mentore = null;
        for (Mentore m : hackathon.getMentori()) {
            if (m.getUtente() != null && m.getUtente().getIdUtente().equals(idMentore)) {
                mentore = m;
                break;
            }
        }
        if (mentore == null) {
            throw new IllegalArgumentException("Errore, mentore non assegnato all'hackathon");
        }

        return richiestaSupportoRepository.cercaRichiesteInAttesa(idHackathon);
    }

    @Override
    @Transactional
    public String proponiCall(Long idRichiesta, Long idMentore, ProponiCallRequest request){
        RichiestaSupporto richiesta = richiestaSupportoRepository.cercaRichiesta(idRichiesta);
        if(richiesta == null) throw new NullPointerException("Errore, richiesta non trovata");
        if(richiesta.getStato() != StatoRichiesta.IN_ATTESA) throw new IllegalArgumentException("Errore, richiesta già gestita");

        Hackathon hackathon = richiesta.getRegistrazione().getHackathon();

        if(hackathon.getStato() != StatoHackathon.IN_CORSO)
            throw new IllegalArgumentException("Errore, hackathon non in corso");

        if(request.getData() == null )
            throw new IllegalArgumentException("Errore, la data non può essere null");

        if(request.getData().isBefore(hackathon.getDataInizio()) || request.getData().isAfter(hackathon.getDataFine()))
            throw new IllegalArgumentException("Errore, la data è fuori dal range dell'hackathon");

        //prendo il mentore dell'hackathon riferito all'utenteMentore
        Mentore mentore = hackathon.getMentori().stream()
                .filter(m -> m.getUtente().getIdUtente().equals(idMentore))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Errore, non sei un mentore"));

        // suponendo una call di 30min verifico se esiste già una call per quel mentore in quella fascia oraria
        if(callRepository.esisteCallInFascia(idMentore,
                request.getData().minusMinutes(DURATA_SLOT_MINUTI),
                request.getData().plusMinutes(DURATA_SLOT_MINUTI)))
            throw new IllegalArgumentException("Errore, slot già occupato");

        String link = calendarService.prenotaSlot(mentore.getUtente().getNomeUtente(),request.getData());

        Call call = new Call(request.getData(), link, richiesta, mentore);
        callRepository.save(call);

        richiesta.setCall(call);
        richiesta.setStato(StatoRichiesta.CALL_PROPOSTA);
        richiestaSupportoRepository.save(richiesta);

        return "Call proposta con successo";
    }

    @Override
    public List<Call> visualizzaCall(Long idTeam, Long idHackathon){
        Registrazione registrazione = registrazioneRepository.cercaTeamIscritto(idTeam, idHackathon);
        if(registrazione == null) throw new NullPointerException("Errore, team non iscritto");

        return callRepository.cercaCallProposte(idTeam, idHackathon);
    }

}
