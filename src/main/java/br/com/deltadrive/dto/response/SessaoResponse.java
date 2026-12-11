package br.com.deltadrive.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record SessaoResponse(
        Long id,
        Long eventoId,
        String tipo,
        OffsetDateTime inicio,
        BigDecimal temperaturaArC,
        BigDecimal temperaturaPistaC,
        boolean chuva) implements CadastroResponse {
}
