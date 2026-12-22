# Release 3: Review

**Projeto:** AgroSafe · **Release:** 3 · **Período:** 01/12/2026 a 22/12/2026 (Sprints 4 e 5) · **Consolidação:** 21/12/2026
**Participantes das reviews:** João Gabriel (QA), Antonio Lins (PO + DevOps), Joaquim Laureano (SM). Atas de 08/12 e 18/12.

## 1. Objetivo da release
Entregar rastreabilidade por lote, histórico do talhão e gestão de usuários, preservando autoria e integridade dos registros, e consolidar a qualidade do produto.

## 2. Escopo comprometido × entregue
| Épico | USs | Pts planejados | Pts entregues | Situação |
|---|---|---:|---:|---|
| EP10 Rastreabilidade | US-33 a US-37 | 24 | 24 | Entregue |
| EP08 Histórico | US-23 a US-25 | 13 | 13 | Entregue |
| EP09 Gestão de usuários | US-29 a US-32 | 16 | 16 | Entregue |
| **Total** | **12 US** | **53** | **53** | **100%** |

Resultados conforme atas das Sprints 4 e 5 e confirmação da equipe. Os drivers não possuem pontos. Registrar o aceite formal no Jira conforme DoD.

## 3. Demonstração da release
Roteiro proposto para a apresentação: login Gestor → cadastrar, listar, editar e desativar usuário → registrar colheita em talhão livre → consultar lote gerado e aplicações associadas → filtrar lotes e exportar relatório → consultar histórico do talhão, autor e dados de cancelamento → demonstrar cancelamento justificado → verificar painel e atalhos em 360 px → mostrar evidências de rollback.

Ambiente: React, Spring Boot e PostgreSQL. As atas registram demonstrações separadas das duas sprints; o roteiro consolidado acima é uma proposta, não uma nova reunião realizada.

## 4. Requisitos atendidos
| Requisito / driver | Entrega | Situação |
|---|---|---|
| US-23 a US-25 | Histórico, filtros, autoria e cancelamento | Entregue |
| US-33 a US-37 | Geração, consulta, listagem, cancelamento e exportação de lote | Entregue |
| US-29 a US-32 | Cadastro, edição, desativação e listagem de usuários | Entregue |
| D3 / RNF04 | Rollback em quatro cenários PostgreSQL | 0 inconsistências observadas |
| D6 | Preservação do histórico e autoria | Concluído na ata S5 |
| D7 / RNF02 | Painel, aplicação e colheita em 360 px | Concluído; sem rolagem horizontal |
| D8 | Estado do talhão visível de imediato | Concluído na ata S5 |
| D9 | Poucos passos para registrar | Concluído na ata S5; teste automatizado e roteiro manual |

## 5. Qualidade da release
326 testes backend e 211 frontend aprovados; JaCoCo 96% instruções e 88% branches. CI com quatro jobs, incluindo Vitest e E2E. PRs #57 (D3) e #56 (D7) integrados, aprovados e com 4/4 verificações na captura recebida. Consultar [pipeline](release3_pipeline.md) e [métricas](metricas.md).

## 6. O que ficou de fora e por quê
O escopo funcional planejado foi entregue. D2, D4 e D5 ainda precisam de confirmação formal de encerramento; não são US pendentes. A padronização Java e a medição específica Q-01/Q-06 permanecem pontos de acompanhamento. As atas citam a tela de cancelamento como pendente, porém o código atual contém `CancelarRegistroModal.jsx` integrado a `HistoricoTalhao.jsx` e cenários E2E de cancelamento; confirmar aceite formal dessa interface, sem contabilizar pontos extras.

## 7. Decisão sobre a próxima release
Caso haja novo ciclo, priorizar fechamento das evidências dos drivers, padronização técnica e revisão antecipada dos PRs. A capacidade deve ser confirmada no planning; média histórica de 38,6 pontos.

**Responsável pela consolidação:** Antonio Lins
