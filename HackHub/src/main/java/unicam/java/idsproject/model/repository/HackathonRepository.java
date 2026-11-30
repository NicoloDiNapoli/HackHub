package unicam.java.idsproject.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import unicam.java.idsproject.model.entita.Hackathon;
import unicam.java.idsproject.model.enumerazione.StatoHackathon;

import java.util.List;

public interface HackathonRepository extends JpaRepository<Hackathon, Long> {

    default Hackathon cercaHackathonId(Long idHackathon) {
        return findById(idHackathon).orElse(null);
    }

    @Query("""
           SELECT DISTINCT h
           FROM Hackathon h
           LEFT JOIN h.mentori m
           WHERE h.organizzatore.utente.idUtente = :idUtente
              OR h.giudice.utente.idUtente = :idUtente
              OR m.utente.idUtente = :idUtente
           """)
    List<Hackathon> cercaHackathonByIdUtenteStaff(@Param("idUtente") Long idUtente);



    List<Hackathon> findAllByStatoNot(StatoHackathon stato);

    default List<Hackathon> cercaHackathonNonConclusi() {
        return findAllByStatoNot(StatoHackathon.CONCLUSO);
    }

}
