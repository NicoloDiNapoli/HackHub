package unicam.java.idsproject.controller;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import unicam.java.idsproject.controller.DTO.DTOMapper;
import unicam.java.idsproject.controller.DTO.HackathonDTO;
import unicam.java.idsproject.controller.DTO.SegnalazioneDTO;
import unicam.java.idsproject.controller.DTO.request.CreaHackathonRequest;
import unicam.java.idsproject.controller.DTO.request.InviaSegnalazioneRequest;
import unicam.java.idsproject.logic.service.GestoreHackathon;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/hackathon")
public class HackathonController {
    @Autowired
    private GestoreHackathon gestoreHackathon;
    @Autowired
    private DTOMapper dtoMapper;

    @PostMapping("/crea")
    public ResponseEntity<String> creaHackathon(@RequestParam Long idOrganizzatore, @Validated @RequestBody CreaHackathonRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(gestoreHackathon.creaHackathon(idOrganizzatore, request));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/visualizza")
    public ResponseEntity<?> visualizzaHackathon() {
        try {
            List<HackathonDTO> hackathon = gestoreHackathon.visualizzaHackathon().stream()
                    .map(dtoMapper::toHackathonDTO)
                    .toList();
            return ResponseEntity.ok(hackathon);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PutMapping("/{idHackathon}/vincitore")
    public ResponseEntity<String> proclamaVincitore(@PathVariable Long idHackathon, @RequestParam Long idOrganizzatore, @RequestParam Long idTeam) {
        try{
            return ResponseEntity.ok(gestoreHackathon.proclamaVincitore(idOrganizzatore, idHackathon, idTeam));
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // POST /api/hackathon/1/premio?idOrganizzatore=1
    @PostMapping("/{idHackathon}/premio")
    public ResponseEntity<String> emettiPremio(@PathVariable Long idHackathon, @RequestParam Long idOrganizzatore) {
        try{
            return ResponseEntity.ok(gestoreHackathon.emettiPremio(idOrganizzatore, idHackathon));
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // POST /api/hackathon/1/mentori?idOrganizzatore=1&nomeUtente=cverdi
    @PostMapping("/{idHackathon}/mentori")
    public ResponseEntity<String> aggiungiMentore(@PathVariable Long idHackathon, @RequestParam Long idOrganizzatore, @RequestParam String nomeUtente) {
        try{
            return ResponseEntity.ok(gestoreHackathon.aggiungiMentore(idOrganizzatore, idHackathon, nomeUtente));
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // POST /api/hackathon/1/segnalazioni?idMentore=3
    @PostMapping("/{idHackathon}/segnalazioni")
    public ResponseEntity<String> inviaSegnalazione(@PathVariable Long idHackathon, @RequestParam Long idMentore, @Validated @RequestBody InviaSegnalazioneRequest request) {
        try{
            return ResponseEntity.ok(gestoreHackathon.inviaSegnalazione(idMentore, idHackathon, request));
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // GET /api/hackathon/1/segnalazioni?idOrganizzatore=1
    @GetMapping("/{idHackathon}/segnalazioni")
    public ResponseEntity<List<SegnalazioneDTO>> visualizzaSegnalazioni(@PathVariable Long idHackathon, @RequestParam Long idOrganizzatore) {
        List<SegnalazioneDTO> segnalazioni = null;
        try {
            segnalazioni = gestoreHackathon.visualizzaSegnalazioni(idOrganizzatore, idHackathon).stream()
                    .map(dtoMapper::toSegnalazioneDTO)
                    .toList();
            return ResponseEntity.ok(segnalazioni);
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(segnalazioni);
        }
    }
}