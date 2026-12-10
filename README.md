# DeltaDrive

Banco de exemplo para a API de engenharia de performance de F1. O Docker Compose cria um PostgreSQL 16 com volume dedicado, 14 tabelas e a view `vw_volta`. Os dados fictícios incluem dois pilotos na mesma corrida, três stints, oito voltas e uma parada.

## Executar localmente

Na raiz do repositório, com Docker Compose instalado, execute:

```sh
docker compose up -d --wait db
docker compose exec db psql -U deltadrive_demo -d deltadrive_exemplo
```

No psql, a consulta abaixo mostra as voltas elegíveis para análise. A primeira volta de LIM soma 73.300 ms.

```sql
SELECT p.sigla, v.numero_volta, v.tempo_volta_ms
FROM vw_volta v
JOIN stint s ON s.id = v.stint_id
JOIN piloto p ON p.id = s.piloto_id
WHERE v.valida AND NOT v.pit_in AND NOT v.pit_out
ORDER BY p.sigla, v.numero_volta;
```

No DBeaver, conecte-se a `127.0.0.1:55432`, banco `deltadrive_exemplo`, usuário `deltadrive_demo` e senha local de demonstração `deltadrive_local`. Para conectar a API, use os valores de `.env.example` no seu `.env`. Para personalizar a porta ou a senha antes da primeira inicialização, defina `DEMO_DB_PORT` ou `DEMO_DB_PASSWORD` e ajuste também `DATABASE_URL` ou `DATABASE_PASSWORD` da API.

Os scripts `database/01_ddl.sql` e `database/02_dml.sql` rodam nessa ordem na primeira inicialização de um volume vazio. Para parar, execute `docker compose stop db`. O próximo `docker compose up -d --wait db` reutiliza o volume e preserva os registros.
