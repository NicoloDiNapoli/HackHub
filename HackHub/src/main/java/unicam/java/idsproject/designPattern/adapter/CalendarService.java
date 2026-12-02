package unicam.java.idsproject.designPattern.adapter;

import java.time.LocalDateTime;

/**
 * Servizio per la prenotazione e la liberazione degli slot temporali
 * delle call di supporto dei mentori.
 */
public interface CalendarService {
    /**
     * Prenota lo slot temporale corrispondente alla data e ora specificate.
     *
     * @param nomeMentore nome utente del mentore che terrà la call
     * @param data data e ora dello slot temporale da prenotare
     * @return link dell'evento calendar da salvare nella call
     */
    String prenotaSlot(String nomeMentore, LocalDateTime data);

    /**
     * Libera lo slot temporale prenotato dal mentore alla data e ora specificate.
     *
     * @param nomeMentore nome utente del mentore a cui appartiene lo slot
     * @param data data e ora dello slot temporale da liberare
     */
    void liberaSlot(String nomeMentore, LocalDateTime data);
}