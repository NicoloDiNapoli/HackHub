package unicam.java.idsproject.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import unicam.java.idsproject.model.entita.UtenteRegistrato;

import java.util.ArrayList;
import java.util.List;

public interface UtenteRegistratoRepository extends JpaRepository<UtenteRegistrato, Long> {

    default UtenteRegistrato cercaUtenteId(Long idUtente) {
        return findById(idUtente).orElse(null);
    }

    UtenteRegistrato findFirstByNomeUtente(String nomeUtente);

    default UtenteRegistrato cercaUtenteByNome(String nomeUtente) {
        return findFirstByNomeUtente(nomeUtente);
    }

    //List<UtenteRegistrato> findAllByNomeIn(List<String> nomi);
    List<UtenteRegistrato> findAllByNomeUtenteIn(List<String> nomi);

    default List<UtenteRegistrato> cercaUtentiByNomeUtente(List<String> nomiUtente) {
        if (nomiUtente == null || nomiUtente.isEmpty()) {
            return new ArrayList<>();
        }
        return findAllByNomeUtenteIn(nomiUtente);
    }

     UtenteRegistrato findFirstByEmail(String email);

    default UtenteRegistrato cercaUtenteByEmail(String emailUtente) {
        return findFirstByEmail(emailUtente);
    }

}
