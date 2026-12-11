package br.com.deltadrive.service;

import br.com.deltadrive.dto.request.EventoRequest;
import br.com.deltadrive.dto.response.EventoResponse;
import br.com.deltadrive.dto.response.PaginaResponse;
import br.com.deltadrive.entity.Evento;
import br.com.deltadrive.exception.RecursoNaoEncontradoException;
import br.com.deltadrive.repository.CircuitoRepository;
import br.com.deltadrive.repository.EventoRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class EventoService extends CadastroService<Evento, EventoRequest, EventoResponse> {
    private final CircuitoRepository referencias;

    public EventoService(EventoRepository repositorio, CircuitoRepository referencias) {
        super(repositorio, Evento::new);
        this.referencias = referencias;
    }

    @Override
    protected void preencher(Evento entidade, EventoRequest dados) {
        entidade.setCircuito(referencias.findById(dados.circuitoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Circuito", dados.circuitoId())));
        entidade.setNome(dados.nome());
        entidade.setTemporada(dados.temporada());
        entidade.setDataCorrida(dados.dataCorrida());
    }

    @Override
    protected EventoResponse resposta(Evento entidade) {
        return new EventoResponse(
                entidade.getId(),
                entidade.getCircuito().getId(),
                entidade.getNome(),
                entidade.getTemporada(),
                entidade.getDataCorrida());
    }

    public PaginaResponse<EventoResponse> filtrar(
            Long circuitoId,
            Short temporada,
            Pageable pagina) {
        return listar((raiz, consulta, cb) -> {
            var filtros = new ArrayList<Predicate>();
            if (circuitoId != null) {
                filtros.add(cb.equal(raiz.get("circuito").get("id"), circuitoId));
            }
            if (temporada != null) {
                filtros.add(cb.equal(raiz.get("temporada"), temporada));
            }
            return cb.and(filtros.toArray(Predicate[]::new));
        }, pagina);
    }
}
