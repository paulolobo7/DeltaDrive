-- Cenário fictício, executado uma vez no volume vazio, logo após o DDL.
BEGIN;
INSERT INTO equipe (nome, pais_sede, cidade_sede)
VALUES ('Delta Racing', 'Brasil', 'São Paulo');

INSERT INTO piloto (nome, sigla, numero, nacionalidade, data_nascimento)
VALUES ('Ana Lima', 'LIM', 18, 'Brasil', '2000-01-12'),
       ('Bia Melo', 'MEL', 27, 'Brasil', '1999-07-22');

INSERT INTO piloto_equipe (piloto_id, equipe_id, temporada, papel)
VALUES (1, 1, 2026, 'TITULAR'), (2, 1, 2026, 'TITULAR');

INSERT INTO circuito (nome, pais, cidade, extensao_m, numero_curvas)
VALUES ('Interlagos', 'Brasil', 'São Paulo', 4309, 15);

INSERT INTO evento (circuito_id, nome, temporada, data_corrida)
VALUES (1, 'GP de demonstração', 2026, '2026-12-06');

INSERT INTO sessao (evento_id, tipo, inicio, temperatura_ar_c, temperatura_pista_c)
VALUES (1, 'CORRIDA', '2026-12-06 14:00:00-03', 25, 38);

INSERT INTO carro (equipe_id, codigo_chassi, temporada)
VALUES (1, 'DD-01', 2026), (1, 'DD-02', 2026);

INSERT INTO composto_pneu (codigo, categoria) VALUES ('C3', 'SECO'), ('C4', 'SECO');

INSERT INTO stint (sessao_id, piloto_id, carro_id, composto_id, numero_stint)
VALUES (1, 1, 1, 1, 1), (1, 2, 2, 1, 1), (1, 1, 1, 2, 2);

INSERT INTO volta (stint_id, numero_volta, setor1_ms, setor2_ms, setor3_ms, pit_in, pit_out)
VALUES (1, 1, 20100, 36100, 17100, false, false),
       (1, 2, 20120, 36120, 17120, false, false),
       (1, 3, 20140, 36140, 17140, false, false),
       (1, 4, 20180, 36150, 21000, true, false),
       (2, 1, 20200, 36110, 17080, false, false),
       (2, 2, 20240, 36140, 17110, false, false),
       (2, 3, 20280, 36170, 17140, false, false),
       (3, 5, 24000, 36200, 17200, false, true);

INSERT INTO pit_stop (volta_id, duracao_parado_ms, duracao_pitlane_ms)
VALUES (4, 2500, 22000);

INSERT INTO setup (carro_id, sessao_id, asa_dianteira_graus, asa_traseira_graus)
VALUES (1, 1, 12, 16), (2, 1, 13, 16);

INSERT INTO alocacao_pneu (evento_id, piloto_id, composto_id, jogos_disponiveis)
VALUES (1, 1, 1, 1), (1, 1, 2, 0), (1, 2, 1, 1), (1, 2, 2, 1);
COMMIT;
