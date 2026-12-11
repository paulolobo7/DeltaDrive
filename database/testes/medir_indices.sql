-- Executar via psql -f em um banco descartável logo após 01_ddl.sql e 02_dml.sql.
\set ON_ERROR_STOP on
\pset pager off
SELECT version();
SELECT indexdef FROM pg_indexes WHERE schemaname = 'public'
    AND tablename IN ('volta', 'stint', 'usuario') ORDER BY tablename, indexname;

DO $$
BEGIN
    IF to_regclass('idx_volta_entrada_boxes') IS NOT NULL
       OR to_regclass('idx_volta_stint_tempo') IS NOT NULL THEN
        RAISE EXCEPTION 'A medição requer uma base de teste anterior ao script 03.';
    END IF;
END;
$$;

-- 500 cenários independentes com seis pilotos da carga de exemplo e 70 voltas cada.
INSERT INTO circuito (nome, pais, cidade, extensao_m, numero_curvas)
SELECT 'Cenário ' || n, 'Brasil', 'Teste', 4300, 15 FROM generate_series(1, 500) n;

INSERT INTO evento (circuito_id, nome, temporada, data_corrida)
SELECT id, nome, 2026, DATE '2026-12-01' FROM circuito WHERE cidade = 'Teste';

INSERT INTO sessao (evento_id, tipo, inicio)
SELECT id, 'CORRIDA', TIMESTAMPTZ '2026-12-01 14:00-03' FROM evento WHERE nome LIKE 'Cenário %';

INSERT INTO stint (sessao_id, piloto_id, carro_id, composto_id, numero_stint)
SELECT s.id, g.piloto_id, g.carro_id, 1, 1
FROM sessao s JOIN evento e ON e.id = s.evento_id
CROSS JOIN (VALUES (1,1),(2,2),(3,3),(4,4),(5,5),(6,6)) g(piloto_id, carro_id)
WHERE e.nome LIKE 'Cenário %';

INSERT INTO volta (stint_id, numero_volta, setor1_ms, setor2_ms, setor3_ms, pit_in, pit_out)
SELECT s.id, n, 20000 + abs(15-n)*7, 36000 + abs(14-n)*3, 17000 + n, n = 70, n = 1
FROM stint s JOIN sessao se ON se.id = s.sessao_id JOIN evento e ON e.id = se.evento_id
CROSS JOIN generate_series(1, 70) n WHERE e.nome LIKE 'Cenário %';

ANALYZE volta;
SELECT count(*) AS voltas, count(*) FILTER (WHERE pit_in) AS entradas FROM volta;
SELECT max(stint_id) AS alvo FROM volta \gset

PREPARE entradas AS SELECT stint_id, numero_volta FROM volta WHERE pit_in;
PREPARE melhor(bigint) AS
    SELECT min(tempo_volta_ms) FROM vw_volta
    WHERE stint_id = $1 AND valida AND NOT pit_in AND NOT pit_out;

\echo Antes dos índices
EXPLAIN (ANALYZE, BUFFERS) EXECUTE entradas;
EXPLAIN (ANALYZE, BUFFERS) EXECUTE melhor(:alvo);

\ir ../03_indices.sql
\echo Depois dos índices
EXPLAIN (ANALYZE, BUFFERS) EXECUTE entradas;
EXPLAIN (ANALYZE, BUFFERS) EXECUTE melhor(:alvo);
SELECT indexrelname, pg_size_pretty(pg_relation_size(indexrelid)) AS tamanho
FROM pg_stat_user_indexes WHERE indexrelname IN ('idx_volta_entrada_boxes', 'idx_volta_stint_tempo')
ORDER BY indexrelname;
