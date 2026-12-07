package unicam.java.idsproject.controller.DTO.request;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class CreaTeamRequest {
    private String nomeTeam;
    private List<String> nomiUtenti;
    private String coordinatePagamento;
}
