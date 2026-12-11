package br.com.deltadrive.service;

import br.com.deltadrive.dto.request.PilotoRequest;
import br.com.deltadrive.dto.response.PaginaResponse;
import br.com.deltadrive.dto.response.PilotoResponse;
import br.com.deltadrive.entity.Piloto;
import br.com.deltadrive.entity.PilotoEquipe;
import br.com.deltadrive.repository.PilotoRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class PilotoService extends CadastroService<Piloto, PilotoRequest, PilotoResponse> {

    public PilotoService(PilotoRepository repositorio) {
        super(repositorio, Piloto::new);
    }

    @Override
    protected void preencher(Piloto entidade, PilotoRequest dados) {
        entidade.setNome(dados.nome());
        entidade.setSigla(dados.sigla());
        entidade.setNumero(dados.numero());
        entidade.setNacionalidade(dados.nacionalidade());
        entidade.setDataNascimento(dados.dataNascimento());
    }

    @Override
    protected PilotoResponse resposta(Piloto entidade) {
        return new PilotoResponse(
                entidade.getId(),
                entidade.getNome(),
                entidade.getSigla(),
                entidade.getNumero(),
                entidade.getNacionalidade(),
                entidade.getDataNascimento());
    }

    public PaginaResponse<PilotoResponse> filtrar(
            String nacionalidade,
            Long equipeId,
            Short temporada,
            Pageable pagina) {
        return listar((raiz, consulta, cb) -> {
            var filtros = new ArrayList<Predicate>();
            if (nacionalidade != null) {
                filtros.add(cb.equal(raiz.get("nacionalidade"), nacionalidade));
            }
            if (equipeId != null || temporada != null) {
                var vinculos = consulta.subquery(Long.class);
                var vinculo = vinculos.from(PilotoEquipe.class);
                var criterios = new ArrayList<Predicate>();
                criterios.add(cb.equal(vinculo.get("piloto"), raiz));
                if (equipeId != null) {
                    criterios.add(cb.equal(vinculo.get("id").get("equipeId"), equipeId));
                }
                if (temporada != null) {
                    criterios.add(cb.equal(vinculo.get("id").get("temporada"), temporada));
                }
                vinculos.select(cb.literal(1L)).where(criterios.toArray(Predicate[]::new));
                filtros.add(cb.exists(vinculos));
            }
            return cb.and(filtros.toArray(Predicate[]::new));
        }, pagina);
    }
}
