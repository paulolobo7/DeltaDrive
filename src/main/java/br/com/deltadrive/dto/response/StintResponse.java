package br.com.deltadrive.dto.response;

import br.com.deltadrive.entity.Stint;

public record StintResponse(Long id, Long sessaoId, Long pilotoId, Long carroId, Long compostoId,
                            Short numeroStint, Short idadePneuSaida) {
    public static StintResponse de(Stint s) {
        return new StintResponse(s.getId(), s.getSessao().getId(), s.getPiloto().getId(),
                s.getCarro().getId(), s.getComposto().getId(), s.getNumeroStint(), s.getIdadePneuSaida());
    }
}
