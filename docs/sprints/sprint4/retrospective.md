# Ata de Sprint Retrospective - Sprint 4 (AgroSafe)

* **Projeto:** AgroSafe · **Release:** 3 · **Sprint:** 4
* **Data:** 10/12/2026
* **Horário (Timebox):** 18:45 às 19:30 (45 minutos)
* **Participantes:** João Gabriel (QA), Antonio Lins (PO + DevOps), Joaquim Laureano (SM)

## 1. Pauta da Reunião
1. Análise de métricas: *burndown* e *velocity*.
2. Acompanhamento das ações da Retrospectiva da Sprint 3.
3. Revisão dos 9 riscos do projeto.
4. Dinâmica de melhoria contínua (o que foi bem, o que pode melhorar).
5. Plano de ação para a Sprint 5.

## 2. Resumo da sprint (contexto)
* **Meta:** rastreabilidade por lote (EP10: US-33 a US-37) e histórico do talhão (EP08: US-23 a US-25).
* **Entregue:** 37 de 37 pts · 8/8 US concluídas. Os 4 tickets de drivers de qualidade (D2, D4, D5 e D6) seguem em andamento, por serem verificações contínuas.
* **Contexto:** a sprint planejou 37 pontos, 31,5 % abaixo da Sprint 3 (54) e 20,7 % abaixo da média das três primeiras sprints (46,7). O EP10 concentrou 24 pts (65 %) e o EP08, 13 pts (35 %). A US-34 (8 pts) foi a maior do ciclo.

## 3. Acompanhamento das ações da Sprint 3

| Ação | Responsável | Situação | Evidência |
|---|---|---|---|
| Adicionar `npm run test:ci` ao job `frontend` do CI | Joaquim | **Pendente** | Sem ticket na Sprint 4 (quadro com 8 US e 4 drivers) |
| Padronizar a versão do Java no `pom.xml`, README, CI e release notes | Antonio | **Pendente** | Sem ticket na Sprint 4; segue desde a Sprint 1 |
| Criar o cenário `@smoke` (login → painel) | Joaquim | **Pendente** | Sem ticket na Sprint 4 |
| Cobrir os fluxos de cancelamento e recusa de colheita (pacote `colheita`) | Joaquim | **Pendente** | Sem ticket na Sprint 4 |
| Confirmar a capacidade por pessoa no planning e acompanhar o quadro | Antonio | Concluída | 37 pts planejados, abaixo da média, com carga de 11 a 13 pts por pessoa |
| Preencher a ata de planning no mesmo dia da cerimônia | Antonio | Em andamento | Manter |

## 4. Dinâmica de melhoria contínua

### O que foi bem (manter)
| # | Ponto |
|---|-------|
| 1 | Meta cumprida pela segunda sprint seguida: 8 de 8 US e 37 de 37 pontos (100 % de previsibilidade) |
| 2 | Planejamento com capacidade realista: 37 pontos, abaixo da média, com carga equilibrada entre as três pessoas (13, 13 e 11 pts) |
| 3 | Rastreabilidade completa do lote em uma sprint: geração, consulta, listagem por talhão e período, cancelamento e exportação do relatório |
| 4 | Histórico do talhão entregue com filtros, autor e dados de cancelamento, fechando o pendente da Sprint 3 |
| 5 | Drivers de qualidade (D2, D4, D5 e D6) acompanhados como tickets no quadro, ligando a qualidade ao backlog |

### O que pode melhorar (problemas)
| # | Ponto |
|---|-------|
| 1 | Revisão acumulada no fim: no último levantamento do quadro, a US-34 (8 pts) e a US-36 (3 pts) estavam em revisão, ou seja, 11 dos 37 pontos (30 %) |
| 2 | As quatro ações de qualidade da Sprint 3 (testes do frontend no CI, Java, `@smoke` e cobertura de `colheita`) ficaram sem ticket e seguem pendentes |
| 3 | Os drivers D2, D4, D5 e D6 continuam em andamento, sem pontos e sem critério de encerramento, o que dificulta saber quando estão concluídos |
| 4 | Dependência encadeada no EP10: as US-34 a US-37 dependem da US-33, e a US-34 (8 pts) é grande para uma única entrega |
| 5 | O cancelamento segue só pela API: não há ticket de tela de cancelamento, embora o histórico e o lote já exibam dados de cancelamento |
| 6 | Versão do Java ainda divergente entre `pom.xml`, README, CI e release notes (pendente desde a Sprint 1) |

## 5. Métricas

* **Velocity:** 37 pontos entregues (Sprint 1: 49 · Sprint 2: 37 · Sprint 3: 54). Média das quatro sprints: 44,3 pontos.
* **Previsibilidade:** 100 % (37 de 37), igual à Sprint 3 e acima dos 92,5 % da Sprint 2.
* **Carga por pessoa:** Antonio 13 pts · Joaquim 13 pts · João 11 pts. A distribuição voltou a ficar equilibrada, bem mais que na Sprint 3 (15 a 20 pts por pessoa).
* **Burndown (ideal):** 37 pontos em 8 dias úteis (01/12 a 10/12), ou 4,6 pontos por dia (tabela em `docs/metricas.md`). Na reta final, 11 pontos ainda estavam em revisão, o que indica queima concentrada no fim, como na Sprint 2.
* **Conclusões para o próximo ciclo:** a queda para 37 pontos foi uma escolha de capacidade e se confirmou com 100 % de previsibilidade. A Sprint 5 deve planejar entre 40 e 45 pontos (média das quatro sprints: ~44), reservando espaço para as ações de qualidade pendentes.

## 6. Plano de Ação (Sprint 5)

| Melhoria Identificada | Ação Prática | Responsável | Prazo | Status |
|---|---|---|---|---|
| Testes do frontend fora do CI | Adicionar `npm run test:ci` ao job `frontend` do `ci.yml`, com ticket no quadro | Antonio | Sprint 5 | Pendente |
| Versão do Java divergente | Padronizar Java no `pom.xml`, README, CI e release notes | Antonio | Início da Sprint 5 | Pendente |
| Sem teste de ponta a ponta | Criar o cenário `@smoke` (login → painel) | João Gabriel | Sprint 5 | Pendente |
| Cobertura baixa em `colheita` | Cobrir cancelamento e recusa de colheita e a geração e o cancelamento de lote | João Gabriel | Sprint 5 | Pendente |
| Revisão acumulada no fim da sprint | Abrir PRs até o meio da sprint e limitar as US em revisão ao mesmo tempo | Todos | Sprint 5 | Pendente |
| Drivers sem critério de encerramento | Definir a evidência final e a data de encerramento de D2, D4, D5 e D6 | Antonio | Planning da Sprint 5 | Pendente |
| US grandes e encadeadas | Dividir no refinamento as US acima de 5 pts e ordenar as dependências | Joaquim | Planning da Sprint 5 | Pendente |
| Cancelamento só pela API | Planejar a tela de cancelamento de aplicação e colheita | Antonio | Planning da Sprint 5 | Pendente |

*Nota: na próxima Planning ou Retrospective, o Scrum Master deve abrir esta tabela para verificar o que foi concluído.*

## 7. Revisão dos 9 Riscos do Projeto

| ID | Descrição do Risco | Status Atual (Nesta Sprint) | Ação de Mitigação / Observação |
|---|---|---|---|
| R01 | Instabilidade ou atraso na configuração do ambiente de testes | Controlado | CI com 3 jobs rodando a cada PR |
| R02 | Dificuldade na migração do banco para PostgreSQL | Mitigado | Teste das migrações Flyway em PostgreSQL 16 segue no CI |
| R03 | Falta de clareza nos critérios de aceitação | Controlado | 8 de 8 US entregues na sprint; manter o refinamento antes do planning |
| R04 | Atraso por sobrecarga de um membro | Controlado | 37 pts planejados, com carga de 11 a 13 pts por pessoa |
| R05 | Divergência de versões de ferramentas | Em aberto | Java ainda divergente entre `pom.xml`, README, CI e release notes; ação na Sprint 5 |
| R06 | Ausência de registro de evidências de testes | Em monitorização | Consolidar as evidências da Release 3; ainda não há evidência por PR |
| R07 | Falha na comunicação síncrona de impedimentos | Em monitorização | Registrar bloqueios no Jira conforme os acordos de trabalho |
| R08 | Problemas com testes automatizados (Cucumber/Cypress) | Em aberto | Nada implementado; priorizar o `@smoke` na Sprint 5 |
| R09 | Escopo desalinhado com as expectativas da disciplina | Controlado | EP10 (rastreabilidade) e EP08 (histórico) entregues conforme a priorização do PO |
