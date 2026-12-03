package unicam.java.idsproject.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import unicam.java.idsproject.controller.DTO.CallDTO;
import unicam.java.idsproject.controller.DTO.DTOMapper;
import unicam.java.idsproject.controller.DTO.RichiestaSupportoDTO;
import unicam.java.idsproject.controller.DTO.request.InviaRichiestSupportoRequest;
import unicam.java.idsproject.controller.DTO.request.ProponiCallRequest;
import unicam.java.idsproject.logic.service.interfacce.IGestoreCall;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/call")
public class CallController {

    @Autowired
    private IGestoreCall gestoreCall;
    @Autowired
    private DTOMapper dtoMapper;

    @PostMapping("/hackathon/{idHackathon}/team/{idTeam}/richieste")
    public ResponseEntity<String> inviaRichiestaSupporto(@PathVariable Long idHackathon,
                                                         @PathVariable Long idTeam,
                                                         @Validated @RequestBody InviaRichiestSupportoRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(gestoreCall.inviaRichiestaSupporto(idTeam, idHackathon, request));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/hackathon/{idHackathon}/richieste")
    public ResponseEntity<?> visualizzaRichieste(@PathVariable Long idHackathon,
                                                 @RequestParam Long idMentore) {
        try {
            List<RichiestaSupportoDTO> richieste = gestoreCall.visualizzaRichieste(idMentore, idHackathon).stream()
                    .map(dtoMapper::toRichiestaSupportoDTO)
                    .toList();
            return ResponseEntity.ok(richieste);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PostMapping("/richieste/{idRichiesta}/proposta")
    public ResponseEntity<String> proponiCall(@PathVariable Long idRichiesta,
                                              @RequestParam Long idMentore,
                                              @Validated @RequestBody ProponiCallRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(gestoreCall.proponiCall(idRichiesta, idMentore, request));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/hackathon/{idHackathon}/team/{idTeam}")
    public ResponseEntity<?> visualizzaCallProposte(@PathVariable Long idHackathon,
                                                    @PathVariable Long idTeam) {
        try {
            List<CallDTO> call = gestoreCall.visualizzaCall(idTeam, idHackathon).stream()
                    .map(dtoMapper::toCallDTO)
                    .toList();
            return ResponseEntity.ok(call);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PutMapping("/{idCall}")
    public ResponseEntity<String> gestisciCall(@PathVariable Long idCall,
                                               @RequestParam Long idUtente,
                                               @RequestParam boolean scelta) {
        try {
            return ResponseEntity.ok(gestoreCall.gestisciCall(idCall, idUtente, scelta));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
