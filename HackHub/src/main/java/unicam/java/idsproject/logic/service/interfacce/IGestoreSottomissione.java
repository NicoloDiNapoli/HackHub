package unicam.java.idsproject.logic.service.interfacce;

import unicam.java.idsproject.controller.DTO.request.InviaSottomissioneRequest;
import unicam.java.idsproject.model.entita.Sottomissione;

import java.util.List;

/**
 * Contratto per la gestione delle sottomissioni dei team.
 */
public interface IGestoreSottomissione {

    /**
     * Invia la sottomissione di un team a un hackathon in corso.
     * Se il team ha già una sottomissione, questa viene aggiornata.
     *
     * @param idTeam      identificativo del team
     * @param idHackathon identificativo dell'hackathon
     * @param request     richiesta con file e titolo della sottomissione
     * @return messaggio di esito dell'operazione
     * @throws IllegalArgumentException se il file è vuoto, l'hackathon non esiste o non è in corso
     * @throws NullPointerException     se il team non è iscritto all'hackathon
     */
    String inviaSottomissione(Long idTeam, Long idHackathon, InviaSottomissioneRequest request);

    /**
     * Restituisce le sottomissioni degli hackathon in cui l'utente fa parte dello staff.
     *
     * @param idUtente identificativo dell'utente (staff)
     * @return lista delle sottomissioni
     * @throws NullPointerException se non è stato trovato alcun hackathon per l'utente
     */
    List<Sottomissione> visualizzaSottomissioni(Long idUtente);
}