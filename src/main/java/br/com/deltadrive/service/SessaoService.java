package br.com.deltadrive.service;

import br.com.deltadrive.dto.request.SessaoRequest;
import br.com.deltadrive.dto.response.PaginaResponse;
import br.com.deltadrive.dto.response.SessaoResponse;
import br.com.deltadrive.entity.Sessao;
import br.com.deltadrive.exception.RecursoNaoEncontradoException;
import br.com.deltadrive.repository.EventoRepository;
import br.com.deltadrive.repository.SessaoRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class SessaoService extends CadastroService<Sessao, SessaoRequest, SessaoResponse> {
    private final EventoRepository referencias;

    public SessaoService(SessaoRepository repositorio, EventoRepository referencias) {
        super(repositorio, Sessao::new);
        this.referencias = referencias;
    }

    @Override
    protected void preencher(Sessao entidade, SessaoRequest dados) {
        entidade.setEvento(referencias.findById(dados.eventoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento", dados.eventoId())));
        entidade.setTipo(dados.tipo());
        entidade.setInicio(dados.inicio());
        entidade.setTemperaturaArC(dados.temperaturaArC());
        entidade.setTemperaturaPistaC(dados.temperaturaPistaC());
        entidade.setChuva(dados.chuva());
    }

    @Override
    protected SessaoResponse resposta(Sessao entidade) {
        return new SessaoResponse(
                entidade.getId(),
                entidade.getEvento().getId(),
                entidade.getTipo(),
                entidade.getInicio(),
                entidade.getTemperaturaArC(),
                entidade.getTemperaturaPistaC(),
                entidade.isChuva());
    }

    public PaginaResponse<SessaoResponse> filtrar(
            Long eventoId,
            String tipo,
            Pageable pagina) {
        return listar((raiz, consulta, cb) -> {
            var filtros = new ArrayList<Predicate>();
            if (eventoId != null) {
                filtros.add(cb.equal(raiz.get("evento").get("id"), eventoId));
            }
            if (tipo != null) {
                filtros.add(cb.equal(raiz.get("tipo"), tipo));
            }
            return cb.and(filtros.toArray(Predicate[]::new));
        }, pagina);
    }
}
