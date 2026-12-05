package unicam.java.idsproject.model.entita;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Valutazione {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idValutazione;

    private String giudizio;
    private double voto;

    @ManyToOne
    private Giudice giudice;


    public Valutazione(String giudizio, double voto, Giudice giudice) {
        this.giudizio = giudizio;
        this.voto = voto;
        this.giudice = giudice;
    }
}
