package unicam.java.idsproject.controller.DTO.request;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
public class CreaHackathonRequest {
    private String nome;
    private String regolamento;
    private LocalDateTime scadenzaIscrizioni;
    private LocalDateTime dataInizio;
    private LocalDateTime dataFine;
    private String luogo;
    private double premio;
    private int dimensioneTeamMax;
    private String nomeGiudice;
    private List<String> nomiMentori;
}
