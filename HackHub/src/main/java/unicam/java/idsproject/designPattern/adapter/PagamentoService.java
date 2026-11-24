package unicam.java.idsproject.designPattern.adapter;

import unicam.java.idsproject.model.entita.Registrazione;

/**
 * Servizio per l'emissione del pagamento del premio associato a una registrazione vincitrice.
 * Definisce l'operazione necessaria per avviare o delegare il processo di pagamento
 * verso il team o il partecipante rappresentato dalla registrazione vincitrice.
 */
public interface PagamentoService {
    /**
     * Emette il pagamento del premio associato alla registrazione vincitrice.
     *
     * @param premio importo del premio da erogare
     * @param vincitore registrazione del team o partecipante vincitore a cui destinare il pagamento
     * @return true se il pagamento viene emesso correttamente, false in caso contrario
     */
    boolean emettiPagamento(double premio, Registrazione vincitore);
}
