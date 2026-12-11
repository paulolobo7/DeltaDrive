BEGIN;

-- Relatório de entradas nos boxes. Só as voltas de entrada ocupam o índice.
CREATE INDEX IF NOT EXISTS idx_volta_entrada_boxes
    ON volta (stint_id) WHERE pit_in;

-- Melhor volta elegível do stint. A expressão é a mesma usada por vw_volta.
CREATE INDEX IF NOT EXISTS idx_volta_stint_tempo
    ON volta (stint_id, (setor1_ms + setor2_ms + setor3_ms))
    WHERE valida AND NOT pit_in AND NOT pit_out;

COMMIT;
