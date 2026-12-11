BEGIN;

-- Os papéis pertencem ao cluster. As permissões abaixo valem no banco do projeto.
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'deltadrive_admin') THEN
        CREATE ROLE deltadrive_admin NOLOGIN;
    END IF;
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'deltadrive_analista') THEN
        CREATE ROLE deltadrive_analista NOLOGIN;
    END IF;
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'deltadrive_app') THEN
        -- Configurar a senha no ambiente de implantação.
        CREATE ROLE deltadrive_app LOGIN;
    END IF;
END;
$$;

GRANT USAGE ON SCHEMA public TO deltadrive_admin, deltadrive_analista, deltadrive_app;

GRANT SELECT, INSERT, UPDATE, DELETE ON equipe, piloto, piloto_equipe, circuito,
    evento, sessao, carro, composto_pneu, stint, volta, pit_stop, setup,
    alocacao_pneu, usuario TO deltadrive_admin;
GRANT SELECT ON vw_volta TO deltadrive_admin;

-- A análise de pista dispensa acesso aos hashes de autenticação.
GRANT SELECT ON equipe, piloto, piloto_equipe, circuito, evento, sessao, carro,
    composto_pneu, stint, volta, vw_volta, pit_stop, setup, alocacao_pneu
    TO deltadrive_analista, deltadrive_app;

GRANT INSERT, UPDATE, DELETE ON equipe, piloto, circuito, evento, sessao, carro,
    composto_pneu TO deltadrive_app;
GRANT SELECT, INSERT ON usuario TO deltadrive_app;
GRANT UPDATE (perfil) ON usuario TO deltadrive_app;
GRANT INSERT ON stint, volta, pit_stop, setup TO deltadrive_app;
GRANT UPDATE ON setup TO deltadrive_app;
GRANT UPDATE (pit_in) ON volta TO deltadrive_app;
GRANT UPDATE (jogos_disponiveis) ON alocacao_pneu TO deltadrive_app;

COMMIT;
