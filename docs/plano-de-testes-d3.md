# Plano de Testes — D3: Consistência entre aplicação e talhão

## 1. Identificação

| Informação | Descrição |
|---|---|
| Task | SCRUM-31 |
| Driver arquitetural | D3 |
| Atributo de qualidade | Confiabilidade |
| Origem | RNF04 e observação de modelagem da seção 9.3 |
| Histórias relacionadas | US-09, US-18 e US-19 |
| Responsável | Antonio Lins |
| Situação da validação | Concluída |

## 2. Cenário arquitetural

- **Estímulo:** ocorre uma falha no meio do registro ou do cancelamento de uma aplicação, entre gravar a aplicação e atualizar o talhão.
- **Resposta:** a transação é desfeita e nem a aplicação nem a data do talhão são alteradas.
- **Medida:** 0 casos de aplicação gravada com talhão desatualizado nos testes de falha.
- **Origem:** RNF04, observação de modelagem da seção 9.3.
- **Como verificar:** teste forçando falha no meio da operação.
- **USs relacionadas:** US-09, US-18, US-19.

## 3. Objetivo

Comprovar que as operações de registro e cancelamento de aplicações são executadas de maneira atômica, garantindo a consistência entre os registros de aplicação e a data de liberação do talhão.

## 4. Escopo

A validação contempla:

- Registro da primeira aplicação de um talhão.
- Registro de aplicações adicionais.
- Cancelamento de aplicações.
- Cancelamento da última aplicação ativa.
- Atualização e recálculo da data de liberação.
- Preservação dos dados de auditoria em caso de falha.
- Rollback de transações.
- Regressão do backend.

## 5. Critérios de aceite

- Nenhuma aplicação deve permanecer parcialmente registrada após uma falha.
- Nenhum cancelamento deve permanecer parcialmente persistido.
- A data de liberação do talhão deve preservar seu valor anterior à falha.
- Os dados de auditoria do cancelamento devem ser desfeitos em caso de rollback.
- As operações devem funcionar normalmente quando não houver falhas.
- Devem ser observados zero casos de inconsistência nos cenários de falha testados.

## 6. Ambiente de testes

| Componente | Tecnologia |
|---|---|
| Backend | Java e Spring Boot |
| Banco de dados | PostgreSQL |
| Persistência | Spring Data JPA |
| Transações | Spring Transaction Management |
| Testes | JUnit e AssertJ |
| Migrações | Flyway |
| Perfil de integração | migrationtest |
| Banco de testes | agrosafe_migration_test |

## 7. Estratégia de testes

Os testes de integração são implementados na classe:

`backend/src/test/java/br/com/agrosafe/backend/AplicacaoRollbackIT.java`

A estratégia consiste em:

1. Preparar os dados necessários em um banco isolado.
2. Registrar o estado inicial das aplicações e do talhão.
3. Criar uma restrição temporária no PostgreSQL.
4. Executar o registro ou cancelamento da aplicação.
5. Forçar uma falha durante a atualização do talhão.
6. Confirmar a violação da restrição.
7. Consultar novamente os registros persistidos.
8. Verificar a preservação do estado anterior.
9. Remover a restrição e executar um controle positivo.
10. Limpar os dados utilizados pelo teste.

A classe de testes não utiliza `@Transactional`, permitindo que as transações sejam controladas pelos métodos reais do service.

## 8. Casos de teste

| ID | Cenário | Resultado esperado | Situação |
|---|---|---|---|
| CT-D3-01 | Falha no registro da segunda aplicação | Aplicação não persistida e data anterior preservada | Aprovado |
| CT-D3-02 | Falha no cancelamento entre duas aplicações | Aplicação permanece ativa e data preservada | Aprovado |
| CT-D3-03 | Registro sem falha | Aplicação persistida e data atualizada | Aprovado |
| CT-D3-04 | Cancelamento sem falha | Cancelamento persistido e data recalculada | Aprovado |
| CT-D3-05 | Falha no registro da primeira aplicação | Nenhuma aplicação persistida e data permanece nula | Aprovado |
| CT-D3-06 | Falha no cancelamento da última aplicação ativa | Aplicação permanece ativa e data anterior preservada | Aprovado |

Os seis casos de validação são contemplados por quatro métodos automatizados de teste, incluindo seus controles positivos.

## 9. Implementação transacional

Os métodos `registrar()` e `cancelar()` da classe `AplicacaoService` utilizam a anotação `@Transactional`.

Essa implementação permite que a alteração da aplicação e a atualização da data de liberação do talhão ocorram dentro da mesma transação.

Caso uma falha de persistência provoque o rollback, nenhuma alteração parcial deve permanecer no banco de dados.

A implementação existente foi preservada. Foram acrescentados testes de integração para ampliar a cobertura dos cenários de falha.

## 10. Procedimento de execução

A partir do diretório `backend`, com o PostgreSQL em execução e as credenciais do ambiente configuradas:

### Testes específicos da D3

`./mvnw clean test -Dtest=AplicacaoRollbackIT`

### Testes de regressão

`./mvnw clean test`

## 11. Resultados

| Indicador | Resultado |
|---|---|
| Testes automatizados específicos da D3 | 4 |
| Cenários de falha aprovados | 4 |
| Inconsistências observadas | 0 |
| Testes de regressão | Aprovados |
| Critério de aceite da D3 | Atendido |

## 12. Evidências

- [Resultado dos testes de rollback](sprints/evidencias/d3/01-testes-rollback-d3.png)
- [Resultado dos testes de regressão](sprints/evidencias/d3/02-testes-regressao-backend.png)
- [Relatório de resultados da D3](sprints/evidencias/d3/resultados-testes-d3.md)

## 13. Orientações para regressão

Os testes da D3 devem ser executados novamente sempre que houver alterações relacionadas a:

- Registro ou cancelamento de aplicações.
- Atualização da data de liberação do talhão.
- Regras de carência.
- Persistência de aplicações.
- Gerenciamento de transações.
- Auditoria de cancelamentos.

## 14. Limitações

A validação contempla os cenários de falha transacional definidos neste plano, utilizando um banco PostgreSQL isolado.

Não contempla testes de concorrência, interrupção de infraestrutura ou recuperação após indisponibilidade completa do banco de dados.

Os resultados comprovam a ausência de inconsistências nos cenários executados, sem representar uma garantia absoluta para todos os possíveis tipos de falha.

## 15. Conclusão

A validação da D3 foi concluída com sucesso.

Os testes demonstraram que, diante das falhas forçadas, as operações de registro e cancelamento são desfeitas integralmente, preservando a consistência entre as aplicações e a data de liberação do talhão.

A medida estabelecida pela SCRUM-31 foi atendida, com zero casos de inconsistência observados nos cenários testados.