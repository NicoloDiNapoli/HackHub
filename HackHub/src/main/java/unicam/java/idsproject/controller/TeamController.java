package unicam.java.idsproject.controller;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import unicam.java.idsproject.controller.DTO.request.CreaTeamRequest;
import unicam.java.idsproject.logic.service.GestoreRegistrazione;
import unicam.java.idsproject.logic.service.GestoreTeam;

@Validated
@RestController
@RequestMapping("/api/team")
@AllArgsConstructor
public class TeamController {
    @Autowired
    private final GestoreTeam gestoreTeam;
    @Autowired
    private final GestoreRegistrazione gestoreRegistrazione;

    // POST /api/team?idCreatore=1
    @PostMapping
    public ResponseEntity<String> creaTeam(@RequestParam Long idCreatore, @Validated @RequestBody CreaTeamRequest request) {
        try{
            return ResponseEntity.ok(gestoreTeam.creaTeam(idCreatore, request));
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // POST /api/team/{idTeam}/iscrizioni/{idHackathon}
    @PostMapping("/{idTeam}/iscrizioni/{idHackathon}")
    public ResponseEntity<String> iscriviTeam(@PathVariable Long idTeam, @PathVariable Long idHackathon) {
        try{
            return ResponseEntity.ok(gestoreRegistrazione.iscriviTeam(idHackathon, idTeam));
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
