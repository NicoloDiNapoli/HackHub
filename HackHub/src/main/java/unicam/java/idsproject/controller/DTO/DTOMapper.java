package unicam.java.idsproject.controller.DTO;

import unicam.java.idsproject.model.entita.Call;
import unicam.java.idsproject.model.entita.Invito;
import unicam.java.idsproject.model.entita.RichiestaSupporto;
import unicam.java.idsproject.model.entita.Sottomissione;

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
        sottomissioneDTO.setFile(sottomissione.getFile());
        sottomissioneDTO.setVoto(sottomissione.getValutazione().getVoto());
        sottomissioneDTO.setGiudizio(sottomissione.getValutazione().getGiudizio());
        return sottomissioneDTO;
    }
}
