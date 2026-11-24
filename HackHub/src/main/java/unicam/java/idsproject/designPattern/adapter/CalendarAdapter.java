package unicam.java.idsproject.designPattern.adapter;

import java.time.LocalDateTime;

public class CalendarAdapter implements CalendarService{

    @Override
    public boolean verificaDisponibilita(LocalDateTime data) {
        return false;
    }

    @Override
    public String prenotaSlot(LocalDateTime data) {
        return "";
    }

    @Override
    public void liberaSlot(LocalDateTime data) {

    }
}
