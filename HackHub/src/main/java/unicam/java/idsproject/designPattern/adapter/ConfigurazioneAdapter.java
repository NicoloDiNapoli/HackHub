package unicam.java.idsproject.designPattern.adapter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class ConfigurazioneAdapter {


    @Bean
    public CalendarService calendarService(
            @Value("${google.calendar.credentials-path:}") String percorso,
            @Value("${google.calendar.calendar-id:}") String calendarId,
            @Value("${google.calendar.time-zone:Europe/Rome}") String fuso,
            @Value("${google.calendar.slot-minutes:30}") long durataSlot) {

        if (percorso.isBlank() || calendarId.isBlank()) {
            log.warn("Google Calendar non configurato, utilizzo del calendario simulato");
            return new CalendarSimulato(durataSlot);
        }
        return new CalendarAdapter(percorso, calendarId, fuso, durataSlot);
    }

    @Bean
    public PagamentoService pagamentoService(
            @Value("${paypal.client-id:}") String clientId,
            @Value("${paypal.client-secret:}") String clientSecret,
            @Value("${paypal.currency:USD}") String valuta) {

        if (clientId.isBlank() || clientSecret.isBlank()) {
            log.warn("PayPal non configurato: uso il pagamento simulato");
            return new PagamentoSimulato();
        }
        return new PagamentoAdapter(clientId, clientSecret, valuta);
    }
}