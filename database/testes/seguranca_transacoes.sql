-- Somente para uma carga nova e descartável: o caso de sucesso confirma a transação.
\set ON_ERROR_STOP on
SET ROLE deltadrive_analista;
SELECT current_user, id, tempo_volta_ms FROM vw_volta WHERE id = 1;
DO $$
BEGIN
    BEGIN
        DELETE FROM volta WHERE id = 1;
        RAISE EXCEPTION 'Analista conseguiu excluir uma volta';
    EXCEPTION WHEN insufficient_privilege THEN
        RAISE NOTICE 'DELETE negado | % | %', SQLSTATE, SQLERRM;
    END;
    IF has_table_privilege(current_user, 'usuario', 'SELECT') THEN
        RAISE EXCEPTION 'Analista tem acesso a hashes';
    END IF;
END;
$$;
RESET ROLE;

SET ROLE deltadrive_app;
-- Uma volta após a saída dos boxes de LIM, com a alocação de C4 já esgotada.
INSERT INTO volta (stint_id, numero_volta, setor1_ms, setor2_ms, setor3_ms)
VALUES (3, 6, 20100, 36100, 17100);

CREATE TEMP VIEW estado AS
SELECT s.piloto_id, v.pit_in, p.id IS NOT NULL AS parada, a.jogos_disponiveis,
       EXISTS (SELECT FROM stint proximo WHERE proximo.sessao_id = s.sessao_id
               AND proximo.piloto_id = s.piloto_id AND proximo.numero_stint = s.numero_stint + 1
               AND proximo.composto_id = a.composto_id) AS novo_stint
FROM volta v JOIN stint s ON s.id = v.stint_id
JOIN sessao se ON se.id = s.sessao_id
JOIN alocacao_pneu a ON a.evento_id = se.evento_id AND a.piloto_id = s.piloto_id
LEFT JOIN pit_stop p ON p.volta_id = v.id
WHERE a.composto_id = 2 AND (v.stint_id, v.numero_volta) IN ((2,3), (3,6));

SELECT 'antes' AS etapa, * FROM estado ORDER BY piloto_id;
BEGIN;
SELECT registrar_pit_stop(2, 3, 2, 2450, 21800);
COMMIT;

BEGIN;
\set ON_ERROR_STOP off
SELECT registrar_pit_stop(3, 6, 2, 2450, 21800);
\set resultado :SQLSTATE
\set ON_ERROR_STOP on
ROLLBACK;
SELECT :'resultado' = 'P1002' AS sem_estoque \gset
\if :sem_estoque
\else
    DO $$ BEGIN RAISE EXCEPTION 'Era esperado P1002 por falta de estoque'; END $$;
\endif

SELECT 'depois' AS etapa, * FROM estado ORDER BY piloto_id;
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM estado WHERE piloto_id = 2 AND pit_in AND parada
                   AND jogos_disponiveis = 0 AND novo_stint)
       OR NOT EXISTS (SELECT FROM estado WHERE piloto_id = 1 AND NOT pit_in AND NOT parada
                      AND jogos_disponiveis = 0 AND NOT novo_stint) THEN
        RAISE EXCEPTION 'Estado inconsistente após COMMIT ou ROLLBACK';
    END IF;
END;
$$;
RESET ROLE;
