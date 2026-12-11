package br.com.deltadrive.service;

import br.com.deltadrive.dto.request.CarroRequest;
import br.com.deltadrive.dto.response.CarroResponse;
import br.com.deltadrive.dto.response.PaginaResponse;
import br.com.deltadrive.entity.Carro;
import br.com.deltadrive.exception.RecursoNaoEncontradoException;
import br.com.deltadrive.repository.CarroRepository;
import br.com.deltadrive.repository.EquipeRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class CarroService extends CadastroService<Carro, CarroRequest, CarroResponse> {
    private final EquipeRepository referencias;

    public CarroService(CarroRepository repositorio, EquipeRepository referencias) {
        super(repositorio, Carro::new);
        this.referencias = referencias;
    }

    @Override
    protected void preencher(Carro entidade, CarroRequest dados) {
        entidade.setEquipe(referencias.findById(dados.equipeId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Equipe", dados.equipeId())));
        entidade.setCodigoChassi(dados.codigoChassi());
        entidade.setTemporada(dados.temporada());
    }

    @Override
    protected CarroResponse resposta(Carro entidade) {
        return new CarroResponse(
                entidade.getId(),
                entidade.getEquipe().getId(),
                entidade.getCodigoChassi(),
                entidade.getTemporada());
    }

    public PaginaResponse<CarroResponse> filtrar(
            Long equipeId,
            Short temporada,
            Pageable pagina) {
        return listar((raiz, consulta, cb) -> {
            var filtros = new ArrayList<Predicate>();
            if (equipeId != null) {
                filtros.add(cb.equal(raiz.get("equipe").get("id"), equipeId));
            }
            if (temporada != null) {
                filtros.add(cb.equal(raiz.get("temporada"), temporada));
            }
            return cb.and(filtros.toArray(Predicate[]::new));
        }, pagina);
    }
}
