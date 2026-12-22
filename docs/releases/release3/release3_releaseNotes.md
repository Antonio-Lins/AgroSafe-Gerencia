# AgroSafe — Release Notes da Release 3

**Projeto:** AgroSafe · **Release:** 3 · **Período:** 01/12/2026 a 22/12/2026 (Sprints 4 e 5) · **Consolidação:** 21/12/2026
**Situação:** escopo funcional entregue (12 US, 53 pontos), conforme atas das sprints.

## 1. Visão geral
A Release 3 amplia o núcleo agrícola com rastreabilidade por lote, histórico auditável e administração de usuários. A entrega consolida os incrementos das Sprints 4 e 5 e amplia a automação de qualidade.

## 2. Funcionalidades entregues
### 2.1 Rastreabilidade — EP10 (Sprint 4)
- **US-33:** geração automática de lote a cada colheita aceita.
- **US-34:** consulta do lote e das aplicações realizadas no talhão antes da colheita.
- **US-35:** listagem de lotes por talhão e período.
- **US-36:** marcação do lote como cancelado quando a colheita é cancelada, mantendo a consulta histórica.
- **US-37:** exportação do relatório de rastreabilidade.

### 2.2 Histórico do talhão — EP08 (Sprint 4)
- **US-23:** consulta do histórico de registros do talhão.
- **US-24:** filtros para localizar registros.
- **US-25:** identificação do autor e dos dados de cancelamento.
- O código atual inclui modal de cancelamento no histórico, além de cenários E2E; seu aceite formal deve ser conciliado com as atas que ainda o indicam como pendente.

### 2.3 Gestão de usuários — EP09 (Sprint 5)
- **US-29 / SCRUM-14:** cadastro de usuários pelo Gestor, com validação de dados, e-mail único e senha protegida.
- **US-30 / SCRUM-15:** edição de dados e perfil conforme regras de autorização.
- **US-31 / SCRUM-16:** desativação lógica, bloqueando acesso sem apagar autoria histórica.
- **US-32 / SCRUM-17:** listagem de usuários com perfil e situação.

## 3. Evolução técnica e qualidade
- **D3 (SCRUM-31):** quatro cenários de falha forçada em PostgreSQL; zero inconsistências observadas. Transações de produção preservadas.
- **D6 (SCRUM-34):** preservação de registros históricos e autoria após desativação.
- **D7 (SCRUM-35):** painel, aplicação e colheita validados em viewport 360 × 800, sem rolagem horizontal; nove evidências e checklist de regressão.
- **D8 (SCRUM-36):** estado do talhão visível de imediato, concluído conforme ata S5.
- **D9 (SCRUM-37):** atalhos e redução de interações, com data predefinida e foco automático; roteiro de até cinco toques e teste automatizado. Tempos manuais não informados.
- CI ampliado de três para quatro jobs; execução de Vitest, migrações, rollback, concorrência e E2E com Cypress/Cucumber, incluindo cenários `@smoke`.
- 326 testes backend e 211 frontend aprovados; cobertura global JaCoCo de 96% das instruções e 88% dos branches. Ver [relatório CI](release3_pipeline.md).

## 4. Demonstração e resultados da release
Sprint 4: 8/8 US e 37/37 pontos. Sprint 5: 4/4 US e 16/16 pontos, com cinco drivers concluídos conforme ata. Total: 12/12 US, 53/53 pontos e 100% de previsibilidade. Ver [Review](release3_Review.md).

## 5. Limitações conhecidas e próximos passos
- Confirmar encerramento formal de D2, D4 e D5 e conciliar a documentação de cancelamento com o código atual.
- Java: POM declara 21 e CI utiliza Temurin 25; uniformizar documentação e ambiente.
- D7 foi validada por emulação, não em aparelho físico.
- D3 não cobre todos os tipos de falha ou concorrência.
- Apurar cobertura de linhas dos serviços e taxa de sucesso na main; não confundir com cobertura global ou checks de PR.

## 6. Execução e documentação
Consultar [README do projeto](../../../README.md), [workflow CI](../../../.github/workflows/ci.yml), [testes E2E](../../testes-e2e.md), [D3](../../plano-de-testes-d3.md), [D7](../../plano-de-testes-d7.md) e [D9](../../plano-de-testes-d9.md).

## 7. Encerramento
A Release 3 entrega rastreabilidade, histórico e gestão de acesso sobre as funcionalidades agrícolas anteriores, com evolução comprovada da automação de testes. O fechamento funcional não substitui o acompanhamento dos indicadores de qualidade ainda não apurados.
