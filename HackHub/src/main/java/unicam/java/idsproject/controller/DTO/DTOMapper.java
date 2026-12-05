package unicam.java.idsproject.controller.DTO;

import org.springframework.stereotype.Component;
import unicam.java.idsproject.model.entita.*;

@Component
public class DTOMapper {

    public InvitoDTO toInvitoDTO(Invito invito) {
        InvitoDTO invitoDTO = new InvitoDTO();
        invitoDTO.setIdInvito(invito.getIdInvito());
        invitoDTO.setNomeTeam(invito.getTeam().getNome());
        return invitoDTO;
    }

    public CallDTO toCallDTO(Call call) {
        CallDTO callDTO = new CallDTO();
        callDTO.setIdCall(call.getIdCall());
        callDTO.setData(call.getData());
        callDTO.setLink(call.getLink());
        return callDTO;
    }

    public RichiestaSupportoDTO toRichiestaSupportoDTO(RichiestaSupporto richiestaSupporto) {
        RichiestaSupportoDTO richiestaSupportoDTO = new RichiestaSupportoDTO();
        richiestaSupportoDTO.setIdRichiesta(richiestaSupporto.getIdRichiesta());
        richiestaSupportoDTO.setNomeTeam(richiestaSupporto.getRegistrazione().getTeam().getNome());
        richiestaSupportoDTO.setDataInvio(richiestaSupporto.getDataInvio());
        richiestaSupportoDTO.setStato(richiestaSupporto.getStato());
        richiestaSupportoDTO.setDescrizione(richiestaSupporto.getDescrizione());
        return richiestaSupportoDTO;
    }

    public SottomissioneDTO toSottomissioneDTO(Sottomissione sottomissione) {
        SottomissioneDTO sottomissioneDTO = new SottomissioneDTO();
        sottomissioneDTO.setIdSottomissione(sottomissione.getIdSottomissione());
        sottomissioneDTO.setNomeHackathon(sottomissione.getRegistrazione().getHackathon().getNome());
        sottomissioneDTO.setNomeTeam(sottomissione.getRegistrazione().getTeam().getNome());
        sottomissioneDTO.setTitolo(sottomissione.getTitolo());
        sottomissioneDTO.setLinkGit(sottomissione.getLinkGit());
        if (sottomissione.getValutazione() != null) {
            sottomissioneDTO.setVoto(sottomissione.getValutazione().getVoto());
            sottomissioneDTO.setGiudizio(sottomissione.getValutazione().getGiudizio());
        }
        return sottomissioneDTO;
    }

    public SegnalazioneDTO toSegnalazioneDTO(SegnalazioneViolazione segnalazioneViolazione) {
        SegnalazioneDTO segnalazioneDTO = new SegnalazioneDTO();
        segnalazioneDTO.setIdSegnalazione(segnalazioneViolazione.getIdSegnalazione());
        segnalazioneDTO.setDescrizione(segnalazioneViolazione.getDescrizione());
        segnalazioneDTO.setDataInvio(segnalazioneViolazione.getDataInvio());
        segnalazioneDTO.setNomeTeam(segnalazioneViolazione.getRegistrazione().getTeam().getNome());
        return segnalazioneDTO;
    }

    public HackathonDTO toHackathonDTO(Hackathon hackathon) {
        HackathonDTO hackathonDTO = new HackathonDTO();
        hackathonDTO.setIdHackathon(hackathon.getIdHackathon());
        hackathonDTO.setNome(hackathon.getNome());
        hackathonDTO.setLuogo(hackathon.getLuogo());
        hackathonDTO.setRegolamento(hackathon.getRegolamento());
        hackathonDTO.setScadenzaIscrizioni(hackathon.getScadenzaIscrizioni());
        hackathonDTO.setDataInizio(hackathon.getDataInizio());
        hackathonDTO.setDataFine(hackathon.getDataFine());
        return hackathonDTO;
    }
}
