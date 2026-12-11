-- Cenário fictício, executado uma vez no volume vazio, logo após o DDL.
BEGIN;
INSERT INTO equipe (nome, pais_sede, cidade_sede)
VALUES ('Delta Racing', 'Brasil', 'São Paulo'),
       ('Serra Motorsport', 'Brasil', 'Curitiba'), ('Litoral GP', 'Brasil', 'Santos'),
       ('Aurora Racing', 'Brasil', 'Recife'), ('Norte GP', 'Brasil', 'Manaus');

INSERT INTO piloto (nome, sigla, numero, nacionalidade, data_nascimento)
VALUES ('Ana Lima', 'LIM', 18, 'Brasil', '2000-01-12'),
       ('Bia Melo', 'MEL', 27, 'Brasil', '1999-07-22'),
       ('Caio Reis', 'REI', 35, 'Brasil', '1998-02-15'), ('Eva Luz', 'LUZ', 46, 'Brasil', '2001-04-06'),
       ('Ivo Dias', 'DIA', 53, 'Brasil', '2000-09-11'), ('Lia Paz', 'PAZ', 62, 'Brasil', '1999-05-19');

INSERT INTO piloto_equipe (piloto_id, equipe_id, temporada, papel)
VALUES (1, 1, 2026, 'TITULAR'), (2, 1, 2026, 'TITULAR'), (3, 2, 2026, 'TITULAR'),
       (4, 3, 2026, 'TITULAR'), (5, 4, 2026, 'TITULAR'), (6, 5, 2026, 'TITULAR');

INSERT INTO circuito (nome, pais, cidade, extensao_m, numero_curvas)
VALUES ('Interlagos', 'Brasil', 'São Paulo', 4309, 15),
       ('Serra', 'Brasil', 'Curitiba', 4050, 14), ('Orla', 'Brasil', 'Santos', 3750, 12),
       ('Aurora', 'Brasil', 'Recife', 4200, 16), ('Floresta', 'Brasil', 'Manaus', 4020, 15);

INSERT INTO evento (circuito_id, nome, temporada, data_corrida)
VALUES (1, 'GP de demonstração', 2026, '2026-12-06'),
       (2, 'GP da Serra', 2026, '2026-03-08'), (3, 'GP da Orla', 2026, '2026-04-12'),
       (4, 'GP da Aurora', 2026, '2026-05-10'), (5, 'GP da Floresta', 2026, '2026-06-14');

INSERT INTO sessao (evento_id, tipo, inicio, temperatura_ar_c, temperatura_pista_c)
VALUES (1, 'CORRIDA', '2026-12-06 14:00:00-03', 25, 38);

INSERT INTO carro (equipe_id, codigo_chassi, temporada)
VALUES (1, 'DD-01', 2026), (1, 'DD-02', 2026), (2, 'SM-01', 2026),
       (3, 'LG-01', 2026), (4, 'AR-01', 2026), (5, 'NG-01', 2026);

INSERT INTO composto_pneu (codigo, categoria) VALUES ('C3', 'SECO'), ('C4', 'SECO'), ('C1', 'SECO'), ('C2', 'SECO'),
       ('C5', 'SECO'), ('INTER', 'CHUVA');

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

-- Quatro corridas adicionais, cada uma com um piloto completando dois stints.
INSERT INTO sessao (evento_id, tipo, inicio, temperatura_ar_c, temperatura_pista_c)
SELECT id, 'CORRIDA', (data_corrida + TIME '14:00') AT TIME ZONE 'America/Sao_Paulo', 24, 37
FROM evento WHERE id BETWEEN 2 AND 5
ORDER BY id;

INSERT INTO stint (sessao_id, piloto_id, carro_id, composto_id, numero_stint)
SELECT s.id, inscricao.piloto_id, c.id, trecho.composto, trecho.numero
FROM sessao s
JOIN evento e ON e.id = s.evento_id
JOIN (VALUES (2, 'SM-01'), (3, 'LG-01'), (4, 'AR-01'), (5, 'NG-01')) AS grid(evento_id, chassi)
  ON grid.evento_id = e.id
JOIN carro c ON c.codigo_chassi = grid.chassi AND c.temporada = e.temporada
JOIN piloto_equipe inscricao ON inscricao.equipe_id = c.equipe_id AND inscricao.temporada = e.temporada
                           AND inscricao.papel = 'TITULAR'
CROSS JOIN (VALUES (1, 1), (2, 2)) AS trecho(numero, composto)
WHERE s.evento_id BETWEEN 2 AND 5
ORDER BY s.id, trecho.numero;

-- Volta 25 de entrada, volta 26 de saída e volta 8 invalidada em cada corrida.
INSERT INTO volta (stint_id, numero_volta, setor1_ms, setor2_ms, setor3_ms, pit_in, pit_out, valida)
SELECT s.id, n, 20000 + 10*n + 3000*(n=26)::int, 36000 + 12*n,
       17000 + 8*n + 4000*(n=25)::int, n=25, n=26, n<>8
FROM stint s
CROSS JOIN LATERAL generate_series(25*(s.numero_stint-1)+1, 25*s.numero_stint) AS voltas(n)
WHERE s.sessao_id IN (SELECT id FROM sessao WHERE evento_id BETWEEN 2 AND 5)
ORDER BY s.id, n;

INSERT INTO pit_stop (volta_id, duracao_parado_ms, duracao_pitlane_ms)
SELECT v.id, 2400, 21800
FROM volta v JOIN stint s ON s.id = v.stint_id
WHERE s.sessao_id IN (SELECT id FROM sessao WHERE evento_id BETWEEN 2 AND 5) AND v.pit_in;

INSERT INTO setup (carro_id, sessao_id, asa_dianteira_graus, asa_traseira_graus)
SELECT carro_id, sessao_id, 12, 16 FROM stint WHERE sessao_id > 1 AND numero_stint = 1;

INSERT INTO alocacao_pneu (evento_id, piloto_id, composto_id, jogos_disponiveis)
SELECT se.evento_id, st.piloto_id, st.composto_id, CASE WHEN st.numero_stint = 1 THEN 1 ELSE 0 END
FROM stint st JOIN sessao se ON se.id = st.sessao_id WHERE se.evento_id BETWEEN 2 AND 5;

-- Contas fictícias com hashes BCrypt de senhas aleatórias descartadas.
INSERT INTO usuario (email, senha_hash, perfil)
VALUES ('demo1@example.invalid', '$2a$12$LhPyqYj.4oNyGDN1Sc6tWeCapvPjo0t7lMvN2zlQUa10NaZAkPpeK', 'ADMIN'),
       ('demo2@example.invalid', '$2a$12$Zy1ioBUTae5JQStwv8iFMuwY5mSIowcd6Ym25OMCeCXmFRy6JoV/6', 'ENGENHEIRO'),
       ('demo3@example.invalid', '$2a$12$504rjTeazebdFmc/XfUmKudl9v0wmAdbY8Z74baYexwawZ0rC0wmy', 'ENGENHEIRO'),
       ('demo4@example.invalid', '$2a$12$iJwePAB2rqbGTkL/CNr/9.kmffPR1YFDf18NbBJHMXcjwuRotCUcG', 'ANALISTA'),
       ('demo5@example.invalid', '$2a$12$cDCQtSZ.ZrleqRTG1tRGwe5OhNW/V9wF6ECRVCClHuj09N1s70FqK', 'ANALISTA');
COMMIT;
