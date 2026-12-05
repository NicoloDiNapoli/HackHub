package unicam.java.idsproject.model.entita;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
public class SegnalazioneViolazione{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSegnalazione;

    @Column(nullable = false)
    private String descrizione;

    private LocalDateTime dataInvio;

    @ManyToOne(optional = false)
    private Registrazione registrazione;

    @ManyToOne(optional = false)
    private Mentore mentore;
}
