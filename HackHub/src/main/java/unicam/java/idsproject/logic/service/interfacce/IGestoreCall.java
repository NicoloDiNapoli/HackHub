package unicam.java.idsproject.logic.service.interfacce;

import unicam.java.idsproject.controller.DTO.request.InviaRichiestSupportoRequest;
import unicam.java.idsproject.controller.DTO.request.ProponiCallRequest;
import unicam.java.idsproject.model.entita.Call;
import unicam.java.idsproject.model.entita.RichiestaSupporto;

import java.util.List;

/**
 * Contratto per la gestione delle richieste di supporto dei team
 * e delle call proposte dai mentori.
 */
public interface IGestoreCall {

    /**
     * Permette a un membro del team di accettare o rifiutare una call proposta.
     * In caso di rifiuto lo slot viene liberato, la call eliminata e la richiesta
     * torna in attesa.
     *
     * @param idCall   identificativo della call
     * @param idUtente identificativo dell'utente membro del team
     * @param scelta   {@code true} per accettare, {@code false} per rifiutare
     * @return messaggio di esito dell'operazione
     * @throws NullPointerException     se la call non esiste
     * @throws IllegalArgumentException se la richiesta non è nello stato "call proposta"
     *                                  o l'utente non appartiene al team
     */
    String gestisciCall(Long idCall, Long idUtente, boolean scelta);

    /**
     * Crea una richiesta di supporto da parte di un team a un hackathon in corso.
     *
     * @param idTeam      identificativo del team
     * @param idHackathon identificativo dell'hackathon
     * @param request     richiesta contenente la descrizione del problema
     * @return messaggio di esito dell'operazione
     * @throws IllegalArgumentException se la descrizione non è valida, l'hackathon non esiste
     *                                  o non è in corso
     * @throws NullPointerException     se il team non è iscritto all'hackathon
     */
    String inviaRichiestaSupporto(Long idTeam, Long idHackathon, InviaRichiestSupportoRequest request);

    /**
     * Restituisce le richieste di supporto in attesa, di un hackathon in corso.
     *
     * @param idMentore   identificativo dell'utente mentore
     * @param idHackathon identificativo dell'hackathon
     * @return lista delle richieste in attesa
     * @throws NullPointerException     se l'hackathon non esiste
     * @throws IllegalArgumentException se l'hackathon non è in corso o il mentore non è assegnato
     */
    List<RichiestaSupporto> visualizzaRichieste(Long idMentore, Long idHackathon);

    /**
     * Propone una call per una richiesta di supporto, prenotando lo slot su Calendar.
     * La data deve essere compresa nel periodo dell'hackathon e lo slot deve essere libero.
     *
     * @param idRichiesta identificativo della richiesta di supporto
     * @param idMentore   identificativo dell'utente mentore
     * @param request     richiesta contenente la data della call
     * @return messaggio di esito dell'operazione
     * @throws NullPointerException     se la richiesta non esiste
     * @throws IllegalArgumentException se la richiesta è già gestita, l'hackathon non è in corso,
     *                                  la data non è valida, l'utente non è mentore o lo slot è occupato
     */
    String proponiCall(Long idRichiesta, Long idMentore, ProponiCallRequest request);

    /**
     * Restituisce le call proposte a un team per un determinato hackathon.
     *
     * @param idTeam      identificativo del team
     * @param idHackathon identificativo dell'hackathon
     * @return lista delle call proposte
     * @throws NullPointerException se il team non è iscritto all'hackathon
     */
    List<Call> visualizzaCall(Long idTeam, Long idHackathon);
}