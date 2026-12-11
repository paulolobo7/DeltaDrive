package br.com.deltadrive.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CompostoPneuRequest(
        @NotBlank @Pattern(regexp = "C[1-5]|INTER|WET") String codigo,
        @NotBlank @Pattern(regexp = "SECO|CHUVA") String categoria) {
}
