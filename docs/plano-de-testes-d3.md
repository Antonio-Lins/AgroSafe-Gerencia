# Plano de Testes — D3: Consistência entre aplicação e talhão

## 1. Identificação

- **Task:** SCRUM-31.
- **Requisito:** D3 — Consistência entre aplicação e talhão.
- **Categoria:** Confiabilidade.
- **Origem:** RNF04, observação de modelagem da seção 9.3.
- **Histórias relacionadas:** US-09, US-18 e US-19.

## 2. Objetivo

Validar a consistência transacional entre o registro ou cancelamento de aplicações de defensivos e a atualização da data de liberação do talhão.

Garantir que uma falha durante a operação provoque o rollback da transação, impedindo a persistência de alterações parciais.

## 3. Critérios de aceitação

- O registro da aplicação e a atualização do talhão devem ocorrer na mesma transação.
- O cancelamento da aplicação e o recálculo da data de liberação devem ocorrer na mesma transação.
- Uma falha durante a atualização do talhão deve desfazer o registro da aplicação.
- Uma falha durante o recálculo deve desfazer o cancelamento.
- A data de liberação anterior do talhão deve ser preservada em caso de falha.
- Os dados de auditoria do cancelamento não devem ser persistidos quando ocorrer rollback.
- Devem existir zero casos de inconsistência nos cenários de falha executados.

## 4. Ambiente de teste

- Backend: Java 21 e Spring Boot.
- Banco de dados: PostgreSQL 16.
- Ferramenta de testes: JUnit 5.
- Gerenciamento de transações: Spring Transaction Management.
- Gerenciamento de migrations: Flyway.
- Perfil de execução: migrationtest.
- Banco exclusivo de testes: agrosafe_migration_test.

## 5. Estratégia de teste

Os testes deverão utilizar o PostgreSQL para validar o comportamento real das transações.

A simulação de falha será realizada por meio de restrições temporárias no banco de dados, impedindo a alteração da data de liberação do talhão.

Os testes não deverão utilizar uma transação externa que interfira no gerenciamento transacional do service.

Após cada execução, as restrições temporárias e os dados criados deverão ser removidos.

## 6. Cenários de teste

### CT-D3-01 — Rollback no registro de aplicação

1. Criar um talhão e dois defensivos.
2. Registrar uma aplicação inicial.
3. Verificar a data de liberação do talhão.
4. Criar uma restrição que impeça a alteração dessa data.
5. Tentar registrar uma nova aplicação que aumentaria a data de liberação.
6. Verificar a ocorrência da falha.
7. Consultar os registros persistidos.

**Resultado esperado:**

- A nova aplicação não deve permanecer no banco.
- A aplicação anterior deve ser preservada.
- A data de liberação do talhão deve permanecer inalterada.

### CT-D3-02 — Rollback no cancelamento de aplicação

1. Registrar duas aplicações no mesmo talhão.
2. Verificar a maior data de liberação.
3. Criar uma restrição que impeça o recálculo dessa data.
4. Tentar cancelar a aplicação responsável pela maior data.
5. Verificar a ocorrência da falha.
6. Consultar a aplicação e o talhão.

**Resultado esperado:**

- A aplicação deve permanecer ativa.
- Os dados de auditoria do cancelamento devem permanecer inalterados.
- A data de liberação do talhão deve ser preservada.

### CT-D3-03 — Registro sem falha

1. Remover a restrição utilizada para simular a falha.
2. Registrar novamente a aplicação.
3. Consultar a aplicação e a data de liberação do talhão.

**Resultado esperado:**

- A aplicação deve ser registrada.
- A data de liberação do talhão deve ser atualizada corretamente.

### CT-D3-04 — Cancelamento sem falha

1. Remover a restrição utilizada para simular a falha.
2. Cancelar novamente a aplicação.
3. Consultar os dados persistidos.

**Resultado esperado:**

- A aplicação deve ser marcada como cancelada.
- A data de liberação deve ser recalculada corretamente.

### CT-D3-05 — Falha no registro da primeira aplicação

1. Criar um talhão sem aplicações.
2. Impedir a alteração da data de liberação.
3. Tentar registrar a primeira aplicação.
4. Consultar os dados persistidos.

**Resultado esperado:**

- Nenhuma aplicação deve ser persistida.
- A data de liberação deve permanecer nula.

### CT-D3-06 — Falha no cancelamento da última aplicação ativa

1. Criar um talhão com uma única aplicação ativa.
2. Impedir que a data de liberação seja alterada para nulo.
3. Tentar cancelar a aplicação.
4. Consultar os dados persistidos.

**Resultado esperado:**

- A aplicação deve permanecer ativa.
- A data de liberação deve permanecer inalterada.
- Os dados de auditoria não devem ser persistidos.

## 7. Resultados

| Cenário | Descrição | Status |
|---|---|---|
| CT-D3-01 | Rollback no registro | Pendente |
| CT-D3-02 | Rollback no cancelamento | Pendente |
| CT-D3-03 | Registro sem falha | Pendente |
| CT-D3-04 | Cancelamento sem falha | Pendente |
| CT-D3-05 | Rollback na primeira aplicação | Pendente |
| CT-D3-06 | Rollback na última aplicação ativa | Pendente |

## 8. Evidências

As evidências serão registradas após a execução dos testes automatizados no PostgreSQL.

## 9. Conclusão

O requisito D3 será considerado atendido quando os cenários de falha forem executados sem casos de inconsistência entre as aplicações e a data de liberação dos talhões, comprovando o comportamento atômico das transações.