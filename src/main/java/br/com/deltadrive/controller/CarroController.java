package br.com.deltadrive.controller;

import br.com.deltadrive.dto.request.CarroRequest;
import br.com.deltadrive.dto.response.CarroResponse;
import br.com.deltadrive.dto.response.PaginaResponse;
import br.com.deltadrive.service.CarroService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SecurityRequirement(name = "bearer")
@RestController
@RequestMapping("/api/v1/carros")
public class CarroController extends CadastroController<CarroRequest, CarroResponse, CarroService> {

    public CarroController(CarroService service) {
        super(service);
    }

    @GetMapping
    public PaginaResponse<CarroResponse> listar(
            @RequestParam(required = false) Long equipeId,
            @RequestParam(required = false) Short temporada,
            @PageableDefault(size = 20, sort = "id") Pageable pagina) {
        return service.filtrar(equipeId, temporada, pagina);
    }
}
