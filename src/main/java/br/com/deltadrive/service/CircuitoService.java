package br.com.deltadrive.service;

import br.com.deltadrive.dto.request.CircuitoRequest;
import br.com.deltadrive.dto.response.CircuitoResponse;
import br.com.deltadrive.entity.Circuito;
import br.com.deltadrive.repository.CircuitoRepository;
import org.springframework.stereotype.Service;

@Service
public class CircuitoService extends CadastroService<Circuito, CircuitoRequest, CircuitoResponse> {

    public CircuitoService(CircuitoRepository repositorio) {
        super(repositorio, Circuito::new);
    }

    @Override
    protected void preencher(Circuito entidade, CircuitoRequest dados) {
        entidade.setNome(dados.nome());
        entidade.setPais(dados.pais());
        entidade.setCidade(dados.cidade());
        entidade.setExtensaoM(dados.extensaoM());
        entidade.setNumeroCurvas(dados.numeroCurvas());
    }

    @Override
    protected CircuitoResponse resposta(Circuito entidade) {
        return new CircuitoResponse(
                entidade.getId(),
                entidade.getNome(),
                entidade.getPais(),
                entidade.getCidade(),
                entidade.getExtensaoM(),
                entidade.getNumeroCurvas());
    }
}
