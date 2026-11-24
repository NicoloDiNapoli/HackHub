package unicam.java.idsproject.designPattern.adapter;

import java.time.LocalDateTime;

/**
 * Servizio per la gestione della disponibilità di slot temporali in un calendario.
 * Definisce le operazioni necessarie per verificare la disponibilità di una data e ora,
 * prenotare uno slot e liberare uno slot precedentemente occupato.
 */
public interface CalendarService {
    /**
     * Verifica se lo slot temporale corrispondente alla data e ora specificate è disponibile.
     *
     * @param data data e ora dello slot temporale da verificare
     * @return true se lo slot è disponibile, false in caso contrario
     */
    boolean verificaDisponibilita(LocalDateTime data);

    /**
     * Prenota lo slot temporale corrispondente alla data e ora specificate.
     *
     * @param data data e ora dello slot temporale da prenotare
     * @return identificativo o conferma della prenotazione dello slot
     */
    String prenotaSlot(LocalDateTime data);

    /**
     * Libera lo slot temporale corrispondente alla data e ora specificate,
     * rendendolo nuovamente disponibile per eventuali prenotazioni successive.
     *
     * @param data data e ora dello slot temporale da liberare
     */
    void liberaSlot(LocalDateTime data);
}
