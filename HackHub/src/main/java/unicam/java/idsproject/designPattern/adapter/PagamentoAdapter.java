package unicam.java.idsproject.designPattern.adapter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import unicam.java.idsproject.model.entita.Registrazione;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Classe adapter per gestire i pagamenti.
 * Implementata per ora solamente con PayPal.
 */
public class PagamentoAdapter implements PagamentoService {

    // URL base dell'API PayPal'
    private static final String BASE_URL = "https://api-m.sandbox.paypal.com";

    private final RestClient restClient = RestClient.builder().baseUrl(BASE_URL).build();
    private final String clientId;
    private final String clientSecret;
    private final String valuta;

    public PagamentoAdapter(String clientId, String clientSecret, String valuta) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.valuta = valuta;
    }


    @Override
    public boolean emettiPagamento(double premio, Registrazione vincitore) {
        if (premio <= 0 || vincitore == null || vincitore.getTeam() == null)
            return false;

        // se le coordinate di pagamento sono una mail, allora emetto il pagamento con PayPal
        if(vincitore.getTeam().getCoordinatePagamento().contains("@"))
            return emettiPremioPayPal(premio, vincitore.getTeam().getCoordinatePagamento());

        // possibile integrazione con un altro sistema di pagamento, es Iban, non implementato
        return false;
    }

    private boolean emettiPremioPayPal(double premio, String emailDestinatario) {
        if (emailDestinatario == null || emailDestinatario.isBlank())
            return false;

        RichiestaPayout richiesta = new RichiestaPayout(
                new Intestazione(UUID.randomUUID().toString(), "Premio HackHub"),
                List.of(new VocePayout("EMAIL", emailDestinatario,
                        // converto il double in String con arrotondamento a 2 cifre con . per valuta USD
                        new Importo(String.format(Locale.US, "%.2f", premio), valuta),
                        "Premio HackHub")));
        try {
            restClient.post()
                    .uri("/v1/payments/payouts")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + ottieniToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(richiesta)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (RestClientException e) {
            return false;
        }
    }

    // prendo il token di accesso per l'API PayPal'
    private String ottieniToken() {
        String base64 = Base64.getEncoder()
                .encodeToString((clientId + ":" + clientSecret).getBytes(StandardCharsets.UTF_8));
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");

        return restClient.post()
                .uri("/v1/oauth2/token")
                .header(HttpHeaders.AUTHORIZATION, "Basic " + base64)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(RispostaToken.class)
                .accessToken();
    }


    record RichiestaPayout(
            @JsonProperty("sender_batch_header") Intestazione intestazione,
            List<VocePayout> items) {}

    record Intestazione(
            @JsonProperty("sender_batch_id") String idBatch,
            @JsonProperty("email_subject") String oggettoEmail) {}

    record VocePayout(
            @JsonProperty("recipient_type") String tipoDestinatario,
            String receiver,
            Importo amount,
            String note){}

    record Importo(String value, String currency) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record RispostaToken(@JsonProperty("access_token") String accessToken) {}
}