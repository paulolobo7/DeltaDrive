BEGIN;

-- A função compartilha a transação do chamador. Qualquer falha desfaz as quatro escritas.
CREATE OR REPLACE FUNCTION registrar_pit_stop(
    p_stint_id bigint, p_volta integer, p_composto_id bigint,
    p_parado_ms integer, p_pitlane_ms integer
) RETURNS bigint LANGUAGE plpgsql SECURITY INVOKER SET search_path = pg_catalog, public AS $$
DECLARE
    atual stint%ROWTYPE;
    id_volta bigint;
    novo_stint bigint;
BEGIN
    SELECT * INTO STRICT atual FROM stint WHERE id = p_stint_id;

    UPDATE volta SET pit_in = true
    WHERE stint_id = atual.id AND numero_volta = p_volta AND NOT pit_in
    RETURNING id INTO id_volta;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Volta inexistente ou entrada já registrada' USING ERRCODE = 'P1001';
    END IF;

    INSERT INTO pit_stop (volta_id, duracao_parado_ms, duracao_pitlane_ms)
    VALUES (id_volta, p_parado_ms, p_pitlane_ms);

    -- O UPDATE reavalia o saldo depois de aguardar outra transação na mesma alocação.
    UPDATE alocacao_pneu a SET jogos_disponiveis = a.jogos_disponiveis - 1
    FROM sessao s
    WHERE s.id = atual.sessao_id AND a.evento_id = s.evento_id
      AND a.piloto_id = atual.piloto_id AND a.composto_id = p_composto_id
      AND a.jogos_disponiveis > 0;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Sem jogo de pneus disponível' USING ERRCODE = 'P1002';
    END IF;

    INSERT INTO stint (sessao_id, piloto_id, carro_id, composto_id, numero_stint)
    VALUES (atual.sessao_id, atual.piloto_id, atual.carro_id, p_composto_id, atual.numero_stint + 1)
    RETURNING id INTO novo_stint;
    RETURN novo_stint;
END;
$$;

REVOKE EXECUTE ON FUNCTION registrar_pit_stop(bigint, integer, bigint, integer, integer) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION registrar_pit_stop(bigint, integer, bigint, integer, integer)
    TO deltadrive_admin, deltadrive_app;
COMMIT;
