package br.com.deltadrive.controller;

import br.com.deltadrive.dto.request.PilotoRequest;
import br.com.deltadrive.dto.response.PaginaResponse;
import br.com.deltadrive.dto.response.PilotoResponse;
import br.com.deltadrive.service.PilotoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SecurityRequirement(name = "bearer")
@RestController
@RequestMapping("/api/v1/pilotos")
public class PilotoController extends CadastroController<PilotoRequest, PilotoResponse, PilotoService> {

    public PilotoController(PilotoService service) {
        super(service);
    }

    @GetMapping
    public PaginaResponse<PilotoResponse> listar(
            @RequestParam(required = false) String nacionalidade,
            @RequestParam(required = false) Long equipeId,
            @RequestParam(required = false) Short temporada,
            @PageableDefault(size = 20, sort = "id") Pageable pagina) {
        return service.filtrar(nacionalidade, equipeId, temporada, pagina);
    }
}
