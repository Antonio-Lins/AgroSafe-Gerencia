# Ata de Sprint Review - Sprint 4 (AgroSafe)

* **Data:** 08/12/2026 
* **Período da Sprint:** 01/12/2026 a 10/12/2026
* **Horário (Timebox):** 18:00 às 18:45 (45 minutos) 
* **Release:** *Release 3*
* **Participantes:** Equipe AgroSafe
    * João Gabriel (QA)
    * Antonio Lins (PO + DevOps)
    * Joaquim Laureano (SM)

## 1. Pauta da Reunião
1. Demonstração do incremento da Sprint 4: rastreabilidade por lote (geração, consulta, listagem, cancelamento e exportação) e histórico do talhão (consulta, filtros, autor e dados de cancelamento).
2. Verificação e registro do aceite ou rejeição de cada US nas *issues* do Jira.
3. Conferência dos drivers de qualidade que seguem em andamento (D2, D4, D5 e D6).
4. Apresentação das *release notes* da sprint, com foco em valor para o usuário.

## 2. Resultados da Sprint
* **Meta da sprint:** entregar a rastreabilidade por lote (EP10), de modo que cada colheita aceita gere um lote consultável com o que foi aplicado, e o histórico do talhão (EP08), com filtros e identificação do autor e do cancelamento de cada registro.
* **US entregues:** 8 de 8 planejadas (37 de 37 pontos). Os 4 *tickets* de drivers de qualidade (D2, D4, D5 e D6) continuam **Em andamento** no Jira, pois são verificações contínuas e não entregas fechadas.
* **Rastreabilidade (EP10):** cada colheita aceita passa a gerar um lote (US-33). O lote pode ser consultado com as aplicações feitas no talhão (US-34), listado por talhão e período (US-35), marcado como cancelado quando a colheita é cancelada (US-36) e exportado em relatório (US-37).
* **Histórico (EP08):** fecha o pendente da Sprint 3 ("histórico do talhão"). O usuário consulta o histórico (US-23), filtra os registros (US-24) e vê o autor e os dados de cancelamento de cada registro (US-25).


## 3. Detalhe por US

| Issue | US | Épico | Pontos | Responsável | Resultado |
|---|---|---|---|---|---|
| SCRUM-80 | US-33: Gerar um lote a cada colheita aceita | EP10 | 5 | Antonio | Entregue |
| SCRUM-81 | US-34: Consultar um lote e ver o que foi aplicado | EP10 | 8 | Antonio | Entregue |
| SCRUM-82 | US-35: Listar lotes por talhão e período | EP10 | 3 | João | Entregue |
| SCRUM-83 | US-36: Marcar lote como cancelado quando a colheita for cancelada | EP10 | 3 | João | Entregue |
| SCRUM-84 | US-37: Exportar o relatório de rastreabilidade do lote | EP10 | 5 | João | Entregue |
| SCRUM-65 | US-23: Consultar o histórico do talhão | EP08 | 5 | Joaquim | Entregue |
| SCRUM-66 | US-24: Filtrar o histórico | EP08 | 5 | Joaquim | Entregue |
| SCRUM-67 | US-25: Ver o autor e os dados de cancelamento de cada registro | EP08 | 3 | Joaquim | Entregue |
| | **Total** | | **37** | | **37 entregues** |

**Pontos por responsável:** Antonio 13 · Joaquim 13 · João 11.

**Tickets de drivers (sem pontos, Em andamento):**

| Issue | Driver | Atributo | Situação |
|---|---|---|---|
| SCRUM-30 | D2: Cálculo correto da data de liberação | Confiabilidade | Em andamento |
| SCRUM-32 | D4: Imutabilidade de aplicações e colheitas | Auditabilidade | Em andamento |
| SCRUM-33 | D5: Cancelamento justificado | Auditabilidade | Em andamento |
| SCRUM-34 | D6: Preservação do histórico | Auditabilidade | Em andamento |

## 4. Demonstração
* **Roteiro:** login → registrar colheita aceita → lote gerado automaticamente → consulta do lote com o que foi aplicado → listagem de lotes por talhão e período → exportação do relatório de rastreabilidade → cancelamento da colheita → lote marcado como cancelado → histórico do talhão com filtros → registro cancelado mostrando autor e dados de cancelamento.
* **Ambiente:** local (frontend React + backend Spring Boot com PostgreSQL).

## 5. Qualidade e Evidências
* **Testes:** Casos de teste backend: 274 - Casos de teste no frontend: 142
* **CI:** *`npm run test:ci` já entrou no pipeline do frontend*.
* **Cobertura do backend (JaCoCo):** 96%
## 6. Release Notes da Sprint 4
**Novidades**
* **Lote por colheita (US-33):** toda colheita aceita gera um lote automaticamente, sem passo extra para o usuário.
* **Consulta do lote (US-34):** o usuário abre um lote e vê o que foi aplicado no talhão antes da colheita.
* **Lotes por talhão e período (US-35):** é possível listar os lotes de um talhão dentro de um intervalo de datas.
* **Lote cancelado (US-36):** quando a colheita é cancelada, o lote é marcado como cancelado e continua consultável.
* **Relatório de rastreabilidade (US-37):** o relatório do lote pode ser exportado.
* **Histórico do talhão (US-23):** o usuário consulta tudo o que aconteceu no talhão em um só lugar.
* **Filtros do histórico (US-24):** o histórico pode ser filtrado para achar o registro desejado.
* **Autor e cancelamento (US-25):** cada registro mostra quem o fez e, quando cancelado, os dados do cancelamento.


## 7. Encaminhamentos
1. **Jira:** mover para Concluído as 8 *issues* aceitas e registrar o aceite em cada uma. Manter D2, D4, D5 e D6 em andamento ou encerrá-los com a evidência final.
2. **Próxima sprint:** *[definir o escopo: tela de cancelamento, se pendente, e demais itens do *backlog*]*.
3. **Qualidade:** executar o teste manual em 360 px (D7) e registrar a evidência.
4. **Release:** consolidar as evidências (cobertura, PRs fechados, GitHub Actions) na pasta `docs/releases/` da release correspondente.
