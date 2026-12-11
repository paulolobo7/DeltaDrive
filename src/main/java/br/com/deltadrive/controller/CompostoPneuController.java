package br.com.deltadrive.controller;

import br.com.deltadrive.dto.request.CompostoPneuRequest;
import br.com.deltadrive.dto.response.CompostoPneuResponse;
import br.com.deltadrive.dto.response.PaginaResponse;
import br.com.deltadrive.service.CompostoPneuService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SecurityRequirement(name = "bearer")
@RestController
@RequestMapping("/api/v1/compostos")
public class CompostoPneuController extends CadastroController<CompostoPneuRequest, CompostoPneuResponse, CompostoPneuService> {

    public CompostoPneuController(CompostoPneuService service) {
        super(service);
    }

    @GetMapping
    public PaginaResponse<CompostoPneuResponse> listar(
            @PageableDefault(size = 20, sort = "id") Pageable pagina) {
        return service.listar(null, pagina);
    }
}
