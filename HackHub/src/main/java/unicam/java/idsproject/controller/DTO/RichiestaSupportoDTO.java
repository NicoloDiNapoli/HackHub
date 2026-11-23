package unicam.java.idsproject.controller.DTO;

import lombok.Data;
import lombok.NoArgsConstructor;
import unicam.java.idsproject.model.enumerazione.StatoRichiesta;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class RichiestaSupportoDTO {
    private Long idRichiesta;
    private String descrizione;
    private LocalDateTime dataInvio;
    private StatoRichiesta stato;
    private String nomeTeam;
}
