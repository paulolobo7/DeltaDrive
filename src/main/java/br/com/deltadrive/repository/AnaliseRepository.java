package br.com.deltadrive.repository;

import br.com.deltadrive.dto.response.Degradacao;
import br.com.deltadrive.dto.response.MelhorVolta;
import br.com.deltadrive.dto.response.ResumoStint;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class AnaliseRepository {
    private final JdbcClient banco;

    public List<Degradacao> degradacao(Long sessaoId, String piloto) {
        // A idade avança também nas voltas descartadas. A origem do eixo não altera a inclinação.
        return banco.sql("""
                SELECT s.id AS stint_id, c.codigo AS composto, count(v.id) AS voltas_validas,
                       CASE WHEN count(v.id) >= 3 THEN
                           regr_slope(v.tempo_volta_ms, s.idade_pneu_saida::integer + v.numero_volta)
                       END AS degradacao_ms_por_volta,
                       avg(v.tempo_volta_ms) AS tempo_medio_ms
                FROM stint s
                JOIN piloto p ON p.id = s.piloto_id
                JOIN composto_pneu c ON c.id = s.composto_id
                LEFT JOIN vw_volta v ON v.stint_id = s.id AND v.valida AND NOT v.pit_in AND NOT v.pit_out
                WHERE s.sessao_id = ? AND p.sigla = ?
                GROUP BY s.id, c.codigo ORDER BY s.numero_stint
                """).params(sessaoId, piloto).query(Degradacao.class).list();
    }

    public Optional<ResumoStint> resumo(Long id) {
        return banco.sql("""
                SELECT s.id AS stint_id, count(v.id) AS voltas_validas, avg(v.tempo_volta_ms) AS tempo_medio_ms,
                       stddev_pop(v.tempo_volta_ms) AS desvio_padrao_ms, min(v.tempo_volta_ms) AS melhor_volta_ms
                FROM stint s
                LEFT JOIN vw_volta v ON v.stint_id = s.id AND v.valida AND NOT v.pit_in AND NOT v.pit_out
                WHERE s.id = ? GROUP BY s.id
                """).param(id).query(ResumoStint.class).optional();
    }

    public Optional<MelhorVolta> melhor(Long sessaoId, String piloto) {
        return banco.sql("""
                SELECT p.sigla AS piloto, v.numero_volta, v.tempo_volta_ms, v.setor1_ms, v.setor2_ms, v.setor3_ms
                FROM vw_volta v JOIN stint s ON s.id = v.stint_id JOIN piloto p ON p.id = s.piloto_id
                WHERE s.sessao_id = ? AND p.sigla = ? AND v.valida AND NOT v.pit_in AND NOT v.pit_out
                ORDER BY v.tempo_volta_ms, v.numero_volta, v.id LIMIT 1
                """).params(sessaoId, piloto).query(MelhorVolta.class).optional();
    }
}
