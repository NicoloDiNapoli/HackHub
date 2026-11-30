package unicam.java.idsproject.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import unicam.java.idsproject.model.entita.SegnalazioneViolazione;

import java.util.List;

public interface SegnalazioneRepository extends JpaRepository<SegnalazioneViolazione, Long> {


    @Query("""
    SELECT s
    FROM SegnalazioneViolazione s
    WHERE s.registrazione.hackathon.idHackathon = :idHackathon
    """)
    List<SegnalazioneViolazione> cercaSegnalazioniByHackathonId(@Param("idHackathon") Long idHackathon);
}