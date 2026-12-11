# DeltaDrive

Banco de exemplo para a API de engenharia de performance de F1. O Docker Compose cria um PostgreSQL 16 com volume dedicado, 14 tabelas e a view `vw_volta`. A carga fictícia reúne cinco corridas, seis pilotos, 11 stints, 208 voltas e cinco paradas. A corrida de Interlagos inclui dois pilotos para a comparação por setor. Todas as 14 tabelas têm ao menos cinco registros. [Contagens da carga](docs/evidencias/bd/contagens.txt)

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

Para experimentar a carga ampliada mantendo o volume da Semana 15, suba outra instância com volume separado e porta local 55433:

```sh
DEMO_DB_PORT=55433 docker compose -p deltadrive-semana16 up -d --wait db
```

## Modelos do banco

O [MER conceitual](docs/mer.png) mostra como uma sessão reúne os stints e como cada volta pode originar uma única parada. Um piloto pode correr por várias equipes ao longo das temporadas. A alocação de pneus identifica quantos jogos de um composto estão disponíveis para um piloto em um evento.

O [modelo lógico](docs/modelo_logico.png) detalha as 14 tabelas, seus atributos e chaves. A [fonte DBML](docs/deltadrive.dbml) inclui os relacionamentos e restrições do [DDL PostgreSQL](database/01_ddl.sql). A view `vw_volta` calcula o tempo total a partir dos três setores.

## Testes de integridade

Em um banco de teste vazio, execute com `psql -v ON_ERROR_STOP=1` os arquivos `database/01_ddl.sql`, `database/02_dml.sql` e [99_testes_integridade.sql](database/99_testes_integridade.sql), nessa ordem. O último script insere uma volta válida, verifica o tempo total e testa quatro operações inválidas. Cada caso confere o SQLSTATE e a restrição acionada. A [saída do PostgreSQL](docs/evidencias/bd/integridade.txt) registra os resultados.

## Semana 15 · Da planilha de voltas à terceira forma normal

Imagine que a equipe registre uma linha por volta. Duas voltas do primeiro stint de Ana Lima na corrida de demonstração apareceriam assim:

| Sessão | Piloto | Nome | Equipe | Cidade-sede | Stint | Volta | Setores (ms) | Total (ms) |
| --- | --- | --- | --- | --- | ---: | ---: | --- | ---: |
| Corrida do GP de demonstração 2026 | LIM | Ana Lima | Delta Racing | São Paulo | 1 | 1 | 20100 / 36100 / 17100 | 73300 |
| Corrida do GP de demonstração 2026 | LIM | Ana Lima | Delta Racing | São Paulo | 1 | 2 | 20120 / 36120 / 17120 | 73360 |

Essa planilha mistura fatos com ciclos de vida diferentes. Cadastrar uma piloto reserva antes de sua estreia exigiria inventar uma volta (**anomalia de inserção**). Corrigir a cidade-sede em apenas uma linha deixaria duas sedes para a mesma equipe (**alteração**). Excluir a última volta de uma piloto apagaria também seu único cadastro (**exclusão**).

| Etapa | Dependência observada | Como aparece no DeltaDrive |
| --- | --- | --- |
| 1FN · valores atômicos | A célula de setores reúne três medições que o engenheiro precisa comparar separadamente. | Cada volta guarda `setor1_ms`, `setor2_ms` e `setor3_ms` como inteiros positivos. |
| 2FN · dependência da chave inteira | Na planilha, sessão, sigla, número do stint e número da volta identificam a linha. O nome da piloto depende apenas da sigla. | O nome fica em `piloto`, onde a sigla é única. O stint identifica a participação na sessão, e o par `(stint_id, numero_volta)` identifica a volta dentro dele. |
| 3FN · dependências transitivas | A linha de volta identifica a equipe, e a equipe determina sua cidade-sede. | A sede fica em `equipe`. O carro referencia a equipe e o stint referencia o carro usado. Uma correção da sede passa a exigir uma única atualização. |

O total também seria redundante. A view `vw_volta` soma os três setores a cada consulta. Se uma medição for corrigida, o relatório usa o novo total imediatamente.

### O que as chaves garantem na pista

Uma piloto pode disputar várias temporadas pela mesma equipe. A PK composta de `piloto_equipe` permite registrar uma nova temporada e impede repetir o mesmo vínculo naquele ano. Já a FK `volta.stint_id` exige que toda volta pertença a um stint existente. Em `pit_stop`, a FK identifica a volta e a restrição `UNIQUE (volta_id)` limita cada volta a uma parada. Os testes acima exercitam essas regras diretamente no PostgreSQL.

## Semana 16 · Índices para consultas de pista

O PostgreSQL já mantém índices para o e-mail único e para a combinação de sessão, piloto e número do stint. O [script de índices](database/03_indices.sql) acrescenta dois índices parciais à tabela de voltas. A medição usou 210.208 voltas e as mesmas consultas antes e depois da criação.

| Consulta | Antes | Depois | Mudança no plano |
| --- | ---: | ---: | --- |
| Listar as 3.005 entradas nos boxes | 31,065 ms | 1,268 ms | A varredura de toda a tabela deu lugar à leitura do índice simples em `stint_id`, restrito às voltas de entrada. |
| Obter o melhor tempo elegível de um stint | 0,406 ms | 0,219 ms | O plano anterior buscava as voltas e calculava o mínimo. O índice composto em stint e soma dos setores permitiu ler apenas a primeira volta elegível em ordem de tempo. |

Os tempos são de uma execução local. O índice de entradas ocupou 88 kB e exige uma entrada por volta marcada como `pit_in`. O composto ocupou 6.264 kB e exige calcular e indexar a soma dos setores a cada volta válida fora dos boxes. Corrigir um setor ou mudar a elegibilidade de uma volta também pode exigir manutenção do índice. [Planos completos com buffers](docs/evidencias/bd/indices.txt)

Para reproduzir, aponte `PGDATABASE` e as demais variáveis de conexão do cliente PostgreSQL para um banco descartável vazio e execute na raiz do repositório:

```sh
psql -X -v ON_ERROR_STOP=1 -f database/01_ddl.sql -f database/02_dml.sql -f database/testes/medir_indices.sql
```

O teste cria os dados sintéticos e aplica o script de índices entre as duas medições. Em uma nova instância de demonstração, o Compose aplica somente os scripts 01, 02 e 03.
