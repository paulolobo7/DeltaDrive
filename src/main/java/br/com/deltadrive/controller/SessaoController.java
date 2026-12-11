package br.com.deltadrive.controller;

import br.com.deltadrive.dto.request.SessaoRequest;
import br.com.deltadrive.dto.response.PaginaResponse;
import br.com.deltadrive.dto.response.SessaoResponse;
import br.com.deltadrive.service.SessaoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SecurityRequirement(name = "bearer")
@RestController
@RequestMapping("/api/v1/sessoes")
public class SessaoController extends CadastroController<SessaoRequest, SessaoResponse, SessaoService> {

    public SessaoController(SessaoService service) {
        super(service);
    }

    @GetMapping
    public PaginaResponse<SessaoResponse> listar(
            @RequestParam(required = false) Long eventoId,
            @RequestParam(required = false) String tipo,
            @PageableDefault(size = 20, sort = "id") Pageable pagina) {
        return service.filtrar(eventoId, tipo, pagina);
    }
}
