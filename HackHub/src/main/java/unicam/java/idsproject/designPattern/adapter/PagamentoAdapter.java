package unicam.java.idsproject.designPattern.adapter;

import unicam.java.idsproject.model.entita.Registrazione;

public class PagamentoAdapter implements PagamentoService{
    @Override
    public boolean emettiPagamento(double premio, Registrazione vincitore) {
        return false;
    }
}
