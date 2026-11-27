package unicam.java.idsproject.model.entita;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
public class UtenteRegistrato {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long idUtente;
    @Column(nullable = false, unique = true)
    private String nomeUtente;
    private String nome;
    private String cognome;
    // pasword non salvata in modo crittografato
    @Column(nullable = false, length = 100)
    private String password;
    @Column(unique = true)
    private String email;
    @ManyToOne
    private Team team;

    @OneToMany(mappedBy = "invitato", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Invito> inviti = new ArrayList<Invito>();


    public UtenteRegistrato(String nomeUtente, String nome, String cognome, String email, String password) {
        this.nomeUtente = nomeUtente;
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.password = password;
    }
}
