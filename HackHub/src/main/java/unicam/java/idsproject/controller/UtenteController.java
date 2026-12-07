package unicam.java.idsproject.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import unicam.java.idsproject.controller.DTO.request.AccessoRequest;
import unicam.java.idsproject.controller.DTO.request.RegistrazioneRequest;
import unicam.java.idsproject.logic.service.interfacce.IGestoreUtente;

@Validated
@RestController
@RequestMapping("/api/utenti")
public class UtenteController {
    @Autowired
    private IGestoreUtente gestoreUtente;

    @PostMapping("/accesso")
    public ResponseEntity<String> accedi(@Validated @RequestBody AccessoRequest request ){
        try {
            return ResponseEntity.ok(gestoreUtente.accedi(request));
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PostMapping("/registrazione")
    public ResponseEntity<String> registrazione(@Validated @RequestBody RegistrazioneRequest request) {
        try{
            return ResponseEntity.ok(gestoreUtente.registrati(request));
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
