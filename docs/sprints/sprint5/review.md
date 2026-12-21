# Ata de Sprint Review - Sprint 5 (AgroSafe)

* **Data:** 18/12/2026
* **Período da Sprint:** 11/12/2026 a 22/12/2026
* **Horário (Timebox):** 18:00 às 18:45 (45 minutos)
* **Release:** *Release 3*
* **Participantes:** Equipe AgroSafe
    * João Gabriel (QA)
    * Antonio Lins (PO + DevOps)
    * Joaquim Laureano (SM)

## 1. Pauta da Reunião
1. Demonstração do incremento da Sprint 5: gestão de usuários (cadastro, edição, desativação e listagem).
2. Verificação e registro do aceite ou rejeição de cada US nas *issues* do Jira.
3. Conferência dos drivers de qualidade da sprint (D3, D6, D7, D8 e D9).
4. Apresentação das *release notes* da sprint, com foco em valor para o usuário.

## 2. Resultados da Sprint
* **Meta da sprint:** entregar a gestão de usuários (EP09), permitindo cadastrar, editar, desativar e listar usuários.
* **US entregues:** 4 de 4 planejadas (16 de 16 pontos).
* **Drivers de qualidade:** 5 de 5 concluídos (D3, D6, D7, D8 e D9).
* **Gestão de usuários (EP09):** o sistema passa a contar com cadastro (US-29), edição (US-30), desativação (US-31) e listagem (US-32) de usuários.

## 3. Detalhe por US

| Issue | US | Épico | Pontos | Responsável | Resultado |
|---|---|---|---|---|---|
| SCRUM-14 | US-29: Cadastrar usuário | EP09 | 5 | Antonio | Entregue |
| SCRUM-15 | US-30: Editar usuário | EP09 | 3 | Joaquim | Entregue |
| SCRUM-16 | US-31: Desativar usuários | EP09 | 5 | João | Entregue |
| SCRUM-17 | US-32: Listar usuário | EP09 | 3 | Joaquim | Entregue |
| | **Total** | | **16** | | **16 entregues** |

**Pontos por responsável:** Antonio 5 · Joaquim 6 · João 5.

**Tickets de drivers (sem pontos):**

| Issue | Driver | Atributo | Responsável | Situação |
|---|---|---|---|---|
| SCRUM-31 | D3: Consistência entre aplicação e talhão | Confiabilidade | Antonio | Concluído |
| SCRUM-34 | D6: Preservação do histórico | Auditabilidade | Joaquim | Concluído |
| SCRUM-35 | D7: Uso em celular | Usabilidade | Antonio | Concluído |
| SCRUM-36 | D8: Estado do talhão visível de imediato | Usabilidade | João | Concluído |
| SCRUM-37 | D9: Poucos passos para registrar | Usabilidade | Joaquim | Concluído |

## 4. Demonstração
* **Roteiro:** login → cadastrar usuário → listar usuários → editar usuário → desativar usuário → conferir a listagem.
* **Ambiente:** local (frontend React + backend Spring Boot com PostgreSQL).

## 5. Qualidade e Evidências
* **Testes:** última contagem registrada (Sprint 4): 274 casos no backend e 142 no frontend.
* **CI:** backend, frontend (com `npm run test:ci`) e PostgreSQL.
* **Cobertura do backend (JaCoCo):** 96 % na última medição registrada (Sprint 4).
* **Uso em celular (D7):** driver concluído no Jira.

## 6. Release Notes da Sprint 5
**Novidades**
* **Cadastro de usuário (US-29):** é possível cadastrar novos usuários no sistema.
* **Edição de usuário (US-30):** os dados de um usuário cadastrado podem ser atualizados.
* **Desativação de usuário (US-31):** um usuário pode ser desativado.
* **Listagem de usuários (US-32):** os usuários cadastrados podem ser consultados em uma lista.

## 7. Encaminhamentos
1. **Jira:** registrar o aceite nas 4 US e a evidência final nos 5 drivers.
2. **Próxima sprint:** definir o escopo no planning, incluindo a tela de cancelamento, e demais itens do *backlog*.
3. **Qualidade:** registrar a situação dos drivers D2, D4 e D5, que estavam em andamento na Sprint 4.
4. **Release:** consolidar as evidências (cobertura, PRs fechados, GitHub Actions) na pasta `docs/releases/` da release correspondente.
