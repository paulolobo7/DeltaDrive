package br.com.deltadrive.repository;

import br.com.deltadrive.dto.request.PitStopRequest;
import br.com.deltadrive.exception.ConflitoException;
import br.com.deltadrive.exception.RecursoNaoEncontradoException;
import java.sql.SQLException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PitStopOperacao {
    private final JdbcClient banco;

    public Long registrar(PitStopRequest dados) {
        try {
            return banco.sql("select registrar_pit_stop(?, ?, ?, ?, ?)")
                    .params(dados.stintAtualId(), dados.numeroVolta().intValue(), dados.novoCompostoId(),
                            dados.duracaoParadoMs(), dados.duracaoPitlaneMs())
                    .query(Long.class).single();
        } catch (DataAccessException ex) {
            if (ex.getMostSpecificCause() instanceof SQLException sql) {
                switch (sql.getSQLState()) {
                    case "P0002" -> throw new RecursoNaoEncontradoException("Stint", dados.stintAtualId());
                    case "P1001" -> throw new ConflitoException("Volta inexistente ou parada já registrada");
                    case "P1002" -> throw new ConflitoException("Sem jogo de pneus disponível");
                }
            }
            throw ex;
        }
    }
}
