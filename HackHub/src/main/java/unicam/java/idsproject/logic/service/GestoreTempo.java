package unicam.java.idsproject.logic.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import unicam.java.idsproject.logic.service.interfacce.IGestoreHackathon;
import unicam.java.idsproject.logic.service.interfacce.IGestoreTempo;

import java.time.LocalDateTime;

@Service
public class GestoreTempo implements IGestoreTempo {
    private LocalDateTime dataAttuale;
    @Autowired
    private IGestoreHackathon gestoreHackathon;

    @Override
    @Transactional
    @Scheduled(fixedRate = 20000) // ogni 60 secondi
    public void aggiornaStatoHackathon(){
        dataAttuale = LocalDateTime.now();
        gestoreHackathon.aggiornaStatoHackathon(dataAttuale);
    }
}
