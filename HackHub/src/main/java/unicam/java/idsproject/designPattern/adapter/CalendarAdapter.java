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
import java.util.UUID;

/**
 * Classe che implementa l'interfaccia CalendarService usando Google Calendar API.
 */
public class CalendarAdapter implements CalendarService {

    private static final String TITOLO_EVENTO = "Call di supporto mentore con ";

    private final String percorsoCredenziali;
    private final String calendarId;
    private final ZoneId fusoOrario;
    private final long durataSlotMinuti;
    private Calendar client;

    public CalendarAdapter(String percorsoCredenziali, String calendarId, String fusoOrario, long durataSlotMinuti) {
        this.percorsoCredenziali = percorsoCredenziali;
        this.calendarId = calendarId;
        this.fusoOrario = ZoneId.of(fusoOrario);
        this.durataSlotMinuti = durataSlotMinuti;
    }

    @Override
    public String prenotaSlot(String nomeMentore, LocalDateTime data) {
        // link Jitsi: il mentore (moderatore) lo apre e fa login per avviare la call
        String linkCall = "https://meet.jit.si/HackHub-" + UUID.randomUUID();

        Event evento = new Event()
                .setSummary(TITOLO_EVENTO + nomeMentore)
                .setDescription("Link della call: " + linkCall)
                .setStart(aEventDateTime(data))
                .setEnd(aEventDateTime(data.plusMinutes(durataSlotMinuti)));
        try {
            Event creato = getClient().events().insert(calendarId, evento).execute();
            // pagina dell'evento con data, ora e link nella descrizione
            return creato.getHtmlLink();
        } catch (IOException e) {
            throw new IllegalStateException("Errore nella prenotazione dello slot", e);
        }
    }

    @Override
    public void liberaSlot(String nomeMentore, LocalDateTime data) {
        try {
            // eventi del calendario in quella fascia oraria
            Events eventi = getClient().events().list(calendarId)
                    .setTimeMin(aDateTime(data))
                    .setTimeMax(aDateTime(data.plusMinutes(durataSlotMinuti)))
                    .setSingleEvents(true)
                    .execute();
            if (eventi.getItems() == null) return;

            // cancello solo la call del mentore
            String titolo = TITOLO_EVENTO + nomeMentore;
            for (Event e : eventi.getItems()) {
                if (titolo.equals(e.getSummary())) {
                    getClient().events().delete(calendarId, e.getId()).execute();
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Errore nella liberazione dello slot", e);
        }
    }

    /**
     * Inizializza il client di Google Calendar la prima volta che serve
     * e lo riutilizza nelle chiamate successive.
     *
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