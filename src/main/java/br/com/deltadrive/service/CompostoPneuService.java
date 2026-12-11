package br.com.deltadrive.service;

import br.com.deltadrive.dto.request.CompostoPneuRequest;
import br.com.deltadrive.dto.response.CompostoPneuResponse;
import br.com.deltadrive.entity.CompostoPneu;
import br.com.deltadrive.repository.CompostoPneuRepository;
import org.springframework.stereotype.Service;

@Service
public class CompostoPneuService extends CadastroService<CompostoPneu, CompostoPneuRequest, CompostoPneuResponse> {

    public CompostoPneuService(CompostoPneuRepository repositorio) {
        super(repositorio, CompostoPneu::new);
    }

    @Override
    protected void preencher(CompostoPneu entidade, CompostoPneuRequest dados) {
        entidade.setCodigo(dados.codigo());
        entidade.setCategoria(dados.categoria());
    }

    @Override
    protected CompostoPneuResponse resposta(CompostoPneu entidade) {
        return new CompostoPneuResponse(
                entidade.getId(),
                entidade.getCodigo(),
                entidade.getCategoria());
    }
}
