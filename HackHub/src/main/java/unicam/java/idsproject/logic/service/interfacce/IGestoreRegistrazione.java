package unicam.java.idsproject.logic.service.interfacce;

/**
 * Contratto per la gestione delle iscrizioni dei team agli hackathon.
 */
public interface IGestoreRegistrazione {

    /**
     * Iscrive un team a un hackathon.
     * L'hackathon deve essere in fase di iscrizione, il team non deve superare la
     * dimensione massima consentita e non deve essere già iscritto.
     *
     * @param idHackathon identificativo dell'hackathon
     * @param idTeam      identificativo del team
     * @return messaggio di esito dell'operazione
     * @throws NullPointerException     se l'hackathon o il team non esistono
     * @throws IllegalArgumentException se i vincoli non sono rispettati o il team è già iscritto
     */
    String iscriviTeam(Long idHackathon, Long idTeam);
}