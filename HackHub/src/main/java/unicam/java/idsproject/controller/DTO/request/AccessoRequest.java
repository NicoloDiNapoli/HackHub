package unicam.java.idsproject.controller.DTO.request;

import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@NoArgsConstructor
public class AccessoRequest {
    private String nomeUtente;
    private String password;
}
