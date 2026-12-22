# AgroSafe — Relatório de Qualidade da Release 3

**Release:** 3 — Sprints 4 e 5  
**Data de consolidação:** 21/12/2026  
**Responsável pela qualidade (QA):** João Gabriel Caetano  
**Product Owner e DevOps:** Antonio Lins  
**Scrum Master:** Joaquim Laureano  
**Repositório:** [AgroSafe-Gerencia](https://github.com/Antonio-Lins/AgroSafe-Gerencia)  
**Tecnologias:** Java 25, Spring Boot, PostgreSQL, React, JUnit, Mockito, Vitest, Cypress e Cucumber.

## 1. Objetivo e escopo

Este relatório consolida a qualidade do incremento da Release 3, os resultados da regressão, as métricas do Plano de Qualidade, os riscos tratados e os defeitos identificados. A data de referência é 21/12/2026, conforme a conclusão dos tickets informada pela equipe. O documento não substitui o aceite formal do PO na Review nem o relatório de processo ou de pipeline.

A Sprint 4 ampliou a auditabilidade e a rastreabilidade do sistema. A Sprint 5 incorporou a gestão de usuários e consolidou os atributos de qualidade do produto.

| Sprint | Entregas funcionais | USs concluídas | Story Points concluídos |
|---|---|---:|---:|
| 4 | Histórico, filtros, autoria, dados de cancelamento, geração e consulta de lotes, listagem, preservação e exportação | 8 | 37 |
| 5 | Cadastro, edição, desativação lógica e listagem de usuários | 4 | 16 |
| **Release 3** | **Histórico, rastreabilidade e gestão de usuários** | **12** | **53** |

A conclusão das histórias e dos tickets de drivers foi informada pela equipe. A aplicação móvel nativa permanece fora do escopo; o acesso em campo é atendido pela interface web responsiva.

## 2. Estratégia de testes e regressão

A Release 3 manteve testes unitários, de integração e de regressão da API, testes específicos com PostgreSQL e testes de interface. Além disso, introduziu a automação E2E com Cypress e Cucumber, incluindo uma suíte smoke e execução no CI. O uso de Gherkin facilita a comunicação dos cenários de negócio e das exceções.

| Camada ou atividade | Instrumento | Resultado relatado |
|---|---|---|
| Backend | JUnit, Mockito, Spring Boot Test e MockMvc; execução de Maven Wrapper | Regressão aprovada |
| Banco de dados | PostgreSQL, Flyway, JPA e testes de rollback/concorrência | Testes específicos aprovados |
| Frontend | Vitest e React Testing Library | Regressão aprovada |
| Qualidade estática e compilação | ESLint e build do React | Aprovados |
| E2E | Cypress + Cucumber, suíte completa e smoke | Regressões aprovadas |
| Usabilidade | DevTools em 360 px, checklist D7 e evidências D8 | Telas avaliadas aprovadas; listagem de usuários não avaliada |
| Integração contínua | GitHub Actions | PRs revisados e verificações finais aprovadas segundo a equipe |

### 2.1. Inventário de testes

| Indicador | Quantidade | Base da contagem |
|---|---:|---|
| Métodos de teste no backend | **307** | Snapshot atualizado de 21/12: 294 métodos com `@Test` e 13 com `@ParameterizedTest`, em 38 classes de teste |
| Declarações de testes no frontend | 185 | Snapshot de 19/12, anterior às últimas complementações da US-31, em 21 arquivos; não representa o total final confirmado |
| Cenários E2E | **74** | Inventário Cypress atualizado de 21/12, incluindo cada linha dos exemplos dos esquemas de cenário, em 14 arquivos feature |
| Cenários E2E smoke | **22** | Subconjunto dos 74 cenários, identificado por `@smoke` |

Ao final da Sprint 4, a suíte E2E tinha 63 cenários, dos quais 20 smoke, conforme o planejamento da Sprint 5 e o histórico informado. O inventário atual representa acréscimo de 11 cenários E2E e 2 smoke. Contagens de código não equivalem ao total de invocações do JUnit/Vitest: testes parametrizados podem executar múltiplos casos. O último total de execução do Vitest e o número final de invocações JUnit não foram disponibilizados em relatório numérico. A aprovação das regressões foi confirmada pelo QA; a análise documental não constitui uma nova execução.

### 2.2. Cobertura de código do backend

Fonte: relatório JaCoCo em CSV, obtido em 21/12/2026 após a regressão. Os percentuais são calculados por elementos cobertos divididos pelo total (cobertos + não cobertos).

| Métrica | Cobertos | Total | Cobertura |
|---|---:|---:|---:|
| Instruções — backend | 3.581 | 3.723 | **96,19%** |
| Branches — backend | 187 | 212 | **88,21%** |
| Linhas — backend | 925 | 946 | **97,78%** |
| Linhas — camada service (Q-01) | 405 | 417 | **97,12%** |
| Instruções — camada service | 1.509 | 1.611 | 93,67% |
| Branches — camada service | 119 | 134 | 88,81% |

A métrica Q-01 considera as 10 classes cujo nome termina em `Service`, conforme o foco na camada de regras de negócio. A meta de 70% de linhas foi superada em 27,12 pontos percentuais. No conjunto das 60 classes contempladas no JaCoCo, a cobertura de instruções passou de aproximadamente 86% ao fim da Sprint 3 para 96,19% (+10,19 p.p.); a cobertura de branches passou de aproximadamente 69% para 88,21% (+19,21 p.p.). Os valores históricos são aproximados, e a comparação não implica identidade da base de código.

### 2.3. Execução reproduzível

| Atividade | Diretório | Comando |
|---|---|---|
| Regressão backend | `backend/` | `./mvnw -B clean verify` (Windows: `.\mvnw.cmd -B clean verify`) |
| Testes PostgreSQL | `backend/` | `./mvnw -B -Dtest=FlywayMigrationIT,AplicacaoRollbackIT,UsuarioConcorrenciaIT test` (com o perfil de migração e o banco de testes configurados) |
| Testes frontend | `frontend/` | `npm run test:ci` |
| Lint e build | `frontend/` | `npm run lint` e `npm run build` |
| E2E completo | `frontend/` | `npm run e2e:run` |
| E2E smoke | `frontend/` | `npm run e2e:smoke` |

Os testes E2E requerem frontend e backend de teste disponíveis. Os testes PostgreSQL devem usar banco exclusivo de teste, nunca a base de produção. Os relatórios JaCoCo e Surefire são gerados no backend; as evidências Cypress são produzidas conforme a configuração do CI. A infraestrutura e suas credenciais de teste permanecem documentadas no projeto, sem publicação de segredos neste relatório.

## 3. Indicadores do Plano de Qualidade

Os resultados abaixo consolidam as evidências disponíveis até 21/12. A expressão “não apurado” é um resultado de medição documentado, não um campo a preencher. As metas originais foram preservadas. Nos indicadores Q-09 e Q-10, a cobertura por existência de teste é apresentada ao lado da cobertura mais rigorosa, evitando confundi-la com cobertura completa.

| ID | Indicador | Meta original | Resultado R3 | Avaliação |
|---|---|---|---|---|
| Q-01 | Cobertura de linhas nos services | ≥70% (mín. 60%) | **97,12% (405/417)** | Atingida |
| Q-02 | Bugs críticos/altos em aberto | 0 | **0**, conforme QA | Atingida |
| Q-03 | Cenários Gherkin de aceite executados e aprovados | 100% (mín. 95%) | Regressões aprovadas; percentual de aceite não apurado | Não comprovada integralmente |
| Q-04 | USs prontas com Gherkin de sucesso e exceção | 100% | **100% na S5 (4/4)**; total R3 não apurado | S5 comprovada documentalmente |
| Q-05 | PRs integrados com revisão de outro integrante | 100% | **100% informado** | Atingida segundo relato |
| Q-06 | Execuções verdes do CI da main | ≥90% (mín. 80%) | **100% de aprovações finais informado**; percentual histórico por tentativa não apurado | Aprovação final relatada; taxa histórica não comprovada |
| Q-07 | Casos críticos de cálculo e bloqueio | 6/6 na R3; 7/7 na R4 | **6/6 (100% dos aplicáveis)** | Atingida na R3 |
| Q-08 | Cenário integrado A/B | 5/6 na R3; 6/6 na R4 | Fluxos cobertos separadamente; cenário integrado PostgreSQL não apurado | Não comprovada pelo método previsto |
| Q-09 | Regras com teste direto na API | 100% (mín. 90%) | **85,71% (6/7 regras-base)** com algum teste direto; **57,14% (4/7)** integralmente cobertas | Abaixo do mínimo no recorte avaliado |
| Q-10 | Rotas com testes de autorização | 100% | **86,96% (20/23)** com algum teste negativo; **60,87% (14/23)** com todos os bloqueios negativos aplicáveis | Abaixo da meta |
| Q-11 | Endpoints PUT/DELETE para aplicação/colheita | 0; 100% tentativas negadas | **0 endpoints; 4/4 tentativas negadas** | Atingida |
| Q-12 | Cancelamentos com motivo, autor e horário | 100% | Testes de auditoria aprovados; taxa real não apurada por consulta SQL | Evidência automatizada positiva; percentual não comprovado |
| Q-13 | Cenários de preservação do histórico | 3/3 ao fim da R4 | **3/3 (100%)** | Antecipada na R3 |
| Q-14 | Telas entregues aprovadas em 360 px | 100% | **80% (4/5 novas páginas)**; **90,91% (10/11 páginas totais)** | Abaixo da meta; uma página não avaliada |
| Q-15 | Nota média de usabilidade com 3–5 pessoas | ≥4/5 (mín. 3,5) | Testes técnicos realizados; nota de usuários não medida | Não apurada formalmente |

### 3.1. Detalhamento dos indicadores de cobertura funcional e autorização

**Q-09:** o recorte de sete regras-base foi extraído das observações do Plano de Qualidade. Campos obrigatórios e carência possuem cobertura direta parcial, por isso entram no indicador de existência de teste, mas não como integralmente cobertos. A data futura é validada pelo service e pela interface; o Cypress confirma que a requisição inválida não chega à API. Não foi localizado teste direto desse caso via API.

| Regra-base | Evidência | Classificação |
|---|---|---|
| Campos obrigatórios | `ColheitaIntegracaoTest` e testes de cadastro/edição de usuários | Parcial |
| Carência inteira > 0 | `ValidacaoCadastrosIntegracaoTest` cobre nula, zero e negativa; decimal testado na interface | Parcial |
| Código de talhão único | `ValidacaoCadastrosIntegracaoTest` | Integral |
| Impedir exclusões com histórico | `ImutabilidadeRegistrosIntegracaoTest`, D6 | Integral |
| Impedir aplicação futura | `AplicacaoServiceTest` e `registrar-aplicacao-tela.feature` | Sem teste direto por API identificado |
| Bloquear colheita em quarentena | `ColheitaIntegracaoTest` | Integral |
| Exigir motivo de cancelamento | `CancelamentoIntegracaoTest` | Integral |

Assim, 6/7 regras possuem algum teste direto (85,71%) e 4/7 possuem cobertura integral no recorte (57,14%). Esses percentuais não representam um inventário exaustivo de todas as validações da aplicação.

**Q-10:** a API possui 26 endpoints de negócio mapeados, dos quais 3 são públicos (ping, login e logout) e 23 exigem autenticação. Entre os 23 protegidos, 20 têm pelo menos um teste negativo explícito (86,96%), e 14 têm testes para todos os bloqueios negativos aplicáveis (60,87%). A configuração do Spring Security exige autenticação para todas as rotas protegidas. Isso não equivale a testar isoladamente todas as rotas.

Rotas protegidas sem teste explícito individual de HTTP 401 identificado: GET `/talhoes/{id}`, PUT e DELETE `/talhoes/{id}`, GET `/defensivos/{id}`, POST `/defensivos`, PUT `/defensivos/{id}`, POST `/aplicacoes`, PATCH `/aplicacoes/{id}/cancelamento` e PATCH `/colheitas/{id}/cancelamento`. Seis desses endpoints exclusivos do Gestor já possuem testes de HTTP 403 para Operador. Evidências principais: `AuthIntegracaoTest`, `AcessoPorPerfilIntegracaoTest`, `HistoricoTalhaoIntegracaoTest` e testes de integração de usuários e lotes.

**Q-08:** há testes separados do maior período de carência, do bloqueio e liberação da colheita e do recálculo após cancelamento. Não existe no snapshot revisado um teste único do cenário A/B da seção 11 com PostgreSQL. Os testes específicos desse banco cobrem migrações, rollback e concorrência de usuários, sem cumprir a forma de medição integral do Q-08.

### 3.2. Usabilidade e responsividade (Q-14 e Q-15)

O inventário do `App.jsx` apresenta 11 páginas: login, painel, talhões, defensivos, aplicação, colheita, histórico, listagem de lotes, detalhes de lote, cadastro de usuário e listagem de usuários. Os modais integram suas respectivas páginas. Pela confirmação do QA de que somente a listagem de usuários não foi avaliada, o resultado global é 10/11 (90,91%).

Das cinco novas páginas da Release 3 — histórico, listagem de lotes, detalhes de lote, cadastro de usuário e listagem de usuários — quatro foram avaliadas (80%). O indicador Q-14 usa esse recorte. As validações D7 e D8 complementam o histórico de testes manuais e confirmam o uso das telas de campo em 360 px. A listagem de usuários e seus modais não foram classificados como incompatíveis: não houve execução da validação móvel.

O Q-15 exige questionário com 3 a 5 participantes. Não houve nota formal informada. Os testes técnicos de D7, D8 e D9 não substituem essa medição e não foi calculada média artificial.

## 4. Drivers de qualidade

Todos os tickets de drivers da Release 3 foram concluídos segundo a equipe. O encerramento dos tickets não elimina a necessidade de regressão nem certifica métricas adicionais que não foram medidas.

| Driver | Evidência e resultado |
|---|---|
| D1 — Bloqueio de colheita em quarentena | Testes de serviço, API e Cypress verificam recusa de colheita em quarentena e liberação no dia permitido. |
| D2 — Cálculo correto da data de liberação | Testes da maior carência, limites de data, fuso e recálculo após cancelamento. Q-07: 6/6 aplicáveis. |
| D3 — Consistência entre aplicação e talhão | `AplicacaoRollbackIT` ampliado para quatro cenários de falha, incluindo primeira aplicação e cancelamento da última aplicação ativa. Zero inconsistências nos quatro cenários segundo o PR; preservação da data e da auditoria. |
| D4 — Imutabilidade de aplicações e colheitas | Ausência de endpoints PUT/DELETE e quatro tentativas indevidas negadas. Recusa de exclusão de cadastros com histórico. |
| D5 — Cancelamento justificado | Motivo inválido recusado, autoria e horário registrados, histórico e lote cancelado preservados. |
| D6 — Preservação do histórico | Tratamento de falhas de integridade na exclusão com `flush()` e retorno 422; cinco cenários em `HistoricoUsuarioPreservadoIntegracaoTest`: exclusões recusadas, integridade após edição, vínculo após desativação e consulta idempotente. |
| D7 — Uso em celular | Aplicação, colheita e painel validados em 360 px, sem excesso de largura horizontal. Nove evidências e checklist de regressão. |
| D8 — Estado do talhão visível de imediato | Validação manual em 360 × 800 px no painel e na listagem de talhões, perfil Operador. Estado por cor e texto, data de liberação visível e disponibilidade da ação de colher conforme estado/permissões. Evidências anexadas ao SCRUM-36. |
| D9 — Poucos passos para registrar | Data de colheita preenchida com hoje, foco automático em quantidade/defensivo e link de retorno ao painel. A redução de interações é observável na implementação; não foi informada contagem formal de toques para confirmar o limite de cinco. |

Evidências específicas do D7 estão em `docs/plano-de-testes-d7.md`, `docs/checklist-regressao-d7.md` e `docs/sprints/evidencias/d7/`, conforme o PR. O PR D3 consolida seu plano de testes e os resultados de rollback. D6 e D9 foram entregues em PR conjunto. O D8 foi registrado diretamente no Jira com capturas do painel e da listagem de talhões.

## 5. Defeitos e ocorrências

| Registro | Descrição | Tratamento e situação |
|---|---|---|
| Bug S4 — recarregamento de rotas SPA | Ao recarregar determinadas páginas, a aplicação apresentava JSON ou erro em vez da interface. | Correção no roteamento/proxy do frontend; seis cenários E2E de recarregamento presentes na suíte atual. **Corrigido**, sem recorrência informada. |
| Ocorrência S4 — CI após merge do PR #47 | Uma verificação backend falhou na main após integração de PR documental, apesar das verificações anteriores verdes. | O histórico contém ao menos essa tentativa não verde. As aprovações finais da CI foram confirmadas posteriormente; não atribuir taxa histórica de 100% sem extrato das execuções. |
| Ocorrência S5 — timeout no E2E de exportação PDF | Um cenário de exportação de lote ativo excedeu 30 segundos esperando a resposta HTTP. | Reexecução isolada, regressão completa e smoke passaram sem alteração de código. Causa não determinada; ocorrência isolada em monitoramento, sem confirmação de defeito do produto. |

**Balanço:** um defeito funcional identificado e corrigido; zero defeitos críticos ou altos em aberto ao fechamento, conforme informação do QA. A ocorrência de timeout não foi contabilizada como segundo bug confirmado. A falha de integração contínua também não foi tratada como defeito funcional sem evidência adicional.

## 6. Integração contínua e segurança

O pipeline da Release 3 consolidou as verificações de backend, frontend, PostgreSQL e E2E. O frontend passou a integrar a execução de testes automatizados ao CI, além de lint e build. A geração de relatórios JaCoCo, resultados JUnit e evidências de execução facilita o diagnóstico e o acompanhamento.

Todos os PRs integrados tiveram pelo menos uma revisão, segundo a confirmação da equipe. As verificações finais passaram. O indicador histórico do CI da main é mantido distinto das aprovações finais, devido à falha observada após o merge na Sprint 4.

A segurança básica foi verificada por testes de autenticação, autorização, criação e edição de usuários, desativação lógica e invalidação de sessões. O backend preserva usuários inativos e vínculos históricos, impede login indevido e protege o último Gestor ativo contra desativação concorrente. As senhas são codificadas por BCrypt; o teste de cadastro confirma que o hash é válido. A desativação não apaga registros históricos, e a alteração de perfil invalida a sessão anterior. As lacunas do Q-10 dizem respeito à cobertura explícita de testes, não a acessos indevidos observados.

## 7. Acompanhamento de riscos

A avaliação segue a planilha de acompanhamento de riscos das Sprints 4 e 5, sem reclassificação arbitrária das probabilidades ou severidades originais.

| Risco | Resultado do tratamento na R3 |
|---|---|
| RD-01 — cálculo/liberação | Mitigado por testes de limites, fuso, carência e rollback. |
| RD-02 — inconsistência transacional | Parcialmente tratado. Quatro cenários de rollback sem inconsistência; concorrência adicional de aplicações permanece como risco residual. |
| RD-03 — validações contornáveis | Mitigado por validações do backend e testes diretos; cobertura Q-09 ainda abaixo da meta. |
| RD-04 — alteração ou exclusão indevida | Mitigado pela imutabilidade e bloqueio de exclusões com histórico. |
| RD-05 — cancelamento sem auditoria | Mitigado por validação de motivo, autoria, horário, histórico e rollback. |
| RD-06 — perda/distorção de histórico | Mitigado por preservação de dados, desativação lógica e tratamento de concorrência na exclusão. |
| RD-07 — uso inadequado no celular | Mitigado nas telas de campo verificadas pelo D7/D8; listagem de usuários não avaliada (Q-14). |
| RD-08 — falha de conexão ou perda de formulário | Mitigado por tratamento de falha e preservação dos campos, com regressão e melhorias D9; operação offline não foi comprovada. |
| RD-09 — interpretação incorreta do estado | Parcialmente tratado por cor/texto, data e botão de colheita; teste formal com usuários da área não medido. |

Riscos mitigados não são considerados eliminados. A avaliação formal com usuários, a cobertura de testes e o monitoramento de condições concorrentes integram a estabilização final.

## 8. Encaminhamentos para a Release 4 (Sprint 6)

O escopo funcional web planejado foi concluído segundo a equipe; a próxima release é dedicada a estabilização, evidências e encerramento. Os encaminhamentos abaixo são recomendações do QA para o backlog de qualidade, com responsáveis por função, sem antecipar a rotação nominal dos papéis.

| Prioridade | Ação | Responsável por função | Critério objetivo de conclusão |
|---|---|---|---|
| Alta | Automatizar o cenário A/B completo (Q-08) | QA + desenvolvimento | 6/6 passos aprovados em teste de integração com PostgreSQL no CI |
| Alta | Complementar testes de validação direta (Q-09) | QA + desenvolvimento | Testar campos obrigatórios, carência decimal e aplicação futura via API; checklist de todas as regras da release, meta 100% e mínimo 90% |
| Alta | Completar testes de autorização (Q-10) | QA + desenvolvimento | 23/23 rotas protegidas com testes negativos aplicáveis; manter BCrypt e invalidação de sessão |
| Alta | Validar data-limite e concorrência residual (Q-07, RD-02) | QA + desenvolvimento | Colheita exatamente no dia posterior à liberação e testes de concorrência dos fluxos críticos; zero inconsistências nos cenários executados |
| Média | Validar listagem de usuários em 360 px (Q-14) | QA | Listagem, edição e desativação utilizáveis sem rolagem horizontal indevida; 100% das páginas avaliadas |
| Média | Realizar avaliação formal de usabilidade (Q-15, D9) | QA + PO | 3–5 participantes, nota média ≥4/5 (mínimo 3,5) e contagem dos toques desde o painel |
| Média | Consolidar rastreabilidade dos cenários de aceite e auditoria (Q-03, Q-04, Q-12) | QA + PO | Matriz Gherkin × testes; DoR das histórias; consulta SQL de homologação com zero cancelamentos incompletos |
| Média | Registrar histórico do CI e totais finais de execução (Q-06) | DevOps + QA | Extrato das execuções da main com numerador e denominador, relatórios JUnit, Vitest e Cypress |
| Média | Monitorar exportação PDF e repetir regressão completa | QA + DevOps | Suítes verdes no ambiente integrado; investigar e registrar eventual recorrência do timeout |

## 9. Conclusão e parecer de qualidade

A Release 3 entregou as funcionalidades planejadas de histórico, rastreabilidade e gestão de usuários, mantendo os fluxos de aplicação, quarentena, colheita e cancelamento. As regressões relatadas foram aprovadas; o único defeito funcional informado foi corrigido, e não há defeitos críticos ou altos abertos segundo o QA. A cobertura de código supera a meta da camada service, alcançando 97,12% de linhas, e a automação E2E foi consolidada no projeto.

O parecer do QA é **favorável à apresentação do incremento na Review e à continuidade para a Release 4**, com as limitações de medição e de cobertura explicitadas neste relatório. A aprovação formal da release é competência do PO e não é presumida. Não se declara cumprimento de 100% de todos os indicadores: Q-09, Q-10 e Q-14 estão abaixo das metas no escopo apurado; Q-03, Q-06 (taxa histórica), Q-08, Q-12 e Q-15 têm limitações de evidência. Q-04 foi confirmado na Sprint 5, mas não integralmente na Release 3. As ações de estabilização na seção 8 definem os tratamentos correspondentes.

## 10. Fontes e evidências de consolidação

- Planejamentos das Sprints 4 e 5 da Release 3 e respectivos planos de teste.
- Plano de Qualidade original e atualização da Release 3; resultados de Q-09, Q-10 e Q-14 consolidados conforme a interpretação final discutida com o QA (a planilha anterior conserva a leitura de cobertura integral).
- Planilhas de acompanhamento de riscos e Definition of Done das Sprints 4 e 5.
- Relatório JaCoCo `jacoco.csv` de 21/12/2026.
- Snapshots de código: backend `src(8).zip`, frontend `src(7).zip` e Cypress `cypress(1).zip`.
- PRs da gestão de usuários, D3, D6/D9 e D7, comentários e anexos do SCRUM-36 (D8), relato de regressão e confirmação do QA de aprovações finais.
- Arquivos do repositório: `docs/testes-e2e.md`, `docs/plano-de-testes-d7.md`, `docs/checklist-regressao-d7.md`, `docs/sprints/evidencias/d7/` e `.github/workflows/ci.yml`.

Este relatório encerra o registro documental dos resultados de qualidade conhecidos em 21/12/2026. Os critérios exclusivos da Release 4 não foram declarados como cumpridos antecipadamente.
