package br.com.deltadrive.controller;

import br.com.deltadrive.dto.request.*;
import br.com.deltadrive.dto.response.*;
import br.com.deltadrive.service.PistaService;
import br.com.deltadrive.service.PitStopService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@SecurityRequirement(name = "bearer")
@RequiredArgsConstructor
public class PistaController {
    private final PistaService pista;
    private final PitStopService paradas;

    @GetMapping("/sessoes/{id}/stints")
    public PaginaResponse<StintResponse> stints(@PathVariable Long id,
            @PageableDefault(size = 20, sort = "id") Pageable pagina) {
        return pista.listarStints(id, pagina);
    }

    @PostMapping("/stints")
    @PreAuthorize("hasAnyRole('ENGENHEIRO','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public StintResponse abrir(@Valid @RequestBody StintRequest dados) {
        return pista.abrir(dados);
    }

    @GetMapping("/sessoes/{id}/voltas")
    public PaginaResponse<VoltaResponse> voltas(@PathVariable Long id,
            @RequestParam(required = false) String piloto, @RequestParam(required = false) String composto,
            @RequestParam(required = false) Boolean valida,
            @PageableDefault(size = 20, sort = {"numeroVolta", "id"}) Pageable pagina) {
        return pista.listarVoltas(id, piloto, composto, valida, pagina);
    }

    @PostMapping("/stints/{id}/voltas")
    @PreAuthorize("hasAnyRole('ENGENHEIRO','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public VoltaResponse registrar(@PathVariable Long id, @Valid @RequestBody VoltaRequest dados) {
        return pista.registrar(id, dados);
    }

    @PostMapping("/pit-stops")
    @PreAuthorize("hasAnyRole('ENGENHEIRO','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public StintResponse parar(@Valid @RequestBody PitStopRequest dados) {
        return paradas.registrar(dados);
    }

    @GetMapping("/sessoes/{id}/setups/{carroId}")
    public SetupResponse setup(@PathVariable Long id, @PathVariable Long carroId) {
        return pista.consultarSetup(id, carroId);
    }

    @PutMapping("/sessoes/{id}/setups/{carroId}")
    @PreAuthorize("hasAnyRole('ENGENHEIRO','ADMIN')")
    public SetupResponse ajustar(@PathVariable Long id, @PathVariable Long carroId,
                                @Valid @RequestBody SetupRequest dados) {
        return pista.salvarSetup(id, carroId, dados);
    }

    @GetMapping("/eventos/{id}/alocacoes")
    public PaginaResponse<AlocacaoResponse> alocacoes(@PathVariable Long id,
            @RequestParam(required = false) String piloto, Pageable pagina) {
        return pista.listarAlocacoes(id, piloto, pagina);
    }
}
