package br.com.deltadrive.dto.request;

import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;

public record SetupRequest(
        @Digits(integer = 3, fraction = 2) BigDecimal asaDianteiraGraus,
        @Digits(integer = 3, fraction = 2) BigDecimal asaTraseiraGraus,
        @Digits(integer = 3, fraction = 2) BigDecimal alturaDianteiraMm,
        @Digits(integer = 3, fraction = 2) BigDecimal alturaTraseiraMm,
        @Digits(integer = 3, fraction = 2) BigDecimal pressaoPneusPsi,
        @Digits(integer = 3, fraction = 2) BigDecimal combustivelKg) {}
