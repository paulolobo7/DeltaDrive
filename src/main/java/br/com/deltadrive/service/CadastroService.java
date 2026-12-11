package br.com.deltadrive.service;

import br.com.deltadrive.dto.response.PaginaResponse;
import br.com.deltadrive.exception.RecursoNaoEncontradoException;
import br.com.deltadrive.repository.CadastroRepository;
import java.util.function.Supplier;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public abstract class CadastroService<E, Entrada, Saida> {
    private final CadastroRepository<E> repositorio;
    private final Supplier<E> fabrica;

    protected CadastroService(CadastroRepository<E> repositorio, Supplier<E> fabrica) {
        this.repositorio = repositorio;
        this.fabrica = fabrica;
    }

    protected abstract void preencher(E entidade, Entrada dados);
    protected abstract Saida resposta(E entidade);

    public PaginaResponse<Saida> listar(Specification<E> filtro, Pageable pagina) {
        return PaginaResponse.de(repositorio.findAll(filtro, pagina).map(this::resposta));
    }

    private E buscar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cadastro", id));
    }

    public Saida consultar(Long id) {
        return resposta(buscar(id));
    }

    @Transactional
    public Saida criar(Entrada dados) {
        E entidade = fabrica.get();
        preencher(entidade, dados);
        return resposta(repositorio.saveAndFlush(entidade));
    }

    @Transactional
    public Saida atualizar(Long id, Entrada dados) {
        E entidade = buscar(id);
        preencher(entidade, dados);
        repositorio.flush();
        return resposta(entidade);
    }

    @Transactional
    public void excluir(Long id) {
        repositorio.delete(buscar(id));
        repositorio.flush();
    }
}
