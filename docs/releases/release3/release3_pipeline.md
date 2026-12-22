# Release 3 — Relatório do Pipeline de Integração Contínua (CI)

**Projeto:** AgroSafe · **Release:** 3 · **Período:** 01/12/2026 a 22/12/2026 (Sprints 4 e 5) · **Consolidação:** 21/12/2026
**Responsável pela consolidação:** Antonio Lins · **Ferramenta:** GitHub Actions

## 1. Objetivo
Documentar configuração, evolução e evidências de integração contínua das Sprints 4 e 5, distinguindo resultados locais e resultados do CI.

## 2. Configuração do pipeline
Workflow [ci.yml](../../../.github/workflows/ci.yml), acionado em PRs e pushes na main.

| Job | Ambiente | Verificações |
|---|---|---|
| backend | Temurin 25, Maven, JaCoCo | `./mvnw -B clean verify`; artefatos JaCoCo e Surefire |
| frontend | Node 22, npm, ESLint, Vitest, Vite | `npm ci`, `npm run lint`, `npm run test:ci`, `npm run build` |
| postgresql | PostgreSQL 16, Temurin 25, Flyway | `./mvnw -B -Dtest=FlywayMigrationIT,AplicacaoRollbackIT,UsuarioConcorrenciaIT test`; artefato Surefire |
| e2e | Temurin 25, Node 22, H2, Cypress/Cucumber | Compila backend, inicia backend/frontend, aguarda disponibilidade, executa `npm run e2e:run`; diagnóstico em caso de falha |

## 3. Evolução do CI nas Sprints 4 e 5
### Sprint 4
Inclusão de `npm run test:ci` registrada na Review; ampliação de testes para lotes e histórico. A ata registra 274 testes backend, 142 frontend e 96% de cobertura backend.
### Sprint 5
O workflow atual possui quatro jobs e inclui testes PostgreSQL de rollback e concorrência, além de E2E. Há 14 arquivos `.feature` no snapshot, incluindo cenários `@smoke`. Não se atribui a data exata de inclusão de cada job sem histórico do workflow.

## 4. Resultados das execuções
| Indicador | Resultado observado |
|---|---|
| Backend (execução local, 21/12) | 326 testes; 0 falhas, 0 erros, 0 ignorados; BUILD SUCCESS; 2 min 46 s |
| Frontend (execução local) | 22 arquivos e 211 testes aprovados; 66,18 s |
| PRs #49 a #58 | 10 PRs visíveis integrados, aprovados, 4/4 checks em cada |
| PR #48 | Fechado sem merge; não contabilizado como aprovado |
| PRs do repositório na captura | 54 fechados, 0 abertos; total acumulado, não exclusivo da release |

### 4.1 Indicador Q-06 — CI na main
Não apurado: falta a listagem de execuções da main no período, com status e duração. Os 4/4 checks dos PRs não comprovam a taxa global de sucesso na main. Consultar [Actions](https://github.com/Antonio-Lins/AgroSafe-Gerencia/actions).
### 4.2 Resultado do pipeline ampliado
A captura comprova checks aprovados no recorte de PRs #49–58, inclusive #56 (D7), #57 (D3) e #58 (documentação Sprint 5). Não há contagem independente de cenários E2E executados na evidência fornecida.

## 5. Cobertura automatizada — JaCoCo
| Indicador | Resultado |
|---|---|
| Instruções | 96% (3.581 de 3.723) |
| Branches | 88% (187 de 212) |
| Linhas | 925 de 946 (97,8%) |
| Métodos | 253 de 267 |
| Classes | 59 de 60 |
| Pacote colheita (instruções) | 89% (Release 2: 53%) |

Q-01 (linhas da camada de serviços) não foi apurado isoladamente. Os 96% são instruções globais. A imagem do Vitest comprova aprovação dos testes, não percentual de cobertura frontend.

## 6. Ajustes técnicos e ações de melhoria
| Tema | Resultado / ação |
|---|---|
| Frontend CI | Vitest integrado |
| E2E | Cypress/Cucumber e tags `@smoke` presentes |
| PostgreSQL | Migrações, rollback e concorrência no workflow |
| Colheita | Cobertura de instruções aumentou de 53% para 89% |
| Java | POM 21 e CI 25; alinhar versões |
| Métricas | Apurar Q-01 e Q-06; preservar relatório HTML completo quando disponível |

## 7. Evidências e rastreabilidade
- [JaCoCo](evidencias/Cobertura%20build.png)
- [Backend](evidencias/Cobertura%20de%20testes%20-%20back.png)
- [Frontend](evidencias/Cobertura%20de%20testes%20-%20front.png)
- [PRs fechados](evidencias/Print%20PRs%20fechados.png)
- [GitHub Actions](https://github.com/Antonio-Lins/AgroSafe-Gerencia/actions)
- [PR #56](https://github.com/Antonio-Lins/AgroSafe-Gerencia/pull/56) · [PR #57](https://github.com/Antonio-Lins/AgroSafe-Gerencia/pull/57) · [PR #58](https://github.com/Antonio-Lins/AgroSafe-Gerencia/pull/58)
- [Evidências D3](../../sprints/evidencias/d3/resultados-testes-d3.md) · [D7](../../plano-de-testes-d7.md)

Captura específica do Actions e relatório HTML JaCoCo não foram fornecidos para a Release 3; não foram reutilizados arquivos da Release 2.

## 8. Conclusão
O CI evoluiu de três para quatro jobs. As duas suítes locais somam 537 testes aprovados e a cobertura global evoluiu para 96% das instruções e 88% dos branches. Os PRs visíveis apresentam aprovação dos checks; a taxa global da main e as durações do CI permanecem sem apuração.
