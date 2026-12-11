package br.com.deltadrive.dto.response;

import br.com.deltadrive.entity.VoltaCalculada;
import java.math.BigDecimal;

public record VoltaResponse(Long id, Long stintId, Short numeroVolta, Integer setor1Ms, Integer setor2Ms,
                            Integer setor3Ms, Integer tempoVoltaMs, BigDecimal velMaxKmh,
                            boolean pitIn, boolean pitOut, boolean valida) {
    public static VoltaResponse de(VoltaCalculada v) {
        return new VoltaResponse(v.getId(), v.getStint().getId(), v.getNumeroVolta(), v.getSetor1Ms(),
                v.getSetor2Ms(), v.getSetor3Ms(), v.getTempoVoltaMs(), v.getVelMaxKmh(),
                v.isPitIn(), v.isPitOut(), v.isValida());
    }
}
