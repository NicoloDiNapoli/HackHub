package unicam.java.idsproject.model.entita;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Sottomissione {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSottomissione;
    private String linkGit;
    private String titolo;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private Valutazione valutazione;

    @OneToOne
    private Registrazione registrazione;

    public Sottomissione( String linkGit, String titolo) {
        this.linkGit = linkGit;
        this.titolo = titolo;
    }

}
