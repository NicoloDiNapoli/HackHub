package unicam.java.idsproject.logic.service.interfacce;


import unicam.java.idsproject.controller.DTO.request.ValutaSottomissioneRequest;

/**
 * Contratto per la gestione della valutazione delle sottomissioni
 * da parte del giudice di un hackathon.
 */
public interface IGestoreValutazione {

    /**
     * Inserisce la valutazione (giudizio e voto) di un giudice per la sottomissione di un team.
     * L'operazione è consentita solo se l'hackathon è in fase di valutazione
     * e il giudice è quello assegnato all'hackathon.
     *
     * @param idHackathon identificativo dell'hackathon
     * @param idTeam      identificativo del team che ha effettuato la sottomissione
     * @param idGiudice   identificativo dell'utente che valuta
     * @param request     richiesta contenente giudizio e voto (0 - 10)
     * @return messaggio di esito dell'operazione
     * @throws IllegalArgumentException se il voto è fuori intervallo, l'hackathon non è
     *                                  in valutazione o il giudice non è assegnato
     * @throws NullPointerException     se l'hackathon o la sottomissione non esistono
     */
    String valutaSottomissione(Long idHackathon, Long idTeam, Long idGiudice, ValutaSottomissioneRequest request);
}