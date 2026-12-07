package unicam.java.idsproject.model.entita;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"team_id_team", "hackathon_id_hackathon"}))
@NoArgsConstructor
public class Registrazione {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idRegistrazione;

    private LocalDateTime dataRegistrazione;

    @OneToOne(mappedBy = "registrazione", cascade = CascadeType.ALL, orphanRemoval = true)
    private Sottomissione sottomissione;

    @ManyToOne
    private Team team;

    @ManyToOne
    private Hackathon hackathon;

    @OneToMany(mappedBy = "registrazione", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RichiestaSupporto> richiesteSupporto = new ArrayList<RichiestaSupporto>();

    public Registrazione(LocalDateTime dataRegistrazione, Team team, Hackathon hackathon) {
        this.dataRegistrazione = dataRegistrazione;
        this.team = team;
        this.hackathon = hackathon;
    }


}
