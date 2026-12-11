package br.com.deltadrive.controller;

import br.com.deltadrive.dto.request.EventoRequest;
import br.com.deltadrive.dto.response.EventoResponse;
import br.com.deltadrive.dto.response.PaginaResponse;
import br.com.deltadrive.service.EventoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SecurityRequirement(name = "bearer")
@RestController
@RequestMapping("/api/v1/eventos")
public class EventoController extends CadastroController<EventoRequest, EventoResponse, EventoService> {

    public EventoController(EventoService service) {
        super(service);
    }

    @GetMapping
    public PaginaResponse<EventoResponse> listar(
            @RequestParam(required = false) Long circuitoId,
            @RequestParam(required = false) Short temporada,
            @PageableDefault(size = 20, sort = "id") Pageable pagina) {
        return service.filtrar(circuitoId, temporada, pagina);
    }
}
