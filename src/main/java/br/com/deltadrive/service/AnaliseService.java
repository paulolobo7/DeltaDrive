package br.com.deltadrive.service;

import br.com.deltadrive.dto.response.*;
import br.com.deltadrive.exception.RecursoNaoEncontradoException;
import br.com.deltadrive.repository.AnaliseRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnaliseService {
    private final AnaliseRepository analises;

    public List<Degradacao> degradacao(Long sessaoId, String piloto) {
        return analises.degradacao(sessaoId, piloto);
    }

    public ResumoStint resumo(Long id) {
        return analises.resumo(id).orElseThrow(() -> new RecursoNaoEncontradoException("Stint", id));
    }

    private MelhorVolta melhor(Long sessaoId, String piloto) {
        return analises.melhor(sessaoId, piloto).orElseThrow(() ->
                new RecursoNaoEncontradoException("Tempo válido de " + piloto + " na sessão", sessaoId));
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Delta delta(Long sessaoId, String a, String b) {
        var primeira = melhor(sessaoId, a);
        var segunda = melhor(sessaoId, b);
        return new Delta(primeira, segunda, primeira.setor1Ms() - segunda.setor1Ms(),
                primeira.setor2Ms() - segunda.setor2Ms(), primeira.setor3Ms() - segunda.setor3Ms(),
                primeira.tempoVoltaMs() - segunda.tempoVoltaMs());
    }
}
