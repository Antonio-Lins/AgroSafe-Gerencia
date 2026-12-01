# AgroSafe — Sprint Planning 4

**Release:** 3 (Sprints 4 e 5)  
**Atualização:** 30/11/2026  
**Período da sprint:** a confirmar no Jira  
**Stack:** Spring Boot, PostgreSQL e React  
**Status:** planejamento atualizado conforme o board; aceite da equipe e capacidade a confirmar.

## 1. Equipe e responsabilidades

| Integrante | Papel na Release 3 | Responsabilidades |
|---|---|---|
| Antonio Lins | PO + DevOps | Priorização, critérios de aceite, desenvolvimento, CI e integração |
| Joaquim Laureano | Scrum Master | Cerimônias, impedimentos, acompanhamento da sprint e desenvolvimento |
| João Gabriel | QA | Plano de testes, revisão, métricas, regressão, registro de defeitos e desenvolvimento |

Todos os integrantes desenvolvem e testam suas próprias entregas. Os PRs do QA devem ser revisados por outro integrante.

## 2. Objetivos

**Release 3:** ampliar o sistema web com histórico auditável e rastreabilidade por lote, preservando o fluxo de aplicação, quarentena, colheita e cancelamento. Avaliar a gestão de usuários para a Sprint 5, condicionada à aprovação da ampliação de escopo e à capacidade.

**Sprint Goal:** disponibilizar o histórico de aplicações e colheitas por talhão, com filtros e dados de autoria e cancelamento, e permitir rastrear cada colheita aceita por meio de um lote consultável, preservando a integridade dos registros.

A exportação do relatório integra o escopo planejado. A gestão de usuários e o aplicativo móvel nativo não integram esta sprint; a interface web deve continuar responsiva.

## 3. Sprint Backlog

### 3.1 User Stories

A tabela reproduz as atribuições, estimativas e prioridades da captura atual do Jira. Todas as histórias abaixo estão em **Pronto para sprint**.

| Ticket | História | Épico | SP | Prioridade atual | Responsável |
|---|---|---|---:|---|---|
| SCRUM-65 | US-23: Consultar o histórico do talhão | EP08 — Histórico | 5 | Média | Joaquim |
| SCRUM-66 | US-24: Filtrar o histórico | EP08 — Histórico | 5 | Baixa | Joaquim |
| SCRUM-67 | US-25: Ver o autor e os dados de cancelamento de cada registro | EP08 — Histórico | 3 | Baixa | Joaquim |
| SCRUM-80 | US-33: Gerar um lote a cada colheita aceita | EP10 — Rastreabilidade | 5 | Alta | Antonio |
| SCRUM-81 | US-34: Consultar um lote e ver o que foi aplicado | EP10 — Rastreabilidade | 8 | Média | Antonio |
| SCRUM-82 | US-35: Listar lotes por talhão e período | EP10 — Rastreabilidade | 3 | Baixa | João |
| SCRUM-83 | US-36: Marcar lote como cancelado quando a colheita for cancelada | EP10 — Rastreabilidade | 3 | Baixa | João |
| SCRUM-84 | US-37: Exportar o relatório de rastreabilidade do lote | EP10 — Rastreabilidade | 5 | Média | João |
| | **Total** | | **37** | | |

### 3.2 Drivers de qualidade

| Ticket | Driver | Status atual | Prioridade atual | Coordenação proposta |
|---|---|---|---|---|
| SCRUM-30 | D2 — Cálculo correto da data de liberação | Em andamento | Média | João (QA) |
| SCRUM-32 | D4 — Imutabilidade de aplicações e colheitas | Em andamento | Média | João (QA) |
| SCRUM-33 | D5 — Cancelamento justificado | Em andamento | Média | João (QA) |
| SCRUM-34 | D6 — Preservação do histórico | Pronto para sprint | Média | João (QA) |

Os drivers aparecem sem responsável e sem Story Points na captura; a coordenação pelo QA é uma proposta, não uma atribuição já efetuada no Jira. D2, D4 e D5 são atividades em continuidade. D6 é o foco principal dos novos testes. Os drivers não somam pontos, mas consomem capacidade.

### 3.3 Distribuição de esforço

| Integrante | USs | SP | Foco |
|---|---|---:|---|
| Antonio | US-33 e US-34 | 13 | Geração e consulta detalhada de lotes; PO e DevOps |
| Joaquim | US-23, US-24 e US-25 | 13 | Histórico completo; Scrum Master |
| João | US-35, US-36 e US-37 | 11 | Listagem, cancelamento e exportação de lotes; QA |
| **Total** | **8 USs** | **37** | **4 drivers adicionais sem estimativa** |

A capacidade e a velocidade real das sprints anteriores não foram confirmadas. Se necessário, negociar com o PO a transferência da US-37 para a Sprint 5 (redução para 32 SP; João passa a 6 SP), preservando o Sprint Goal. Esta alternativa não altera o backlog registrado acima.

## 4. Priorização e sequência de execução

As prioridades da seção 3 são as atuais. Recomenda-se ao PO avaliar elevar SCRUM-65, SCRUM-67, SCRUM-81 e SCRUM-83 para Alta; SCRUM-66 e SCRUM-82 para Média; reduzir SCRUM-84 para Baixa. Avaliar também elevar D6 para Alta. Nenhuma dessas alterações é considerada aplicada.

1. **Alinhamento inicial:** confirmar funcionalidades existentes de aplicação, colheita e cancelamento; alinhar contratos da API, dados de auditoria e modelo de lote.
2. **Em paralelo:** Joaquim inicia SCRUM-65; Antonio inicia SCRUM-80; João prepara o plano de testes, verifica D2/D4/D5 e alinha os contratos para SCRUM-82/83/84.
3. **Histórico:** Joaquim evolui a consulta com filtros (SCRUM-66) e autoria/cancelamento (SCRUM-67).
4. **Rastreabilidade:** Antonio implementa SCRUM-81 após a base de geração de lotes; João implementa listagem e cancelamento de lotes (SCRUM-82/83), em paralelo quando os contratos estiverem definidos.
5. **Exportação:** João implementa SCRUM-84 reutilizando os dados da consulta de lote, com indicação de cancelamento.
6. **Integração e regressão:** validar o incremento completo no React, API REST e PostgreSQL, com CI verde e evidências de aceite.

## 5. Entregas e critérios de aceite resumidos

| US (Jira) | Resultado esperado |
|---|---|
| US-23 | Histórico do talhão em ordem do mais recente ao mais antigo; aplicações e colheitas, inclusive canceladas; tratamento de histórico vazio e talhão inexistente |
| US-24 | Filtros por período, tipo e defensivo; período inválido tratado; estado sem resultados |
| US-25 | Autor e data/hora do registro; motivo, autor e horário do cancelamento quando aplicável |
| US-33 | Código único por colheita aceita, associado ao talhão e à colheita; nenhuma geração em colheita recusada; rollback em falha |
| US-34 | Consulta com dados da colheita e aplicações não canceladas até sua data; defensivo, princípio ativo, data e liberação; tratamento de lote inexistente e ausência de aplicações |
| US-35 | Listagem por talhão, filtro por período, código, data, quantidade e situação do lote |
| US-36 | Cancelar colheita reflete no lote correspondente; lote permanece consultável com motivo; outros lotes não são afetados; sem reativação |
| US-37 | Exportação contendo talhão, colheita, aplicações, autor e data de emissão; indicação de lote cancelado; acesso autenticado |

Os critérios completos em Gherkin dos tickets permanecem como referência de aceite. Confirmar formato do código de lote, formato de exportação (PDF ou CSV), perfil autorizado a consultar, tratamento de aplicações canceladas e retroativas e política de preservação de dados. Não assumir essas decisões como já aprovadas.

## 6. Plano de qualidade e riscos

### 6.1 Risco principal: preservação do histórico (D6)

**Atributo:** Auditabilidade. **Palavra guia:** Depois. **Nível registrado:** 16 — Evitar. **Responsável original:** Joaquim Laureano; providência originalmente prevista para Sprint 2.

**Defeito registrado na planilha de riscos:** o histórico mostrar dados errados depois de alterar a carência de um defensivo ou remover um talhão/usuário.

- Causa: recálculo a partir do cadastro atual e exclusão de dados mestres com histórico.
- Consequência: histórico e rastreabilidade deixam de refletir o ocorrido; lote com aplicações erradas.
- Providência original: gravar a data de liberação calculada na aplicação, bloquear exclusão com histórico e desativar usuários em vez de remover.
- Tratamento nesta sprint: retomar e validar as garantias no histórico e na rastreabilidade, sob coordenação de João (QA). Não criar risco duplicado; registrar evidências e atualização do tratamento sem apagar a atribuição original.

### 6.2 Riscos complementares

| Driver | Defeito registrado / foco | Nível registrado | Tratamento |
|---|---|---|---|
| D5 | Cancelamento gravado com motivo vazio, sem autor ou horário | 12 | Mitigar / Prevenir; validar rastro completo. Providência original: João, Sprint 4 |
| D4 | PUT/DELETE indevidos de aplicação ou colheita | 8 | Mitigar / Prevenir; verificar rotas e integridade referencial |
| D2 | Cálculo incorreto da liberação | — | Regressão das regras de cálculo, bloqueio e recálculo após cancelamento |

Os níveis foram reproduzidos da coluna de nível de risco da planilha, sem recalcular ou modificar seus valores. O risco D5 continua relevante mesmo se o cancelamento foi implementado na Sprint 3.

### 6.3 Métricas e evidências

| Métrica | Meta / referência do plano | Verificação nesta sprint |
|---|---|---|
| Q-07 — Cálculo e bloqueio da data de liberação | Release 3: 6 de 6 casos aplicáveis | Regressão de cálculo, datas-limite e recálculo |
| Q-11 — Imutabilidade | Zero endpoints indevidos PUT/DELETE; 100% das tentativas negadas | Revisão de rotas, testes negativos e chaves estrangeiras |
| Q-12 — Rastro completo de cancelamento | 100% dos cancelamentos completos | Testes de integração e consulta SQL; propor antecipação para R3, pois o plano formal prevê medição a partir da R4 |
| Q-13 — Preservação do histórico | 3 de 3 cenários ao fim da R4 | Buscar 3 de 3 já nesta sprint, se aplicáveis; meta antecipada proposta |

Cenários prioritários para o QA:

- Alterar carência do defensivo e confirmar que a data calculada da aplicação antiga permanece inalterada (cenário A/B da RN03).
- Tentar excluir talhão ou defensivo com aplicações; verificar recusa e ausência de exclusão em cascata.
- Confirmar que aplicações e colheitas canceladas continuam visíveis no histórico, com os dados de cancelamento.
- Tentar cancelar sem motivo ou com perfil não autorizado; verificar recusa e integridade dos registros. Confirmar tamanho mínimo do motivo conforme regra aprovada.
- Tentar editar/excluir aplicação e colheita diretamente pela API.
- Confirmar que colheita bloqueada não cria lote; simular falha na geração e verificar rollback.
- Confirmar que aplicações posteriores à colheita não entram na rastreabilidade; validar tratamento de aplicações canceladas conforme regra acordada.
- Cancelar colheita e confirmar efeito apenas no lote correspondente, mantendo-o consultável e sinalizado na exportação.
- Validar filtros, estados vazios, permissões e interface em 360 px; executar regressão do fluxo principal.

Registrar testes implementados/executados, resultados do CI, evidências de interface/API, defeitos com severidade e links para PRs/tickets. Atualizar o plano de qualidade e a planilha de riscos com resultados reais ao fim da sprint.

## 7. Definition of Ready, Definition of Done e processo

**DoR:** critérios de aceite em Gherkin, estimativa e prioridade acordadas, dependências identificadas, regras e contratos esclarecidos, responsáveis definidos e vínculo à sprint/release conferido. O status Pronto para sprint não substitui a conferência dos critérios.

**DoD de US:** seguir o acordo vigente e o modelo de PR: critérios de aceite atendidos, testes novos/atualizados passando, integração funcional quando aplicável, revisão cruzada, CI sem falhas e documentação atualizada. Não aprovar o próprio PR.

**DoD de Sprint:** verificar na Review a meta, o aceite das USs, a demonstração do incremento, o CI verde, os bugs registrados e tratados, a regressão, as métricas de burndown/velocity, o plano de testes, as métricas de qualidade e os testes manuais das telas em 360 px. Registrar atas, impedimentos, ações da retrospectiva e devolver itens incompletos ao backlog com pendência documentada. Preencher a planilha oficial de DoD da Sprint 4 com evidências, não antecipadamente.

**Fluxo:** Pronto para sprint → Em andamento → Em revisão → Concluído. Manter branches e PRs vinculados aos tickets, seguindo o modelo de PR do projeto.

## 8. Riscos de execução e decisões pendentes

| Questão | Encaminhamento |
|---|---|
| 37 SP mais atividades de qualidade e gestão | Confirmar capacidade e negociar US-37 caso necessário |
| Dependência de cancelamento de colheita | Conferir implementação/aceite da Sprint 3 e corrigir pendência antes de validar US-36 |
| Mudanças em cadastros e registros retroativos | Definir regra e testar preservação do histórico e efeito na consulta de lote |
| Integração entre os três integrantes | Acordar contratos da API e integrar incrementalmente |
| Gestão de usuários fora do MVP original | PO validar ampliação de escopo antes da Sprint 5 |

## 9. Planejamento preliminar da Sprint 5

Priorizar pendências da Sprint 4, gestão de usuários (EP09, caso aprovada) e fechamento da Release 3. Realizar regressão, atualização da documentação da API, release notes, relatório de qualidade, métricas de processo, relatório de pipeline, homologação e demais critérios da DoD de Release. A Sprint 5 será detalhada em sua própria Planning.

## 10. Checklist da Planning

- [ ] Confirmar datas, Sprint Goal e capacidade disponível.
- [ ] Conferir pendências da Sprint 3 e dependências de cancelamento.
- [ ] Confirmar estimativas, prioridades e atribuições das oito USs.
- [ ] Definir responsáveis pelos drivers e registrar foco de risco D6/D5.
- [ ] Validar DoR e regras de negócio pendentes de lote e histórico.
- [ ] Confirmar plano de testes e revisores cruzados.
- [ ] Registrar decisão sobre eventual redução de escopo e vínculo à Release 3.

## 11. Referências internas e identificação das histórias

A numeração adotada nesta Planning é a **atual do Jira**, não a numeração antiga do PDF de backlog. Equivalências por título: SCRUM-65/66/67 (US-23/24/25, EP08 no Jira) correspondem às US-21/22/23, EP07 do PDF; SCRUM-80 a SCRUM-84 (US-33 a US-37, EP10 no Jira) correspondem às US-24 a US-28, EP08 do PDF. Utilizar as chaves SCRUM para evitar ambiguidades.

Fontes: captura atual da Sprint 4 no Jira; *AgroSafe: Backlog completo, épicos e USs* (p. 13–20); *Proposta de projeto* v1.0; `GP_RiscoBaseadoDefeitos_AgroSafe (1).xlsx` (aba Riscos); `Plano_de_Qualidade (2).xlsx` (aba Plano de qualidade); `AgroSafe_Definition_of_Done_Sprint_Release.xlsx`; `Modelo-de-PR.txt`.

As prioridades sugeridas, coordenação dos drivers, critérios antecipados de medição e decisões técnicas pendentes não representam alterações já efetuadas no Jira ou nas planilhas. O documento registra planejamento, não resultados de execução.
