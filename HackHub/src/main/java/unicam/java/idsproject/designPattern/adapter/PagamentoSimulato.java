package unicam.java.idsproject.designPattern.adapter;

import unicam.java.idsproject.model.entita.Registrazione;

/**
 * Classe utilizzata per rappresentare un servizio di pagamento simulato.
 * Usata quando non è disponibile un sistema di pagamento reale.
 */
public class PagamentoSimulato implements PagamentoService {
    @Override
    public boolean emettiPagamento(double premio, Registrazione vincitore) {
        return premio > 0 && vincitore != null;
    }
}