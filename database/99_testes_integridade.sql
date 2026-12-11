-- Executar com psql após 01_ddl.sql e 02_dml.sql em um banco de teste vazio.
\set ON_ERROR_STOP on
BEGIN;

-- Controle positivo: uma volta nova com todos os vínculos da carga de exemplo.
INSERT INTO volta (stint_id, numero_volta, setor1_ms, setor2_ms, setor3_ms)
VALUES (1, 99, 20100, 36100, 17100);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM vw_volta
        WHERE stint_id = 1 AND numero_volta = 99 AND tempo_volta_ms = 73300
    ) THEN
        RAISE EXCEPTION 'Falha no controle positivo da volta';
    END IF;
    RAISE NOTICE 'OK | volta válida inserida | tempo total 73300 ms';
END;
$$;

-- Cada bloco EXCEPTION isola uma tentativa. Só a restrição prevista conta como êxito.
CREATE FUNCTION pg_temp.esperar_violacao(
    caso text, comando text, estado_esperado text, restricao_esperada text
) RETURNS void LANGUAGE plpgsql AS $$
DECLARE
    restricao text;
    detalhe text;
BEGIN
    BEGIN
        EXECUTE comando;
    EXCEPTION WHEN foreign_key_violation OR unique_violation THEN
        GET STACKED DIAGNOSTICS restricao = CONSTRAINT_NAME, detalhe = PG_EXCEPTION_DETAIL;
        IF SQLSTATE <> estado_esperado OR restricao <> restricao_esperada THEN
            RAISE;
        END IF;
        RAISE NOTICE 'OK | % | SQLSTATE % | % | %', caso, SQLSTATE, SQLERRM, detalhe;
        RETURN;
    END;
    RAISE EXCEPTION 'Falha em %: o banco aceitou a operação', caso;
END;
$$;

DO $$
BEGIN
    PERFORM pg_temp.esperar_violacao('FK órfã',
        'INSERT INTO volta (stint_id, numero_volta, setor1_ms, setor2_ms, setor3_ms)
         VALUES (-1, 1, 20100, 36100, 17100)',
        '23503', 'volta_stint_id_fkey');

    PERFORM pg_temp.esperar_violacao('PK composta repetida',
        $sql$INSERT INTO piloto_equipe (piloto_id, equipe_id, temporada, papel)
             VALUES (1, 1, 2026, 'RESERVA')$sql$,
        '23505', 'piloto_equipe_pkey');

    PERFORM pg_temp.esperar_violacao('Sigla duplicada',
        $sql$INSERT INTO piloto (nome, sigla, numero, nacionalidade, data_nascimento)
             VALUES ('Piloto teste', 'LIM', 99, 'Brasil', DATE '2000-01-01')$sql$,
        '23505', 'piloto_sigla_key');

    PERFORM pg_temp.esperar_violacao('Segunda parada na mesma volta',
        'INSERT INTO pit_stop (volta_id, duracao_parado_ms, duracao_pitlane_ms)
         VALUES (4, 2600, 22000)',
        '23505', 'pit_stop_volta_id_key');
END;
$$;

ROLLBACK;
