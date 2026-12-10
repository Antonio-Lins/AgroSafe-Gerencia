# Registro de Métricas - AgroSafe

Este documento armazena o histórico do *velocity* e o desempenho das entregas da equipa ao longo das sprints, garantindo a transparência das métricas apontadas no projeto.

## 1. Histórico de Sprints e Velocity
| Sprint | Planeado (Story Points) | Entregue (Story Points) | Taxa de Previsibilidade | Observações / Desvios |
| :--- | :--- | :--- | :--- | :--- |
| **Sprint 1** | 49 | 49 | 100 % | Projeto executado com H2 em memória; migração para PostgreSQL ficou para a Sprint 2. |
| **Sprint 2** | 40 | 37 | 92,5 % | 7 de 8 US entregues. US-14 adiada por depender da interface; entregas concentradas no fim da sprint. |
| **Sprint 3** | 54 | 54 | 100 % | 12 de 12 US. Primeira sprint com telas. Cancelamento entregue só pela API. Planejado 35 % acima da Sprint 2. |
| **Sprint 4** | 37 | 37 | 100 % | 8 de 8 US (EP10 e EP08). Rastreabilidade por lote e histórico do talhão. Planejado 31,5 % abaixo da Sprint 3; revisão concentrada no fim da sprint. |

**Velocity média (Sprints 1 a 4):** 44,3 pontos por sprint.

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

Os tickets de drivers (D2, D4, D5 e D6) não têm pontos e não entram no *velocity*.

### Pontos por épico na Sprint 4
| Épico | US | Pontos | Parte da sprint |
| :--- | :--- | :--- | :--- |
| EP10: Rastreabilidade | US-33 a US-37 | 24 | 65 % |
| EP08: Histórico | US-23 a US-25 | 13 | 35 % |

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

## 4. Análise de Desempenho
* **Ritmo da Equipa:** 49 → 37 → 54 → 37 pontos. A Sprint 4 caiu 17 pontos em relação à Sprint 3 e voltou ao nível da Sprint 2. A queda veio de uma escolha de capacidade depois da sprint das telas, que concentrou 25 dos 54 pontos da Sprint 3.
* **Previsibilidade:** 100 % → 92,5 % → 100 % → 100 %. A Sprint 4 confirma que um planejamento abaixo da média sustenta a meta cumprida.
* **Carga por pessoa:** a diferença entre a maior e a menor carga foi de 5 pontos na Sprint 3 (20 e 15) e de 2 pontos na Sprint 4 (13 e 11).
* **Burndown:** utilizado para monitorizar a queima diária de escopo e identificar gargalos ou acúmulo de tarefas na reta final. Na Sprint 4, 30 % dos pontos (11 de 37) ainda estavam em revisão no último levantamento do quadro, o que aponta revisão acumulada no fim, como na Sprint 2.
* **Capacidade para a Sprint 5:** a média das quatro sprints é de 44,3 pontos; a faixa recomendada para o planejamento é de 40 a 45 pontos.
* **Qualidade (apoio às métricas):** CI com 3 jobs (backend, frontend e PostgreSQL); os 4 drivers de qualidade (D2, D4, D5 e D6) seguem em andamento no quadro.

## 5. Consolidado por Release
| Release | Sprints | Planeado (pts) | Entregue (pts) | Previsibilidade | Observações |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Release 1** | Sprint 1 | 49 | 49 | 100 % | Cadastros e acesso; banco de dados ficou para a Release 2. |
| **Release 2** | Sprints 2 e 3 | 94 | 91 | 96,8 % | A diferença de 3 pts é a US-14, planejada na Sprint 2 e entregue na Sprint 3. Em escopo único, 91 de 91 pts. |
| **Release 3** | Sprint 4 | 37 | 37 | 100 % | Rastreabilidade por lote (EP10) e histórico do talhão (EP08). |
