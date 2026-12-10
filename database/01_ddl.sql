BEGIN;

CREATE TABLE equipe (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome text NOT NULL UNIQUE,
    pais_sede text NOT NULL,
    cidade_sede text NOT NULL
);

CREATE TABLE piloto (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome text NOT NULL,
    sigla varchar(3) NOT NULL UNIQUE CHECK (sigla ~ '^[A-Z]{3}$'),
    numero smallint NOT NULL UNIQUE CHECK (numero BETWEEN 1 AND 99),
    nacionalidade text NOT NULL,
    data_nascimento date NOT NULL
);

CREATE TABLE piloto_equipe (
    piloto_id bigint REFERENCES piloto,
    equipe_id bigint REFERENCES equipe,
    temporada smallint,
    papel text NOT NULL CHECK (papel IN ('TITULAR', 'RESERVA')),
    PRIMARY KEY (piloto_id, equipe_id, temporada)
);

CREATE TABLE circuito (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome text NOT NULL,
    pais text NOT NULL,
    cidade text NOT NULL,
    extensao_m integer NOT NULL CHECK (extensao_m > 0),
    numero_curvas smallint NOT NULL CHECK (numero_curvas > 0)
);

CREATE TABLE evento (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    circuito_id bigint NOT NULL REFERENCES circuito,
    nome text NOT NULL,
    temporada smallint NOT NULL,
    data_corrida date NOT NULL,
    UNIQUE (circuito_id, temporada)
);

CREATE TABLE sessao (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    evento_id bigint NOT NULL REFERENCES evento,
    tipo text NOT NULL CHECK (tipo IN ('TL1', 'TL2', 'TL3', 'QUALI', 'SPRINT', 'CORRIDA')),
    inicio timestamptz NOT NULL,
    temperatura_ar_c numeric(4,1),
    temperatura_pista_c numeric(4,1),
    chuva boolean NOT NULL DEFAULT false,
    UNIQUE (evento_id, tipo)
);

CREATE TABLE carro (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    equipe_id bigint NOT NULL REFERENCES equipe,
    codigo_chassi text NOT NULL,
    temporada smallint NOT NULL,
    UNIQUE (equipe_id, temporada, codigo_chassi)
);

CREATE TABLE composto_pneu (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo text NOT NULL UNIQUE CHECK (codigo IN ('C1','C2','C3','C4','C5','INTER','WET')),
    categoria text NOT NULL CHECK (categoria IN ('SECO','CHUVA'))
);

CREATE TABLE stint (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sessao_id bigint NOT NULL REFERENCES sessao,
    piloto_id bigint NOT NULL REFERENCES piloto,
    carro_id bigint NOT NULL REFERENCES carro,
    composto_id bigint NOT NULL REFERENCES composto_pneu,
    numero_stint smallint NOT NULL CHECK (numero_stint > 0),
    idade_pneu_saida smallint NOT NULL DEFAULT 0 CHECK (idade_pneu_saida >= 0),
    UNIQUE (sessao_id, piloto_id, numero_stint)
);

CREATE TABLE volta (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    stint_id bigint NOT NULL REFERENCES stint,
    numero_volta smallint NOT NULL CHECK (numero_volta > 0),
    setor1_ms integer NOT NULL CHECK (setor1_ms > 0),
    setor2_ms integer NOT NULL CHECK (setor2_ms > 0),
    setor3_ms integer NOT NULL CHECK (setor3_ms > 0),
    vel_max_kmh numeric(5,1) CHECK (vel_max_kmh > 0),
    pit_in boolean NOT NULL DEFAULT false,
    pit_out boolean NOT NULL DEFAULT false,
    valida boolean NOT NULL DEFAULT true,
    UNIQUE (stint_id, numero_volta)
);

CREATE VIEW vw_volta AS
SELECT volta.*, setor1_ms + setor2_ms + setor3_ms AS tempo_volta_ms
FROM volta;

CREATE TABLE pit_stop (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    volta_id bigint NOT NULL UNIQUE REFERENCES volta,
    duracao_parado_ms integer NOT NULL CHECK (duracao_parado_ms > 0),
    duracao_pitlane_ms integer NOT NULL CHECK (duracao_pitlane_ms >= duracao_parado_ms)
);

CREATE TABLE setup (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    carro_id bigint NOT NULL REFERENCES carro,
    sessao_id bigint NOT NULL REFERENCES sessao,
    asa_dianteira_graus numeric(5,2),
    asa_traseira_graus numeric(5,2),
    altura_dianteira_mm numeric(5,2),
    altura_traseira_mm numeric(5,2),
    pressao_pneus_psi numeric(5,2),
    combustivel_kg numeric(5,2),
    UNIQUE (carro_id, sessao_id)
);

CREATE TABLE alocacao_pneu (
    evento_id bigint REFERENCES evento,
    piloto_id bigint REFERENCES piloto,
    composto_id bigint REFERENCES composto_pneu,
    jogos_disponiveis smallint NOT NULL CHECK (jogos_disponiveis >= 0),
    PRIMARY KEY (evento_id, piloto_id, composto_id)
);

CREATE TABLE usuario (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email text NOT NULL UNIQUE,
    senha_hash text NOT NULL,
    perfil text NOT NULL CHECK (perfil IN ('ADMIN', 'ENGENHEIRO', 'ANALISTA'))
);

COMMIT;
