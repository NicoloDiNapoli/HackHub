package unicam.java.idsproject.controller;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import unicam.java.idsproject.controller.DTO.DTOMapper;
import unicam.java.idsproject.controller.DTO.InvitoDTO;
import unicam.java.idsproject.logic.service.GestoreInvito;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/inviti")
public class InvitoController {
    @Autowired
    private GestoreInvito gestoreInvito;
    @Autowired
    private DTOMapper dtoMapper;

    @PostMapping
    public ResponseEntity<String> invitaUtente(@RequestParam String nomeUtente, @RequestParam Long idTeam) {
        try{
            return ResponseEntity.ok(gestoreInvito.invitaUtente(nomeUtente, idTeam));
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<InvitoDTO>> visualizzaInviti(@RequestParam Long idUtente) {
        List<InvitoDTO> inviti = null;
        try {
            inviti = gestoreInvito.visualizzaInviti(idUtente).stream()
                    .map(dtoMapper::toInvitoDTO)
                    .toList();

            return ResponseEntity.ok(inviti);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(inviti);
        }
    }

    @PutMapping("/{idInvito}")
    public ResponseEntity<String> gestisciInvito(@PathVariable Long idInvito, @RequestParam Long idUtente, @RequestParam boolean scelta) {
        try{
            return ResponseEntity.ok(gestoreInvito.gestisciInvito(idInvito, idUtente, scelta));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }

    }
}