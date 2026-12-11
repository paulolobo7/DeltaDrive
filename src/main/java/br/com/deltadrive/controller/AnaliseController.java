package br.com.deltadrive.controller;

import br.com.deltadrive.dto.response.Degradacao;
import br.com.deltadrive.dto.response.Delta;
import br.com.deltadrive.dto.response.ResumoStint;
import br.com.deltadrive.service.AnaliseService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/analises")
@SecurityRequirement(name = "bearer")
@RequiredArgsConstructor
public class AnaliseController {
    private final AnaliseService analises;

    @GetMapping("/degradacao")
    public List<Degradacao> degradacao(@RequestParam Long sessaoId, @RequestParam String piloto) {
        return analises.degradacao(sessaoId, piloto);
    }

    @GetMapping("/delta")
    public Delta delta(@RequestParam Long sessaoId, @RequestParam String a, @RequestParam String b) {
        return analises.delta(sessaoId, a, b);
    }

    @GetMapping("/stints/{id}")
    public ResumoStint resumo(@PathVariable Long id) {
        return analises.resumo(id);
    }
}
