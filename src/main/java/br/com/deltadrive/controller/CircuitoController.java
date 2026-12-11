package br.com.deltadrive.controller;

import br.com.deltadrive.dto.request.CircuitoRequest;
import br.com.deltadrive.dto.response.CircuitoResponse;
import br.com.deltadrive.dto.response.PaginaResponse;
import br.com.deltadrive.service.CircuitoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SecurityRequirement(name = "bearer")
@RestController
@RequestMapping("/api/v1/circuitos")
public class CircuitoController extends CadastroController<CircuitoRequest, CircuitoResponse, CircuitoService> {

    public CircuitoController(CircuitoService service) {
        super(service);
    }

    @GetMapping
    public PaginaResponse<CircuitoResponse> listar(
            @PageableDefault(size = 20, sort = "id") Pageable pagina) {
        return service.listar(null, pagina);
    }
}
