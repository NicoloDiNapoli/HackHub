package unicam.java.idsproject.controller.DTO.request;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RegistrazioneRequest {
    private String nome;
    private String cognome;
    private String email;
    private String nomeUtente;
    private String password;
}
