package br.com.deltadrive.controller;

import br.com.deltadrive.dto.response.CadastroResponse;
import br.com.deltadrive.service.CadastroService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

public abstract class CadastroController<Entrada, Saida extends CadastroResponse,
        S extends CadastroService<?, Entrada, Saida>> {
    protected final S service;

    protected CadastroController(S service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public Saida consultar(@PathVariable Long id) {
        return service.consultar(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Saida> criar(@Valid @RequestBody Entrada dados) {
        Saida resposta = service.criar(dados);
        var local = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}").buildAndExpand(resposta.id()).toUri();
        return ResponseEntity.created(local).body(resposta);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Saida atualizar(@PathVariable Long id, @Valid @RequestBody Entrada dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
