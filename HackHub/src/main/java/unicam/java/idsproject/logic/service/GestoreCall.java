package unicam.java.idsproject.logic.service;

import lombok.Data;
import unicam.java.idsproject.controller.DTO.request.InviaRichiestSupportoRequest;
import unicam.java.idsproject.controller.DTO.request.ProponiCallRequest;
import unicam.java.idsproject.designPattern.adapter.CalendarService;
import unicam.java.idsproject.model.entita.*;
import unicam.java.idsproject.model.enumerazione.StatoHackathon;
import unicam.java.idsproject.model.enumerazione.StatoRichiesta;
import unicam.java.idsproject.model.repository.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class GestoreCall {
    private CallRepository callRepository;
    private RichiestaSupportoRepository richiestaSupportoRepository;
    private HackathonRepository hackathonRepository;
    private UtenteRegistratoRepository utenteRegistratoRepository;
    private RegistrazioneRepository registrazioneRepository;
    private CalendarService calendarService;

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
            calendarService.liberaSlot(call.getData());
            richiesta.setCall(null);
            richiesta.setStato(StatoRichiesta.IN_ATTESA);
            richiestaSupportoRepository.save(richiesta);
            callRepository.delete(call);
            richiesta.setStato(StatoRichiesta.IN_ATTESA);
            richiestaSupportoRepository.save(richiesta);
            return "Call rifiutata";
        }
    }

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

    public List<RichiestaSupporto> visualizzaRichieste(Long idMentore, Long idHackathon){
        Hackathon hackathon = hackathonRepository.cercaHackathonId(idHackathon);
        if(hackathon == null) throw new NullPointerException("Errore, hackathon non trovato");

        if(hackathon.getStato() != StatoHackathon.IN_CORSO)
            throw new IllegalArgumentException("Errore, hackathon non in corso");

        //Controllo che nei mentori dell'hackathon non c'è l'idMentore, in caso lancio un errore
        hackathon.getMentori().forEach(mentore -> {
            if(!mentore.getUtente().getIdUtente().equals(idMentore))
                throw new IllegalArgumentException("Errore, non sei un mentore");
        });

        return richiestaSupportoRepository.cercaRichiesteInAttesa(idHackathon);
    }

    //TODO Aggiungere @Transactional
    public String proponiCall(Long idRichiesta, Long idMentore, ProponiCallRequest request){
        RichiestaSupporto richiesta = richiestaSupportoRepository.cercaRichiesta(idRichiesta);
        if(richiesta == null) throw new NullPointerException("Errore, richiesta non trovata");

        Hackathon hackathon = richiesta.getRegistrazione().getHackathon();

        if(hackathon.getStato() != StatoHackathon.IN_CORSO)
            throw new IllegalArgumentException("Errore, hackathon non in corso");

        if(request.getData().isBefore(hackathon.getDataInizio()) || request.getData().isAfter(hackathon.getDataFine()))
            throw new IllegalArgumentException("Errore, data non valida");

        //prendo il mentore dell'hackathon riferito all'utenteMentore
        Mentore mentore = hackathon.getMentori().stream()
                .filter(m -> m.getUtente().getIdUtente().equals(idMentore))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Errore, non sei un mentore"));

        if(!calendarService.verificaDisponibilita(request.getData()))
            throw new IllegalArgumentException("Errore, slot già occupato");

        String link = calendarService.prenotaSlot(request.getData());

        Call call = new Call(request.getData(), link, richiesta, mentore);
        callRepository.save(call);

        richiesta.setCall(call);
        richiesta.setStato(StatoRichiesta.CALL_PROPOSTA);
        richiestaSupportoRepository.save(richiesta);

        return "Call proposta con successo";
    }

    public List<Call> visualizzaCall(Long idTeam, Long idHackathon){
        Registrazione registrazione = registrazioneRepository.cercaTeamIscritto(idTeam, idHackathon);
        if(registrazione == null) throw new NullPointerException("Errore, team non iscritto");

        return callRepository.cercaCallProposte(idTeam, idHackathon);
    }

}
