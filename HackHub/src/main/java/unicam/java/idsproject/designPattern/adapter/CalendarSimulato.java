package unicam.java.idsproject.designPattern.adapter;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Classe utilizzata per rappresentare un servizio di calendario simulato.
 * Usata quando non è disponibile un sistema di calendario reale.
 */
public class CalendarSimulato implements CalendarService {

    private final long durataSlotMinuti;
    private final Set<LocalDateTime> slotOccupati = ConcurrentHashMap.newKeySet();

    public CalendarSimulato(long durataSlotMinuti) {
        this.durataSlotMinuti = durataSlotMinuti;
    }

    @Override
    public boolean verificaDisponibilita(LocalDateTime data) {
        return slotOccupati.stream().noneMatch(
                occupato -> Math.abs(Duration.between(occupato, data).toMinutes()) < durataSlotMinuti);
    }

    @Override
    public String prenotaSlot(LocalDateTime data) {
        slotOccupati.add(data);
        return "https://meet.jit.si/HackHub-" + UUID.randomUUID();
    }

    @Override
    public void liberaSlot(LocalDateTime data) {
        slotOccupati.remove(data);
    }
}