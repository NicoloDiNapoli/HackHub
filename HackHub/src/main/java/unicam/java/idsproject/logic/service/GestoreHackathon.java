package unicam.java.idsproject.logic.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import unicam.java.idsproject.controller.DTO.request.CreaHackathonRequest;
import unicam.java.idsproject.controller.DTO.request.InviaSegnalazioneRequest;
import unicam.java.idsproject.designPattern.adapter.PagamentoService;
import unicam.java.idsproject.designPattern.builder.HackathonBuilder;
import unicam.java.idsproject.logic.service.interfacce.IGestoreHackathon;
import unicam.java.idsproject.model.entita.*;
import unicam.java.idsproject.model.enumerazione.StatoHackathon;
import unicam.java.idsproject.model.repository.*;

import java.time.LocalDateTime;
import java.util.List;


@Service
public class GestoreHackathon implements IGestoreHackathon {
    @Autowired
    private UtenteRegistratoRepository utenteRegistratoRepository;
    @Autowired
    private HackathonRepository hackathonRepository;
    @Autowired
    private TeamRepository teamRepository;
    @Autowired
    private RegistrazioneRepository registrazioneRepository;
    @Autowired
    private SegnalazioneRepository segnalazioneRepository;
    @Autowired
    private PagamentoService pagamentoService;

    @Override
    public String creaHackathon(Long idOrganizzatore, CreaHackathonRequest request) {
        if(!controllaDati(idOrganizzatore, request))
            throw new IllegalArgumentException("Errore, dati non validi");

        UtenteRegistrato utenteOrganizzatore = utenteRegistratoRepository.cercaUtenteId(idOrganizzatore);
        if(utenteOrganizzatore == null) throw new IllegalArgumentException("Errore, organizzatore non trovato");

        UtenteRegistrato utenteGiudice = utenteRegistratoRepository.cercaUtenteByNome(request.getNomeGiudice());
        if(utenteGiudice == null) throw new IllegalArgumentException("Errore, giudice non trovato");

        List<UtenteRegistrato> utentiMentore = utenteRegistratoRepository.cercaUtentiByNomeUtente(request.getNomiMentori());
        if(utentiMentore.isEmpty()) throw new IllegalArgumentException("Errore, mentori non presenti");

        Hackathon hackathon = new HackathonBuilder()
                .setNome(request.getNome())
                .setRegolamento(request.getRegolamento())
                .setScadenzaIscrizioni(request.getScadenzaIscrizioni())
                .setDataInizio(request.getDataInizio())
                .setDataFine(request.getDataFine())
                .setLuogo(request.getLuogo())
                .setPremio(request.getPremio())
                .setStatoHackathon(StatoHackathon.IN_ISCRIZIONE)
                .setDimensioneTeamMax(request.getDimensioneTeamMax())
                .setGiudice(utenteGiudice)
                .setMentori(utentiMentore)
                .setOrganizzatore(utenteOrganizzatore)
                .build();

        hackathonRepository.save(hackathon);
        return "Hackathon creato con successo";
    }

    @Override
    public String proclamaVincitore(Long idOrganizzatore, Long idHackathon, Long idTeam){
        Hackathon hackathon = hackathonRepository.cercaHackathonId(idHackathon);
        if(hackathon == null)
            throw new NullPointerException("Errore, hackathon non trovato");

        if(!hackathon.getOrganizzatore().getUtente().getIdUtente().equals(idOrganizzatore))
            throw new IllegalArgumentException("Errore, l'utente non è l'organizzatore dell'hackathon");

        Registrazione registrazione = registrazioneRepository.cercaTeamIscritto(idTeam, idHackathon);
        if(registrazione == null)
            throw new NullPointerException("Errore, team non iscritto");

        if(hackathon.getStato() != StatoHackathon.IN_VALUTAZIONE)
            throw new IllegalArgumentException("Errore, hackathon non in valutazione");

        hackathon.setVincitore(registrazione);
        hackathon.setStato(StatoHackathon.CONCLUSO);

        hackathonRepository.save(hackathon);

        return "Vincitore proclamato con successo";
    }

    @Override
    @Transactional
    public String emettiPremio(Long idOrganizzatore, Long idHackathon){
        Hackathon hackathon = hackathonRepository.cercaHackathonId(idHackathon);
        if(hackathon == null)
            throw new IllegalArgumentException("Errore, hackathon non presente");

        if(!hackathon.getOrganizzatore().getUtente().getIdUtente().equals(idOrganizzatore))
            throw new IllegalArgumentException("Errore non sei un organizzatore");

        if(hackathon.isPremioErogato())
            throw new RuntimeException("Errore premio già erogato");

        if(hackathon.getStato() != StatoHackathon.CONCLUSO)
            throw new IllegalArgumentException("Errore, hackathon non concluso");

        if(!pagamentoService.emettiPagamento(hackathon.getPremio(), hackathon.getVincitore()))
            throw new RuntimeException("Errore pagamento non riuscito");

        hackathon.setPremioErogato(true);
        hackathonRepository.save(hackathon);
        return "Premio emesso";

    }

    private boolean controllaDati(Long idOrganizzatore, CreaHackathonRequest request) {
        if (idOrganizzatore == null)
            throw new IllegalArgumentException("l'organizzatore non può essere null");
        if (request.getRegolamento() == null || request.getRegolamento().isBlank())
            throw new IllegalArgumentException("il regolamento non può essere null o vuoto");
        if (request.getScadenzaIscrizioni() == null)
            throw new IllegalArgumentException("scadenzaIscrizioni non può essere null");
        if (request.getDataInizio() == null)
            throw new IllegalArgumentException("dataInizio non può essere null");
        if (request.getDataFine() == null)
            throw new IllegalArgumentException("dataFine non può essere null");
        if (request.getLuogo() == null || request.getLuogo().isBlank())
            throw new IllegalArgumentException("il luogo non può essere null o vuoto");
        if (request.getNomeGiudice() == null)
            throw new IllegalArgumentException("il giudice non può essere null");
        if (request.getPremio() < 0) {
            throw new IllegalStateException("Il premio non può essere negativo.");
        }
        if (request.getDimensioneTeamMax() <= 0) {
            throw new IllegalStateException("La dimensione massima del team deve essere almeno 1.");
        }
        if (!request.getScadenzaIscrizioni().isBefore(request.getDataInizio())) {
            throw new IllegalStateException("La scadenza delle iscrizioni deve essere precedente alla data di inizio.");
        }

        if (!request.getDataInizio().isBefore(request.getDataFine())) {
            throw new IllegalStateException("La data di inizio deve essere precedente alla data di fine.");
        }

        if (request.getNomiMentori() != null) {
            for (String utenteMentore : request.getNomiMentori()) {
                if (utenteMentore == null) {
                    throw new IllegalStateException("La lista dei mentori non può contenere elementi null.");
                }
                if (utenteMentore.equals(request.getNomeGiudice())) {
                    throw new IllegalStateException("Il giudice non può ricoprire anche il ruolo di mentore.");
                }
            }
            long mentoriUnici = request.getNomiMentori().stream().distinct().count();
            if (mentoriUnici != request.getNomiMentori().size()) {
                throw new IllegalStateException("La lista dei mentori contiene utenti duplicati.");
            }
        }
        if (request.getNome() == null || request.getNome().isBlank())
            throw new IllegalArgumentException("il nome non può essere null o vuoto");
        return true;
    }

    @Override
    public List<Hackathon> visualizzaHackathon(){
        return hackathonRepository.findAll();
    }

    @Override
    public List<SegnalazioneViolazione> visualizzaSegnalazioni(Long idOrganizzatore, Long idHackathon) {
        Hackathon hackathon = hackathonRepository.cercaHackathonId(idHackathon);
        if(hackathon == null)
            throw new IllegalArgumentException("Errore hackathon non trovato");
        if (hackathon.getOrganizzatore() == null
                || !hackathon.getOrganizzatore().getUtente().getIdUtente().equals(idOrganizzatore)) {
            throw new IllegalArgumentException("L'utente non è l'organizzatore dell'hackathon");
        }
        return segnalazioneRepository.cercaSegnalazioniByHackathonId(idHackathon);
    }

    @Override
    public String inviaSegnalazione(Long idMentore, Long idHackathon, InviaSegnalazioneRequest request){

        if(request.getDescrizione() == null || request.getDescrizione().isBlank())
            throw new IllegalArgumentException("Errore, la descrizione non può essere vuota");

        Hackathon hackathon = hackathonRepository.cercaHackathonId(idHackathon);
        if(hackathon == null)
            throw new IllegalArgumentException("Errore hackathon non trovato");
        if(hackathon.getStato() != StatoHackathon.IN_CORSO)
            throw new IllegalArgumentException("Errore hackathon non in corso");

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

        for (Registrazione registrazione : hackathon.getRegistrazioni()) {
            if (registrazione.getTeam() != null && registrazione.getTeam().getNome().equals(request.getNomeTeam())) {
                SegnalazioneViolazione segnalazione = new SegnalazioneViolazione();
                segnalazione.setDescrizione(request.getDescrizione());
                segnalazione.setDataInvio(LocalDateTime.now());
                segnalazione.setRegistrazione(registrazione);
                segnalazione.setMentore(mentore);
                segnalazioneRepository.save(segnalazione);
                return "Segnalazione inviata con successo";
            }
        }

        throw new IllegalArgumentException("Registrazione non trovata");

    }

    @Override
    public String aggiungiMentore(Long idOrganizzatore, Long idHackathon, String nomeUtente){

        Hackathon hackathon = hackathonRepository.cercaHackathonId(idHackathon);
        if (hackathon == null) {
            throw new IllegalArgumentException("Errore, hackathon non trovato");
        }
        if (!hackathon.getOrganizzatore().getUtente().getIdUtente().equals(idOrganizzatore)) {
            throw new IllegalArgumentException("Errore, non sei l'organizzatore");
        }
        if (hackathon.getStato() == StatoHackathon.CONCLUSO) {
            throw new IllegalArgumentException("Errore, hackathon concluso");
        }

        UtenteRegistrato utente = utenteRegistratoRepository.cercaUtenteByNome(nomeUtente);
        if (utente == null) {
            throw new IllegalArgumentException("Errore, utente non trovato");
        }

        if (hackathon.getMentori().stream()
                .anyMatch(m -> m.getUtente().getNomeUtente().equals(nomeUtente))) {
            throw new IllegalArgumentException("Errore, mentore già assegnato all'hackathon");
        }

        if(hackathon.getGiudice().getUtente().getNomeUtente().equals(nomeUtente)){
            throw new IllegalArgumentException("Errore, utente già presente come giudice");
        }

        if(hackathon.getOrganizzatore().getUtente().getNomeUtente().equals(nomeUtente)){
            throw new IllegalArgumentException("Errore, utente già presente come organizzatore");
        }

        Mentore mentore = new Mentore(utente, hackathon);
        hackathon.getMentori().add(mentore);
        hackathonRepository.save(hackathon);

        return "Mentore aggiunto con successo";
    }

    @Override
    public void aggiornaStatoHackathon(LocalDateTime dataAttuale){
        List<Hackathon> hackathons = hackathonRepository.cercaHackathonNonConclusi();

        for (Hackathon hackathon : hackathons) {
            if (dataAttuale.isAfter(hackathon.getDataInizio())
                    && dataAttuale.isBefore(hackathon.getDataFine())) {
                if (hackathon.getStato() != StatoHackathon.IN_CORSO) {
                    hackathon.setStato(StatoHackathon.IN_CORSO);
                }
            } else if (dataAttuale.isAfter(hackathon.getScadenzaIscrizioni())
                    && dataAttuale.isBefore(hackathon.getDataInizio())) {
                if (hackathon.getStato() != StatoHackathon.IN_ATTESA) {
                    hackathon.setStato(StatoHackathon.IN_ATTESA);
                }
            } else if (dataAttuale.isAfter(hackathon.getDataFine())) {
                if (hackathon.getStato() != StatoHackathon.IN_VALUTAZIONE) {
                    hackathon.setStato(StatoHackathon.IN_VALUTAZIONE);
                }
            }
        }
        hackathonRepository.saveAll(hackathons);
    }
}




