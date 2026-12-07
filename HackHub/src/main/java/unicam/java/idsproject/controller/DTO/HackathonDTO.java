package unicam.java.idsproject.controller.DTO;

import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class HackathonDTO {
    private Long idHackathon;
    private String nome;
    private String luogo;
    private LocalDateTime scadenzaIscrizioni;
    private LocalDateTime dataInizio;
    private LocalDateTime dataFine;
    private String regolamento;
}
