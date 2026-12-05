package unicam.java.idsproject.logic.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import unicam.java.idsproject.controller.DTO.request.CreaTeamRequest;
import unicam.java.idsproject.logic.service.interfacce.IGestoreInvito;
import unicam.java.idsproject.logic.service.interfacce.IGestoreTeam;
import unicam.java.idsproject.model.repository.TeamRepository;
import unicam.java.idsproject.model.repository.UtenteRegistratoRepository;
import unicam.java.idsproject.model.entita.Team;
import unicam.java.idsproject.model.entita.UtenteRegistrato;
import java.util.List;

@Service
public class GestoreTeam implements IGestoreTeam {
    @Autowired
    private UtenteRegistratoRepository utenteRegistratoRepository;
    @Autowired
    private TeamRepository teamRepository;
    @Autowired
    private IGestoreInvito gestoreInvito;

    @Override
    @Transactional
    public String creaTeam(Long idCreatore, CreaTeamRequest request) {
        Team team = teamRepository.cercaTeamByNome(request.getNomeTeam());
        if(team != null)
            throw new IllegalArgumentException("Errore, nomeTeam già esistente");

        UtenteRegistrato creatore = utenteRegistratoRepository.cercaUtenteId(idCreatore);
        if(creatore.getTeam() != null)
            throw new IllegalArgumentException("Errore, utente ha già un team");

        if(request.getCoordinatePagamento() == null || request.getCoordinatePagamento().isBlank())
            throw new IllegalArgumentException("Errore, coordinate pagamento vuote");

        List<UtenteRegistrato> invitati = utenteRegistratoRepository.cercaUtentiByNomeUtente(request.getNomiUtenti());

        team = new Team(request.getNomeTeam());
        team.setCoordinatePagamento(request.getCoordinatePagamento());
        teamRepository.save(team);

        creatore.setTeam(team);
        utenteRegistratoRepository.save(creatore);

        for(UtenteRegistrato invitato : invitati)
            gestoreInvito.invitaUtente(invitato.getNomeUtente(), team.getIdTeam());

        return "Team creato con successo con id: " + team.getIdTeam();
    }



 }