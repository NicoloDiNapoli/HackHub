package unicam.java.idsproject.designPattern.adapter;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.CalendarScopes;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventDateTime;
import com.google.api.services.calendar.model.Events;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Classe che implementa l'interfaccia CalendarService usando Google Calendar API.
 */
public class CalendarAdapter implements CalendarService {

    private static final String TITOLO_EVENTO = "Call di supporto mentore";

    private final String percorsoCredenziali;
    private final String calendarId;
    private final ZoneId fusoOrario;
    private final long durataSlotMinuti;
    private final Map<LocalDateTime, String> eventiPrenotati = new ConcurrentHashMap<>();
    private Calendar client;

    public CalendarAdapter(String percorsoCredenziali, String calendarId, String fusoOrario, long durataSlotMinuti) {
        this.percorsoCredenziali = percorsoCredenziali;
        this.calendarId = calendarId;
        this.fusoOrario = ZoneId.of(fusoOrario);
        this.durataSlotMinuti = durataSlotMinuti;
    }

    @Override
    public boolean verificaDisponibilita(LocalDateTime data) {
        try {
            Events eventi = getClient().events().list(calendarId)
                    .setTimeMin(aDateTime(data))
                    .setTimeMax(aDateTime(data.plusMinutes(durataSlotMinuti)))
                    .setSingleEvents(true)
                    .execute();
            return eventi.getItems() == null || eventi.getItems().isEmpty();
        } catch (Exception e) {
            throw new IllegalStateException("Errore nella verifica della disponibilità", e);
        }
    }

    @Override
    public String prenotaSlot(LocalDateTime data) {
        // link per la call tramite Jitsi dove il mentore (moderatore) lo apre e fa login per avviare la call
        String linkCall = "https://meet.jit.si/HackHub-" + UUID.randomUUID();

        Event evento = new Event()
                .setSummary(TITOLO_EVENTO)
                .setDescription("Link della call: " + linkCall)
                .setStart(aEventDateTime(data))
                .setEnd(aEventDateTime(data.plusMinutes(durataSlotMinuti)));
        try {
            Event creato = getClient().events().insert(calendarId, evento).execute();
            eventiPrenotati.put(data, creato.getId());
            // ritorno il link di calendar con titolo, data, ora e link nella descrizione
            return creato.getHtmlLink();
        } catch (Exception e) {
            throw new IllegalStateException("Errore nella prenotazione dello slot", e);
        }
    }

    @Override
    public void liberaSlot(LocalDateTime data) {
        try {
            String idEvento = eventiPrenotati.remove(data);
            if (idEvento != null) {
                getClient().events().delete(calendarId, idEvento).execute();
                return;
            }
            // ricerca eventi con lo stesso titolo e data
            Events eventi = getClient().events().list(calendarId)
                    .setTimeMin(aDateTime(data))
                    .setTimeMax(aDateTime(data.plusMinutes(durataSlotMinuti)))
                    .setSingleEvents(true)
                    .execute();
            if (eventi.getItems() == null) return;
            for (Event e : eventi.getItems()) {
                if (TITOLO_EVENTO.equals(e.getSummary())) {
                    getClient().events().delete(calendarId, e.getId()).execute();
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Errore nella liberazione dello slot", e);
        }
    }

    /**
     * Inizializza il client di Google Calendar la prima volta che serve
     * e lo riutilizza nelle chiamate successive
     * @return client di Google Calendar
     */
    private synchronized Calendar getClient() {
        if (client != null) return client;
        try (InputStream in = new FileInputStream(percorsoCredenziali)) {
            GoogleCredentials cred = GoogleCredentials.fromStream(in)
                    .createScoped(List.of(CalendarScopes.CALENDAR));
            client = new Calendar.Builder(
                    GoogleNetHttpTransport.newTrustedTransport(),
                    GsonFactory.getDefaultInstance(),
                    new HttpCredentialsAdapter(cred))
                    .setApplicationName("HackHub")
                    .build();
            return client;
        } catch (IOException | GeneralSecurityException e) {
            throw new IllegalStateException("Impossibile inizializzare Google Calendar", e);
        }
    }

    /**
     * Converte una data e ora locale in un oggetto DateTime di Google Calendar,
     * applicando il fuso orario configurato.
     *
     * @param data data e ora da convertire
     * @return data e ora convertita in DateTime
     */
    private DateTime aDateTime(LocalDateTime data) {
        return new DateTime(Date.from(data.atZone(fusoOrario).toInstant()));
    }

    /**
     * Converte una data e ora locale in un oggetto EventDateTime di Google Calendar,
     * con il fuso orario configurato.
     *
     * @param data data e ora da convertire
     * @return data e ora convertita in EventDateTime
     */
    private EventDateTime aEventDateTime(LocalDateTime data) {
        return new EventDateTime().setDateTime(aDateTime(data)).setTimeZone(fusoOrario.getId());
    }
}