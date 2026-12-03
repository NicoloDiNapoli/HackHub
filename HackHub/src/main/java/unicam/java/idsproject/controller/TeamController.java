package unicam.java.idsproject.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import unicam.java.idsproject.controller.DTO.request.CreaTeamRequest;
import unicam.java.idsproject.logic.service.interfacce.IGestoreRegistrazione;
import unicam.java.idsproject.logic.service.interfacce.IGestoreTeam;

@Validated
@RestController
@RequestMapping("/api/team")
public class TeamController {
    @Autowired
    private IGestoreTeam gestoreTeam;
    @Autowired
    private IGestoreRegistrazione gestoreRegistrazione;

    @PostMapping
    public ResponseEntity<String> creaTeam(@RequestParam Long idCreatore, @Validated @RequestBody CreaTeamRequest request) {
        try{
            return ResponseEntity.ok(gestoreTeam.creaTeam(idCreatore, request));
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PostMapping("/{idTeam}/iscrizioni/{idHackathon}")
    public ResponseEntity<String> iscriviTeam(@PathVariable Long idTeam, @PathVariable Long idHackathon) {
        try{
            return ResponseEntity.ok(gestoreRegistrazione.iscriviTeam(idHackathon, idTeam));
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
