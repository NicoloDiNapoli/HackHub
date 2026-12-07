package unicam.java.idsproject.logic.service.interfacce;

import unicam.java.idsproject.controller.DTO.request.CreaHackathonRequest;
import unicam.java.idsproject.controller.DTO.request.InviaSegnalazioneRequest;
import unicam.java.idsproject.model.entita.Hackathon;
import unicam.java.idsproject.model.entita.SegnalazioneViolazione;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Contratto per la gestione del ciclo di vita degli hackathon:
 * creazione, aggiornamento dello stato, proclamazione del vincitore,
 * erogazione del premio, mentori e segnalazioni di violazioni.
 */
public interface IGestoreHackathon {

    /**
     * Crea un nuovo hackathon in stato di iscrizione.
     *
     * @param idOrganizzatore identificativo dell'utente organizzatore
     * @param request         dati dell'hackathon (nome, regolamento, date, luogo, premio, giudice, mentori, ...)
     * @return messaggio di esito dell'operazione
     * @throws IllegalArgumentException se i dati non sono validi o organizzatore, giudice
     *                                  o mentori non sono presenti
     * @throws IllegalArgumentException    se i vincoli di coerenza (date, premio, dimensione team,
     *                                  mentori) non sono rispettati
     */
    String creaHackathon(Long idOrganizzatore, CreaHackathonRequest request);

    /**
     * Proclama il team vincitore e porta l'hackathon allo stato concluso.
     * Possibile solo se l'hackathon è in valutazione e il team è iscritto.
     *
     * @param idOrganizzatore identificativo dell'organizzatore
     * @param idHackathon     identificativo dell'hackathon
     * @param idTeam          identificativo del team vincitore
     * @return messaggio di esito dell'operazione
     * @throws NullPointerException     se l'hackathon non esiste o il team non è iscritto
     * @throws IllegalArgumentException se l'utente non è l'organizzatore o l'hackathon non è in valutazione
     */
    String proclamaVincitore(Long idOrganizzatore, Long idHackathon, Long idTeam);

    /**
     * Emette il premio in denaro al team vincitore tramite il servizio di pagamento.
     * Possibile solo per hackathon conclusi e con premio non ancora erogato.
     *
     * @param idOrganizzatore identificativo dell'organizzatore
     * @param idHackathon     identificativo dell'hackathon
     * @return messaggio di esito dell'operazione
     * @throws IllegalArgumentException se l'hackathon non esiste, l'utente non è l'organizzatore
     *                                  o l'hackathon non è concluso
     * @throws RuntimeException         se il premio è già stato erogato o il pagamento non riesce
     */
    String emettiPremio(Long idOrganizzatore, Long idHackathon);

    /**
     * Restituisce tutti gli hackathon presenti nel sistema.
     *
     * @return lista degli hackathon
     */
    List<Hackathon> visualizzaHackathon();

    /**
     * Restituisce le segnalazioni di violazione relative a un hackathon.
     *
     * @param idOrganizzatore identificativo dell'organizzatore
     * @param idHackathon     identificativo dell'hackathon
     * @return lista delle segnalazioni dell'hackathon
     * @throws IllegalArgumentException se l'hackathon non esiste o l'utente non ne è l'organizzatore
     */
    List<SegnalazioneViolazione> visualizzaSegnalazioni(Long idOrganizzatore, Long idHackathon);

    /**
     * Invia la segnalazione di una violazione commessa da un team durante l'hackathon.
     *
     * @param idMentore   identificativo dell'utente mentore che segnala
     * @param idHackathon identificativo dell'hackathon
     * @param request     richiesta con nome del team e descrizione della violazione
     * @return messaggio di esito dell'operazione
     * @throws IllegalArgumentException se la descrizione è vuota, l'hackathon non esiste o non è
     *                                  in corso, oppure il mentore non è assegnato all'hackathon
     */
    String inviaSegnalazione(Long idMentore, Long idHackathon, InviaSegnalazioneRequest request);

    /**
     * Aggiunge un mentore a un hackathon non ancora concluso.
     *
     * @param idOrganizzatore identificativo dell'organizzatore
     * @param idHackathon     identificativo dell'hackathon
     * @param nomeUtente      nome utente dell'utente da nominare mentore
     * @return messaggio di esito dell'operazione
     * @throws IllegalArgumentException se l'hackathon o l'utente non esistono, l'utente non è
     *                                  l'organizzatore o l'hackathon è concluso
     */
    String aggiungiMentore(Long idOrganizzatore, Long idHackathon, String nomeUtente);

    /**
     * Aggiorna lo stato di tutti gli hackathon non conclusi in base alla data indicata
     * (in attesa, in corso, in valutazione).
     *
     * @param dataAttuale data e ora di riferimento per il calcolo dello stato
     */
    void aggiornaStatoHackathon(LocalDateTime dataAttuale);
}
