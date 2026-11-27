package unicam.java.idsproject.logic.service;

import lombok.Data;
import unicam.java.idsproject.controller.DTO.request.CreaHackathonRequest;
import unicam.java.idsproject.controller.DTO.request.InviaSegnalazioneRequest;
import unicam.java.idsproject.designPattern.adapter.PagamentoService;
import unicam.java.idsproject.designPattern.builder.HackathonBuilder;
import unicam.java.idsproject.model.entita.Hackathon;
import unicam.java.idsproject.model.entita.Registrazione;
import unicam.java.idsproject.model.entita.UtenteRegistrato;
import unicam.java.idsproject.model.enumerazione.StatoHackathon;
import unicam.java.idsproject.model.repository.HackathonRepository;
import unicam.java.idsproject.model.repository.RegistrazioneRepository;
import unicam.java.idsproject.model.repository.TeamRepository;
import unicam.java.idsproject.model.repository.UtenteRegistratoRepository;

import java.util.List;
import java.util.Objects;

@Data
public class GestoreHackathon {
    private UtenteRegistratoRepository utenteRegistratoRepository;
    private HackathonRepository hackathonRepository;
    private TeamRepository teamRepository;
    private RegistrazioneRepository registrazioneRepository;
    private PagamentoService pagamentoService;


    public String creaHackathon(Long idOrganizzatore, CreaHackathonRequest request) {
        if(!controllaDati(idOrganizzatore, request))
            throw new IllegalArgumentException("Errore, dati non validi");

        UtenteRegistrato utenteOrganizzatore = utenteRegistratoRepository.cercaUtenteId(idOrganizzatore);
        if(utenteOrganizzatore == null) throw new IllegalArgumentException("Errore, organizzatore non trovato");

        UtenteRegistrato utenteGiudice = utenteRegistratoRepository.cercaUtenteByNome(request.getNomeGiudice());
        if(utenteGiudice == null) throw new IllegalArgumentException("Errore, giudice non trovato");

        List<UtenteRegistrato> utentiMentore = utenteRegistratoRepository.cercaUtentiByNome(request.getNomiMentori());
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

    //TODO rendere @Transactional dopo aver portato il progetto su springboot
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

        if(pagamentoService.emettiPagamento(hackathon.getPremio(), hackathon.getVincitore()))
            throw new RuntimeException("Errore pagamento non riuscito");

        hackathon.setPremioErogato(true);
        hackathonRepository.save(hackathon);
        return "Premio emesso";

    }

    private boolean controllaDati(Long idOrganizzatore, CreaHackathonRequest request) {
        if (idOrganizzatore == null)
            throw new IllegalArgumentException("Null organizzatore");
        if (request.getRegolamento() == null || request.getRegolamento().isBlank())
            throw new IllegalArgumentException("Null o vuoto regolamento");
        if (request.getScadenzaIscrizioni() == null)
            throw new IllegalArgumentException("Null scadenzaIscrizioni");
        if (request.getDataInizio() == null)
            throw new IllegalArgumentException("Null dataInizio");
        if (request.getDataFine() == null)
            throw new IllegalArgumentException("Null dataFine");
        if (request.getLuogo() == null || request.getLuogo().isBlank())
            throw new IllegalArgumentException("Null o vuoto luogo");
        if (request.getNomeGiudice() == null)
            throw new IllegalArgumentException("Null giudice");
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
            throw new IllegalArgumentException("Null o vuoto nome");
        return true;
    }

    private List<Hackathon> visualizzaHackathon(){
        return hackathonRepository.findAll();
    }

    private String inviaSegnalazione(Long idMentore, Long idHackathon, InviaSegnalazioneRequest request){



        return "Team non registrato all'hackathon";
    }
}




