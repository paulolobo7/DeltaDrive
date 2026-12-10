# DeltaDrive — tarefas do projeto

O DeltaDrive registra sessões, stints, voltas, acertos e paradas de F1 em PostgreSQL. A API Java expõe esses dados e calcula degradação de pneus, delta por setor e consistência de stint.

| Entrega | Prazo em Fortaleza | Dependência |
| --- | --- | --- |
| BD · Semana 15 | 10/12/2026 às 23h59 | Prioridade imediata. Conferir o banco, fechar o modelo e provar sua integridade. |
| BD · Semana 16 | 12/12/2026 às 23h59 | Usar o DDL validado na Semana 15 para carga, índices, segurança e transação. |
| API · Semana 8 | 12/12/2026 às 23h59 | Mapear o mesmo esquema e usar a carga da Semana 16 nos testes de ponta a ponta. |

**Fluxo de contribuição.** Fazer commits na branch permanente `developer` e solicitar revisão por PR de `developer` para `main`. Reutilizar `developer` nas próximas entregas e preservá-la após o merge.

**Documentação na main.** Manter arquivos Markdown fora de `docs/`, inclusive nas subpastas. O plano fica em `task.md` e as instruções em `README.md`, ambos na raiz. Diagramas, evidências e a coleção Postman podem ficar em `docs/`.

## Ponto de partida

- [x] Confirmado na `main` em `1845d26`: Java 21, Spring Boot 3.5.16, Maven Wrapper, springdoc 2.8.17, jjwt 0.12.7 e pacotes em `br.com.deltadrive`.
- [x] Configuração presente para PostgreSQL, variáveis de ambiente, Hibernate em `validate`, paginação e Actuator. Os diretórios de Postman, evidências e testes contêm apenas marcadores.
- O contexto relata health UP e Swagger com resposta 401 em teste anterior. A validação da aplicação com o esquema real e a abertura pública do Swagger continuam pendentes.

## BD · Semana 15 — modelo e integridade

- [ ] **Conferir o banco existente.** Inventariar tabelas, colunas, tipos, chaves e views em `public` do banco local `projeto final` na porta 5433. Registrar diferenças frente ao modelo previsto antes de aplicar mudanças.
- [ ] **Documentar os modelos.** Revisar o MER do pacote e publicar em `docs/` o MER conceitual, o modelo lógico com PK/FK e a fonte DBML. Conferir sessão–stint (1:N), volta–pit stop (1:0..1), piloto–equipe por temporada (N:N) e alocação por evento, piloto e composto.
- [ ] **Versionar o esquema** em `database/01_ddl.sql`. Criar equipe, piloto, piloto_equipe, circuito, evento, sessao, carro, composto_pneu, stint, volta, pit_stop, setup, alocacao_pneu e usuario. Aplicar PKs compostas nas duas associativas, FKs, obrigatoriedade, unicidade e limites de domínio. A view `vw_volta` deve somar os três setores em milissegundos.
- [ ] **Provar a integridade.** Em banco de teste vazio, executar o DDL e inserir uma volta com todos os vínculos válidos. Em `database/99_testes_integridade.sql`, demonstrar separadamente FK órfã, PK composta repetida, sigla duplicada e segunda parada na mesma volta. Guardar as mensagens reais em `docs/evidencias/bd/`.
- [ ] **Fechar a entrega.** No README, explicar as anomalias de inserção, alteração e exclusão da planilha de voltas e sua decomposição até a 3FN. Incluir diagramas, ordem de execução e reflexão sobre PK/FK. Após revisão, marcar o commit entregue com `entrega-semana-15` e registrar o link no AVA.

## BD · Semana 16 — implementação física

- [ ] **Carga reproduzível.** Preparar `database/02_dml.sql` com pelo menos cinco registros em cada uma das 14 tabelas. Conferir contagens e incluir dois pilotos na mesma sessão, setores conhecidos, voltas de boxes e alocações com e sem estoque para testar as análises e a parada.
- [ ] **Índices.** Em `database/03_indices.sql`, avaliar ao menos um índice simples e um composto com consultas reais. Conferir os índices já criados por PK e UNIQUE, carregar volume representativo em banco de teste, atualizar estatísticas e comparar o mesmo `EXPLAIN ANALYZE` antes e depois. Registrar plano, tempo observado e custo de escrita.
- [ ] **Privilégios.** Em `database/04_seguranca.sql`, definir admin, analista de leitura e `deltadrive_app` com os privilégios necessários às rotas, incluindo exclusão dos cadastros permitidos. Demonstrar consulta aceita e DELETE negado como analista.
- [ ] **Pit stop atômico.** Em `database/05_transacoes.sql`, marcar a volta de entrada, gravar a parada, debitar um jogo e abrir o stint seguinte. Demonstrar COMMIT com estoque e ROLLBACK sem estoque, comparando volta, parada, alocação e stints antes e depois.
- [ ] **Entregar evidências.** Guardar planos de execução, teste de permissões e resultados da transação em `docs/evidencias/bd/`. Incluir no README a reflexão sobre índices e menor privilégio e preparar a apresentação de BD de três minutos.

## API · Semana 8 — seis etapas sobre o projeto Maven existente

Todas as rotas de negócio usam o prefixo `/api/v1`.

1. [ ] **Mapeamento.** Implementar entidades e repositórios das 14 tabelas, chaves compostas, relações LAZY e leitura imutável da `vw_volta`. Subir a aplicação com o DDL validado, consultar a view e confirmar UP em `/actuator/health`.
2. [ ] **Cadastros e erros.** Implementar CRUD de equipes, pilotos, circuitos, eventos, sessões, carros e compostos com controllers, services, repositories e DTOs. Verificar criação com 201 e Location, exclusão com 204, dados inválidos com 400, ID ausente com 404 e duplicidade ou dependentes com 409. Padronizar status, erro, mensagem, caminho, timestamp e campos inválidos.
3. [ ] **Paginação e filtros.** Expor página inicial zero, tamanho padrão 20, limite 100, ordenação e totais. Filtrar pilotos por nacionalidade/equipe/temporada, eventos por temporada/circuito, sessões por evento/tipo, carros por equipe/temporada e voltas por piloto/composto/validade. Conferir conteúdo e total em duas páginas de resultados conhecidos.
4. [ ] **Autenticação e perfis.** Implementar registro público como ANALISTA, login com BCrypt e JWT, promoção restrita ao ADMIN e autorização por rota. ANALISTA consulta, ENGENHEIRO também registra dados de pista e ADMIN gerencia cadastros e usuários. Validar 401 e 403 no formato comum, inclusive no filtro de segurança. Abrir Swagger e testar o botão Authorize.
5. [ ] **Pista e análises.** Implementar consulta e registro de stints e voltas, leitura e atualização de setups e consulta das alocações. Rejeitar com 422 stint de piloto fora da equipe na temporada. Implementar pit stop transacional e testar duas solicitações disputando o último jogo. Falta de estoque deve devolver 409 e preservar os dados.
   - [ ] Calcular degradação por stint e composto pela regressão do tempo sobre a idade do pneu, em ms/volta. Com menos de três voltas elegíveis, devolver valor nulo.
   - [ ] Comparar os três setores das melhores voltas de dois pilotos na mesma sessão. Calcular média, desvio padrão e melhor volta por stint. Excluir voltas inválidas, de entrada e de saída dos boxes nas três análises e conferir os resultados com SQL.
6. [ ] **Testes, deploy e apresentação.** Automatizar em JUnit 5/MockMvc e reproduzir em Postman os oito casos da especificação: registro, login, consulta autenticada, token ausente, perfil insuficiente, setor negativo, ID inexistente e pit stop sem estoque. Verificar o estado do banco após o 409.
   - [ ] Versionar a coleção em `docs/postman/`, salvando o token do login em variável. Publicar a API com Docker no Render, PostgreSQL e credenciais de `deltadrive_app` por ambiente.
   - [ ] Validar health, `/swagger-ui.html` e a coleção contra a URL pública. Registrar respostas e GIF em `docs/evidencias/`, incluir `requests.http`, instruções locais, URL e reflexão sobre produção no README. Preparar o pitch da API de dez minutos.
