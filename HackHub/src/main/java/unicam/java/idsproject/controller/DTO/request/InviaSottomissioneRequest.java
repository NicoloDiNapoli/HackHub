package unicam.java.idsproject.controller.DTO.request;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class InviaSottomissioneRequest {
    private String linkGit;
    private String titolo;
}
