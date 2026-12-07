package unicam.java.idsproject.controller.DTO;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SegnalazioneDTO {
    private Long idSegnalazione;
    private String descrizione;
    private LocalDateTime dataInvio;
    private String nomeTeam;
}
