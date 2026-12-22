# Release 3: Retrospectiva

**Projeto:** AgroSafe · **Release:** 3 · **Período:** 01/12/2026 a 22/12/2026 (Sprints 4 e 5) · **Consolidação:** 21/12/2026
**Participantes das retrospectivas:** João Gabriel, Joaquim Laureano (SM), Antonio Lins. Consolidação das atas existentes, sem simular nova reunião.

## 1. Linha do tempo
| Data | Evento |
|---|---|
| 01/12 | Início Sprint 4 |
| 08/12 | Review Sprint 4 registrada |
| 10/12 | Fim planejado Sprint 4; 37/37 pontos |
| 11/12 | Início Sprint 5 |
| 18/12 | Review e retrospectiva Sprint 5 registradas |
| 21/12 | Evidências finais de testes e PRs recebidas |
| 22/12 | Fim planejado Sprint 5 |

## 2. O que funcionou
- Entrega de 53/53 pontos e 12/12 US.
- Rastreabilidade e histórico concluídos na Sprint 4; gestão de usuários na Sprint 5.
- Carga equilibrada (13/13/11 pontos na S4 e 5/6/5 na S5, por Antonio/Joaquim/João).
- Cinco drivers concluídos na Sprint 5 segundo a ata, com evidências específicas de D3 e D7.
- PRs revisados, automação de frontend e E2E e ampliação da cobertura.

## 3. O que não funcionou
- Revisões concentradas no fim: na S4 havia 11 pontos em revisão no levantamento final; na S5, levantamento anterior ao fechamento registrava 11 em revisão e 5 em andamento.
- Drivers sem pontos dificultam medir esforço total.
- Divergência Java entre POM e CI; ações de qualidade nem sempre possuem ticket.
- Atas e código precisam ser conciliados quanto à interface de cancelamento e à evolução do CI.

## 4. Aprendizados técnicos
A desativação lógica preserva autoria; o lote conecta colheita e aplicações; testes com restrições reais do PostgreSQL verificam atomicidade; testes responsivos medem ausência de overflow; E2E verifica fluxos integrados. A cobertura de colheita evoluiu de 53% para 89% de instruções.

## 5. Aprendizados de processo
Separar US pontuadas de drivers; manter evidências por sprint; abrir PRs mais cedo e limitar trabalho em revisão; confirmar capacidade real antes de usar velocity histórica.

## 6. Riscos de qualidade: como ficaram
| Risco / tema | Situação | Evidência / acompanhamento |
|---|---|---|
| Consistência D3 | Mitigado nos cenários testados | 4 testes de falha, 0 inconsistências |
| Histórico D6 | Concluído na ata | Desativação lógica e testes de histórico |
| Usabilidade D7/D8/D9 | Concluídos na ata | D7 em 360 px; D9 roteiro e teste automatizado |
| D2/D4/D5 | Encerramento formal a confirmar | Testes existentes não substituem aceite dos drivers |
| Testabilidade E2E | Automação implementada | Workflow e cenários Gherkin, incluindo smoke |
| Versões de ferramentas | Em aberto | Java 21 no POM, 25 no CI |
| Evidências e métricas | Parcialmente consolidadas | Faltam série diária do burndown, Q-01 e Q-06 |

## 7. Decisões tomadas e ações propostas
As atas propõem limitar a dois itens em revisão, revisar PRs em até um dia útil, confirmar capacidade no planning e registrar evidências finais dos drivers. Para eventual próximo ciclo, recomenda-se também alinhar Java, atualizar atas desatualizadas e coletar métricas do Actions. Essas recomendações não representam novas decisões formalmente aprovadas.

## 8. Métricas da release
| Sprint | Planejado | Entregue | Previsibilidade |
|---|---:|---:|---:|
| 4 | 37 | 37 | 100% |
| 5 | 16 | 16 | 100% |
| **Release 3** | **53** | **53** | **100%** |

Velocity média da release: 26,5 pontos por sprint; média histórica: 38,6. Total acumulado: 193/196 pontos planejados (98,5%). A redução de pontos na S5 não implica redução proporcional de esforço, pois cinco drivers não foram pontuados. Ver [métricas](metricas.md) e [pipeline](release3_pipeline.md).
