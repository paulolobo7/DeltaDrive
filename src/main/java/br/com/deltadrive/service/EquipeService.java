package br.com.deltadrive.service;

import br.com.deltadrive.dto.request.EquipeRequest;
import br.com.deltadrive.dto.response.EquipeResponse;
import br.com.deltadrive.entity.Equipe;
import br.com.deltadrive.repository.EquipeRepository;
import org.springframework.stereotype.Service;

@Service
public class EquipeService extends CadastroService<Equipe, EquipeRequest, EquipeResponse> {

    public EquipeService(EquipeRepository repositorio) {
        super(repositorio, Equipe::new);
    }

    @Override
    protected void preencher(Equipe entidade, EquipeRequest dados) {
        entidade.setNome(dados.nome());
        entidade.setPaisSede(dados.paisSede());
        entidade.setCidadeSede(dados.cidadeSede());
    }

    @Override
    protected EquipeResponse resposta(Equipe entidade) {
        return new EquipeResponse(
                entidade.getId(),
                entidade.getNome(),
                entidade.getPaisSede(),
                entidade.getCidadeSede());
    }
}
