package br.com.deltadrive.controller;

import br.com.deltadrive.dto.request.EquipeRequest;
import br.com.deltadrive.dto.response.EquipeResponse;
import br.com.deltadrive.dto.response.PaginaResponse;
import br.com.deltadrive.service.EquipeService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SecurityRequirement(name = "bearer")
@RestController
@RequestMapping("/api/v1/equipes")
public class EquipeController extends CadastroController<EquipeRequest, EquipeResponse, EquipeService> {

    public EquipeController(EquipeService service) {
        super(service);
    }

    @GetMapping
    public PaginaResponse<EquipeResponse> listar(
            @PageableDefault(size = 20, sort = "id") Pageable pagina) {
        return service.listar(null, pagina);
    }
}
