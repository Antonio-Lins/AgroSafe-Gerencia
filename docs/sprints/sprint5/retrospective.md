# Ata de Sprint Retrospective - Sprint 5 (AgroSafe)

* **Projeto:** AgroSafe · **Release:** 3 · **Sprint:** 5
* **Data:** 18/12/2026
* **Horário (Timebox):** 18:45 às 19:30 (45 minutos)
* **Participantes:** João Gabriel (QA), Antonio Lins (PO + DevOps), Joaquim Laureano (SM)

## 1. Pauta da Reunião
1. Análise de métricas: *burndown* e *velocity*.
2. Acompanhamento das ações da Retrospectiva da Sprint 4.
3. Revisão dos 9 riscos do projeto.
4. Dinâmica de melhoria contínua (o que foi bem, o que pode melhorar).
5. Plano de ação para a Sprint 6.

## 2. Resumo da sprint (contexto)
* **Meta:** gestão de usuários (EP09: US-29 a US-32).
* **Entregue:** 16 de 16 pts · 4/4 US concluídas. Os 5 drivers da sprint (D3, D6, D7, D8 e D9) também foram concluídos.
* **Contexto:** a sprint planejou 16 pontos, 56,8 % abaixo da Sprint 4 (37). US-29 e US-31 (5 pts cada) foram as maiores do ciclo.

## 3. Acompanhamento das ações da Sprint 4

| Ação | Responsável | Situação | Evidência |
|---|---|---|---|
| Adicionar `npm run test:ci` ao job `frontend` do `ci.yml` | Antonio | Concluída | Registrado na Review da Sprint 4 |
| Padronizar Java no `pom.xml`, README, CI e release notes | Antonio | Pendente | Sem ticket na Sprint 5 |
| Criar o cenário `@smoke` (login → painel) | João Gabriel | Pendente | Sem ticket na Sprint 5 |
| Cobrir cancelamento e recusa de colheita e geração e cancelamento de lote | João Gabriel | Pendente | Sem ticket na Sprint 5 |
| Abrir PRs até o meio da sprint e limitar as US em revisão | Todos | Não atingida | No levantamento do quadro, 11 pts em revisão e 5 pts em andamento |
| Definir evidência final e data de encerramento de D2, D4, D5 e D6 | Antonio | Parcial | D6 concluído; D2, D4 e D5 sem registro de encerramento |
| Dividir US acima de 5 pts e ordenar dependências | Joaquim | Concluída | Nenhuma US da Sprint 5 acima de 5 pts |
| Planejar a tela de cancelamento de aplicação e colheita | Antonio | Pendente | Sem ticket na Sprint 5 |

## 4. Dinâmica de melhoria contínua

### O que foi bem (manter)
| # | Ponto |
|---|-------|
| 1 | Meta cumprida: 4 de 4 US e 16 de 16 pontos (100 % de previsibilidade) |
| 2 | Gestão de usuários concluída em uma sprint: cadastro, edição, desativação e listagem |
| 3 | 5 drivers concluídos (D3, D6, D7, D8 e D9), com avanço em confiabilidade, auditabilidade e usabilidade |
| 4 | US pequenas, nenhuma acima de 5 pontos |
| 5 | Carga equilibrada em pontos entre as três pessoas (5, 6 e 5) |

### O que pode melhorar (problemas)
| # | Ponto |
|---|-------|
| 1 | Revisão acumulada no fim, repetindo as Sprints 2 e 4: no levantamento do quadro, nenhum ponto estava concluído |
| 2 | Volume planejado bem abaixo da média do projeto (16 contra 38,6 pontos) |
| 3 | Ações de qualidade da Sprint 4 sem ticket visível no quadro (Java, `@smoke`, cobertura de `colheita`) |
| 4 | Drivers seguem sem pontos, o que esconde parte do esforço da sprint |

## 5. Métricas

* **Velocity:** 16 pontos entregues (Sprint 1: 49 · Sprint 2: 37 · Sprint 3: 54 · Sprint 4: 37). Média das cinco sprints: 38,6 pontos.
* **Previsibilidade:** 100 % (16 de 16).
* **Carga por pessoa:** Antonio 5 pts · Joaquim 6 pts · João 5 pts, além dos drivers (2, 2 e 1, respectivamente).
* **Burndown (ideal):** 16 pontos em 8 dias úteis, ou 2 pontos por dia (tabela em `docs/metricas.md`).
* **Conclusões para o próximo ciclo:** confirmar a capacidade no planning e abrir as revisões mais cedo.

## 6. Plano de Ação (Sprint 6)

| Melhoria Identificada | Ação Prática | Responsável | Prazo | Status |
|---|---|---|---|---|
| Revisão acumulada no fim | Limitar a 2 itens em revisão ao mesmo tempo e revisar PRs em até 1 dia útil | Todos | Sprint 6 | Pendente |
| Ações de qualidade sem ticket | Criar tickets para Java, `@smoke` e cobertura de `colheita` | Joaquim | Planning da Sprint 6 | Pendente |
| Capacidade incerta | Confirmar a disponibilidade de cada pessoa antes de definir os pontos | Antonio | Planning da Sprint 6 | Pendente |
| Drivers D2, D4 e D5 sem situação registrada | Conferir no Jira e anexar a evidência final | Antonio | Sprint 6 | Pendente |
| Cancelamento só pela API | Criar o ticket da tela de cancelamento e planejá-la | Antonio | Planning da Sprint 6 | Pendente |

*Nota: na próxima Planning ou Retrospective, o Scrum Master deve abrir esta tabela para verificar o que foi concluído.*

## 7. Revisão dos 9 Riscos do Projeto

| ID | Descrição do Risco | Status Atual (Nesta Sprint) | Ação de Mitigação / Observação |
|---|---|---|---|
| R01 | Instabilidade ou atraso na configuração do ambiente de testes | Controlado | CI com 3 jobs |
| R02 | Dificuldade na migração do banco para PostgreSQL | Mitigado | Manter o teste das migrações Flyway no CI |
| R03 | Falta de clareza nos critérios de aceitação | Controlado | 4 de 4 US entregues; manter o refinamento antes do planning |
| R04 | Atraso por sobrecarga de um membro | Controlado | Carga de 5 a 6 pts por pessoa |
| R05 | Divergência de versões de ferramentas | Em aberto | Sem registro de que o Java foi padronizado |
| R06 | Ausência de registro de evidências de testes | Em monitorização | Anexar as evidências dos drivers e da release |
| R07 | Falha na comunicação síncrona de impedimentos | Em monitorização | Registrar bloqueios no Jira conforme os acordos de trabalho |
| R08 | Problemas com testes automatizados (Cucumber/Cypress) | Em aberto | Sem registro de implementação do `@smoke` |
| R09 | Escopo desalinhado com as expectativas da disciplina | Controlado | EP09 (gestão de usuários) entregue |
