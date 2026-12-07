package unicam.java.idsproject.logic.service.interfacce;

import unicam.java.idsproject.controller.DTO.request.AccessoRequest;
import unicam.java.idsproject.controller.DTO.request.RegistrazioneRequest;

/**
 * Contratto per la gestione degli utenti: accesso e registrazione.
 */
public interface IGestoreUtente {

    /**
     * Autentica un utente verificando nome utente e password.
     *
     * @param request richiesta con nome utente e password
     * @return messaggio di esito dell'operazione
     * @throws IllegalArgumentException se i campi sono mancanti, l'utente non esiste
     *                                  o la password è errata
     */
    String accedi(AccessoRequest request);

    /**
     * Registra un nuovo utente nel sistema, memorizzando la password in forma codificata.
     *
     * @param request richiesta con nome utente, nome, cognome, email e password
     * @return messaggio di esito dell'operazione
     * @throws IllegalArgumentException se email o password non sono valide, oppure
     *                                  nome utente o email sono già in uso
     */
    String registrati(RegistrazioneRequest request);
}
