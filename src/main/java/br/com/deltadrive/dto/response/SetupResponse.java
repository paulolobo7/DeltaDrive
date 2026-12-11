package br.com.deltadrive.dto.response;

import br.com.deltadrive.entity.Setup;
import java.math.BigDecimal;

public record SetupResponse(Long sessaoId, Long carroId, BigDecimal asaDianteiraGraus,
                            BigDecimal asaTraseiraGraus, BigDecimal alturaDianteiraMm,
                            BigDecimal alturaTraseiraMm, BigDecimal pressaoPneusPsi, BigDecimal combustivelKg) {
    public static SetupResponse de(Setup s) {
        return new SetupResponse(s.getSessao().getId(), s.getCarro().getId(), s.getAsaDianteiraGraus(),
                s.getAsaTraseiraGraus(), s.getAlturaDianteiraMm(), s.getAlturaTraseiraMm(),
                s.getPressaoPneusPsi(), s.getCombustivelKg());
    }
}
