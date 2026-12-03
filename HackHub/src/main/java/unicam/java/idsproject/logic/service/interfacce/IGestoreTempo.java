package unicam.java.idsproject.logic.service.interfacce;

/**
 * Contratto per la gestione temporale del sistema: si occupa di
 * attivare periodicamente l'aggiornamento dello stato degli hackathon.
 */
public interface IGestoreTempo {

    /**
     * Rileva la data e l'ora correnti e delega a {@link IGestoreHackathon}
     * l'aggiornamento dello stato degli hackathon. Pensato per essere
     * eseguito periodicamente (scheduler).
     */
    void aggiornaStatoHackathon();
}