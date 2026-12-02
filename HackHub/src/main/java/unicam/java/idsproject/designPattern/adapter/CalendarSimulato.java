package unicam.java.idsproject.designPattern.adapter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Classe utilizzata per rappresentare un servizio di calendario simulato.
 * Usata quando non è disponibile un sistema di calendario reale.
 */
@Slf4j
@Component
public class CalendarSimulato implements CalendarService {

    @Override
    public String prenotaSlot(String nomeMentore, LocalDateTime data) {
        log.info("Slot prenotato per il mentore {} alle {}", nomeMentore, data);
        return "https://meet.jit.si/HackHub-" + UUID.randomUUID();
    }

    @Override
    public void liberaSlot(String nomeMentore, LocalDateTime data) {
        log.info("Slot liberato per il mentore {} alle {}", nomeMentore, data);
    }
}