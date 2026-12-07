package unicam.java.idsproject.logic.service.interfacce;

import unicam.java.idsproject.controller.DTO.request.CreaTeamRequest;

/**
 * Contratto per la gestione dei team.
 */
public interface IGestoreTeam {

    /**
     * Crea un nuovo team assegnando come primo membro l'utente creatore
     * e invitando gli utenti indicati nella richiesta.
     *
     * @param idCreatore identificativo dell'utente che crea il team
     * @param request    richiesta con nome del team, coordinate di pagamento e nomi utente da invitare
     * @return messaggio di esito dell'operazione
     * @throws IllegalArgumentException se il nome del team esiste già, il creatore ha già un team
     *                                  o le coordinate di pagamento sono vuote
     */
    String creaTeam(Long idCreatore, CreaTeamRequest request);
}