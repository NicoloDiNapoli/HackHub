package unicam.java.idsproject.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import unicam.java.idsproject.controller.DTO.DTOMapper;
import unicam.java.idsproject.controller.DTO.SottomissioneDTO;
import unicam.java.idsproject.controller.DTO.request.InviaSottomissioneRequest;
import unicam.java.idsproject.controller.DTO.request.ValutaSottomissioneRequest;
import unicam.java.idsproject.logic.service.interfacce.IGestoreSottomissione;
import unicam.java.idsproject.logic.service.interfacce.IGestoreValutazione;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/sottomissioni")
public class SottomissioneController {

    @Autowired
    private IGestoreSottomissione gestoreSottomissione;
    @Autowired
    private IGestoreValutazione gestoreValutazione;
    @Autowired
    private DTOMapper dtoMapper;

    @PostMapping("/hackathon/{idHackathon}/team/{idTeam}")
    public ResponseEntity<String> inviaSottomissione(@PathVariable Long idHackathon,
                                                     @PathVariable Long idTeam,
                                                     @Validated @RequestBody InviaSottomissioneRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(gestoreSottomissione.inviaSottomissione(idTeam, idHackathon, request));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PutMapping("/hackathon/{idHackathon}/team/{idTeam}/valutazione")
    public ResponseEntity<String> valutaSottomissione(@PathVariable Long idHackathon,
                                                      @PathVariable Long idTeam,
                                                      @RequestParam Long idGiudice,
                                                      @Validated @RequestBody ValutaSottomissioneRequest request) {
        try {
            return ResponseEntity.ok(gestoreValutazione.valutaSottomissione(idHackathon, idTeam, idGiudice, request));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/visualizza")
    public ResponseEntity<?> visualizzaSottomissioni(@RequestParam Long idUtente) {
        try {
            List<SottomissioneDTO> sottomissioni = gestoreSottomissione.visualizzaSottomissioni(idUtente).stream()
                    .map(dtoMapper::toSottomissioneDTO)
                    .toList();
            return ResponseEntity.ok(sottomissioni);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
