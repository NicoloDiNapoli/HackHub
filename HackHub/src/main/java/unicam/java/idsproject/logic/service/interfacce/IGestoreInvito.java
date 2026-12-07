package unicam.java.idsproject.logic.service.interfacce;

import unicam.java.idsproject.model.entita.Invito;

import java.util.List;

/**
 * Contratto per la gestione degli inviti a unirsi a un team.
 */
public interface IGestoreInvito {

    /**
     * Restituisce gli inviti ricevuti da un utente.
     *
     * @param idUtenteRegistrato identificativo dell'utente registrato
     * @return lista degli inviti dell'utente
     */
    List<Invito> visualizzaInviti(Long idUtenteRegistrato);

    /**
     * Permette a un utente di accettare o rifiutare un invito.
     * Se accettato, l'utente entra a far parte del team che ha inviato l'invito.
     *
     * @param idInvito           identificativo dell'invito
     * @param idUtenteRegistrato identificativo dell'utente che risponde
     * @param scelta             {@code true} per accettare, {@code false} per rifiutare
     * @return messaggio di esito dell'operazione
     * @throws IllegalArgumentException se l'invito non esiste, non appartiene all'utente
     *                                  o l'utente fa già parte di un team
     */
    String gestisciInvito(Long idInvito, Long idUtenteRegistrato, boolean scelta);

    /**
     * Invia un invito a un utente per unirsi a un team.
     *
     * @param nomeUtente nome utente dell'invitato
     * @param idTeam     identificativo del team
     * @return messaggio di esito dell'operazione
     * @throws NullPointerException     se il team non esiste
     * @throws IllegalArgumentException se l'utente non esiste, ha già un team o è già stato invitato
     */
    String invitaUtente(String nomeUtente, Long idTeam);
}
