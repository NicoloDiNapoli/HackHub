package unicam.java.idsproject.controller.DTO;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class CallDTO {
    private Long idCall;
    private LocalDateTime data;
    private String link;

}
