package unicam.java.idsproject.model.entita;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Valutazione {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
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
