package unicam.java.idsproject.logic.service;

import lombok.Data;
import unicam.java.idsproject.controller.DTO.request.CreaTeamRequest;
import unicam.java.idsproject.model.repository.TeamRepository;
import unicam.java.idsproject.model.repository.UtenteRegistratoRepository;
import unicam.java.idsproject.model.entita.Invito;
import unicam.java.idsproject.model.entita.Team;
import unicam.java.idsproject.model.entita.UtenteRegistrato;

import java.util.List;

@Data
public class GestoreTeam {

    private final UtenteRegistratoRepository utenteRegistratoRepository;
    private final TeamRepository teamRepository;
    private final GestoreInvito gestoreInvito;

    public String creaTeam(Long idCreatore, CreaTeamRequest request) {
        Team team = teamRepository.cercaTeamByNome(request.getNomeTeam());
        if(team != null)
            throw new IllegalArgumentException("Errore, nomeTeam già esistente");

        UtenteRegistrato creatore = utenteRegistratoRepository.cercaUtenteId(idCreatore);
        if(creatore.getTeam() != null)
            throw new IllegalArgumentException("Errore, utente ha già un team");

        List<UtenteRegistrato> invitati = utenteRegistratoRepository.cercaUtentiByNome(request.getNomiUtenti());

        team = new Team(request.getNomeTeam());
        teamRepository.save(team);

        creatore.setTeam(team);
        utenteRegistratoRepository.save(creatore);

        for(UtenteRegistrato invitato : invitati)
            gestoreInvito.invitaUtente(invitato.getNomeUtente(), team.getIdTeam());

        return "Team creato con successo";
    }



 }