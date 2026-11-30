package unicam.java.idsproject.controller.DTO.request;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class InviaSegnalazioneRequest {
    private String nomeTeam;
    private String descrizione;
}
