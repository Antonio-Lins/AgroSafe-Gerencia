# Registro de Métricas - AgroSafe

Este documento armazena o histórico do *velocity* e o desempenho das entregas da equipa ao longo das sprints, garantindo a transparência das métricas apontadas no projeto.

## 1. Histórico de Sprints e Velocity
| Sprint | Planeado (Story Points) | Entregue (Story Points) | Taxa de Previsibilidade | Observações / Desvios |
| :--- | :--- | :--- | :--- | :--- |
| **Sprint 1** | 49 | 49 | 100 % | Projeto executado com H2 em memória; migração para PostgreSQL ficou para a Sprint 2. |
| **Sprint 2** | 40 | 37 | 92,5 % | 7 de 8 US entregues. US-14 adiada por depender da interface; entregas concentradas no fim da sprint. |
| **Sprint 3** | 54 | 54 | 100 % | 12 de 12 US. Primeira sprint com telas. Cancelamento entregue só pela API. Planejado 35 % acima da Sprint 2. |
| **Sprint 4** | 37 | 37 | 100 % | 8 de 8 US (EP10 e EP08). Rastreabilidade por lote e histórico do talhão. Planejado 31,5 % abaixo da Sprint 3; revisão concentrada no fim da sprint. |
| **Sprint 5** | 16 | 16 | 100 % | 4 de 4 US (EP09: gestão de usuários) e 5 drivers concluídos. Planejado 56,8 % abaixo da Sprint 4. |

**Velocity média (Sprints 1 a 5):** 38,6 pontos por sprint.

## 2. Distribuição de carga
### Sprint 3
| Responsável | US | Pontos |
| :--- | :--- | :--- |
| Antonio | US-14, US-19, US-22, UI-01, UI-04 | 19 |
| Joaquim | US-17, US-18, US-21, UI-03 | 20 |
| João | US-20, UI-02, UI-05 | 15 |
| **Total** | 12 US | **54** |

### Sprint 4
| Responsável | US | Pontos |
| :--- | :--- | :--- |
| Antonio | US-33, US-34 | 13 |
| Joaquim | US-23, US-24, US-25 | 13 |
| João | US-35, US-36, US-37 | 11 |
| **Total** | 8 US | **37** |

### Sprint 5
| Responsável | US | Pontos | Drivers (sem pontos) |
| :--- | :--- | :--- | :--- |
| Antonio | US-29 | 5 | D3, D7 |
| Joaquim | US-30, US-32 | 6 | D6, D9 |
| João | US-31 | 5 | D8 |
| **Total** | 4 US | **16** | 5 drivers |

Os tickets de drivers não têm pontos e não entram no *velocity*.

### Pontos por épico na Sprint 5
| Épico | US | Pontos | Parte da sprint |
| :--- | :--- | :--- | :--- |
| EP09: Gestão de usuários | US-29 a US-32 | 16 | 100 % |

## 3. Burndown das Sprints (linha ideal)
### Sprint 3 (17/11 a 26/11)
Linha ideal: 54 pontos em 8 dias úteis (6,75 pontos por dia).

| Dia | 17/11 | 18/11 | 19/11 | 20/11 | 23/11 | 24/11 | 25/11 | 26/11 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| Ideal (restante) | 47,3 | 40,5 | 33,8 | 27,0 | 20,3 | 13,5 | 6,8 | 0 |

### Sprint 4 (01/12 a 10/12)
Linha ideal: 37 pontos em 8 dias úteis (4,6 pontos por dia).

| Dia | 01/12 | 02/12 | 03/12 | 04/12 | 07/12 | 08/12 | 09/12 | 10/12 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| Ideal (restante) | 32,4 | 27,8 | 23,1 | 18,5 | 13,9 | 9,3 | 4,6 | 0 |

Leitura do quadro na reta final da Sprint 4: 26 pontos em Concluído e 11 pontos (US-34 e US-36) em Em revisão, sem nenhum ponto em A fazer.

### Sprint 5 (11/12 a 22/12)
Linha ideal: 16 pontos em 8 dias úteis (2 pontos por dia).

| Dia | 11/12 | 14/12 | 15/12 | 16/12 | 17/12 | 18/12 | 21/12 | 22/12 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| Ideal (restante) | 14 | 12 | 10 | 8 | 6 | 4 | 2 | 0 |

Leitura do quadro em um levantamento anterior ao fechamento: 11 pontos (US-29, US-30 e US-32) em Em revisão e 5 pontos (US-31) em Em andamento, sem pontos em Concluído. Posteriormente, todos os itens foram concluídos.

## 4. Análise de Desempenho
* **Ritmo da Equipa:** 49 → 37 → 54 → 37 → 16 pontos. A Sprint 5 ficou 21 pontos abaixo da Sprint 4 e foi a menor do projeto até aqui.
* **Previsibilidade:** 100 % → 92,5 % → 100 % → 100 % → 100 %. No acumulado, 193 de 196 pontos planeados (98,5 %).
* **Carga por pessoa:** a diferença entre a maior e a menor carga em pontos foi de 1 ponto (6 e 5).
* **Burndown:** no levantamento do quadro, os 16 pontos ainda estavam em revisão ou em andamento, o que aponta acúmulo na reta final, como nas Sprints 2 e 4.
* **Capacidade para a Sprint 6:** a média das cinco sprints é de 38,6 pontos. Como a Sprint 5 ficou bem abaixo das anteriores, confirmar a capacidade real da equipa no planning antes de usar a média.
* **Qualidade (apoio às métricas):** D3, D6, D7, D8 e D9 concluídos na Sprint 5. CI com 4 jobs (backend, frontend, PostgreSQL e E2E), com Vitest e Cypress/Cucumber.

## 5. Consolidado por Release
| Release | Sprints | Planeado (pts) | Entregue (pts) | Previsibilidade | Observações |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Release 1** | Sprint 1 | 49 | 49 | 100 % | Cadastros e acesso; banco de dados ficou para a Release 2. |
| **Release 2** | Sprints 2 e 3 | 94 | 91 | 96,8 % | A diferença de 3 pts é a US-14, planejada na Sprint 2 e entregue na Sprint 3. Em escopo único, 91 de 91 pts. |
| **Release 3** | Sprints 4 e 5 | 53 | 53 | 100 % | Rastreabilidade por lote (EP10), histórico do talhão (EP08) e gestão de usuários (EP09). |

## 6. Indicadores de qualidade no fechamento da Release 3 (21/12/2026)
| Indicador | Release 2 | Release 3 |
|---|---:|---:|
| Instruções cobertas (JaCoCo) | 86% | 96% |
| Branches cobertos | 69% | 88% |
| Testes backend | cerca de 111 | 326 |
| Testes frontend | 43 | 211 |
| Jobs CI | 3 | 4 |

Total das duas suítes apresentadas: 537 testes aprovados. Backend: 0 falhas, erros ou ignorados; frontend: 22 arquivos aprovados. Os testes específicos PostgreSQL/E2E não são somados a esse total. A cobertura de frontend não foi medida nas evidências recebidas. Os drivers não entram no velocity. A linha real diária do burndown não foi disponibilizada; as tabelas acima são ideais, não medições reais.

Evidências: [JaCoCo](evidencias/Cobertura%20build.png), [backend](evidencias/Cobertura%20de%20testes%20-%20back.png), [frontend](evidencias/Cobertura%20de%20testes%20-%20front.png), [PRs](evidencias/Print%20PRs%20fechados.png).
