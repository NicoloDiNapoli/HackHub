package unicam.java.idsproject.controller.DTO;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SottomissioneDTO {
    private Long idSottomissione;
    private String nomeHackathon;
    private String nomeTeam;
    private String titolo;
    private String linkGit;
    private Double voto;
    private String giudizio;
}
