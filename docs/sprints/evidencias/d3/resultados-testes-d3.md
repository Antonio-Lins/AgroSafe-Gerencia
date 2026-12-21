# Resultados dos Testes — D3: Consistência entre aplicação e talhão

## 1. Identificação

- **Task:** SCRUM-31
- **Driver arquitetural:** D3
- **Atributo de qualidade:** Confiabilidade
- **Origem:** RNF04 e observação de modelagem da seção 9.3
- **Histórias relacionadas:** US-09, US-18 e US-19
- **Responsável:** Antonio Lins

## 2. Objetivo

Validar a consistência transacional entre as operações de registro e cancelamento de aplicações e a atualização da data de liberação do talhão.

Em caso de falha durante a operação, nenhuma alteração parcial deve permanecer no banco de dados.

## 3. Ambiente de testes

- Backend Java com Spring Boot.
- Banco de dados PostgreSQL.
- Testes automatizados com JUnit.
- Perfil de integração: `migrationtest`.
- Banco isolado: `agrosafe_migration_test`.
- Classe de testes: `AplicacaoRollbackIT.java`.

## 4. Estratégia de validação

Os testes utilizam restrições temporárias do tipo `CHECK` no PostgreSQL para provocar falhas durante a atualização da data de liberação do talhão.

Após a falha, os registros são consultados novamente para verificar se a transação foi integralmente desfeita.

A violação da restrição é identificada pelo código SQLSTATE `23514`.

Também são executados controles positivos após a remoção da restrição, comprovando que as operações funcionam normalmente na ausência da falha.

## 5. Cenários executados

| Identificador | Cenário | Resultado |
|---|---|---|
| RD02-01 | Falha no registro da segunda aplicação | Aprovado |
| RD02-02 | Falha no cancelamento entre duas aplicações | Aprovado |
| RD02-03 | Falha no registro da primeira aplicação | Aprovado |
| RD02-04 | Falha no cancelamento da última aplicação ativa | Aprovado |

## 6. Resultados observados

Os testes de integração validaram:

- Ausência de aplicações parcialmente registradas.
- Preservação da data de liberação anterior à falha.
- Preservação da condição ativa das aplicações cujo cancelamento falhou.
- Ausência de dados de auditoria parcialmente persistidos.
- Consistência entre a data de liberação do talhão e suas aplicações ativas.
- Funcionamento normal das operações após a remoção das restrições.

### Indicadores da D3

| Indicador | Resultado |
|---|---|
| Cenários de falha executados | 4 |
| Cenários aprovados | 4 |
| Casos de inconsistência observados | 0 |
| Medida exigida pela D3 | 0 casos |
| Critério de aceite | Atendido |

## 7. Testes de regressão

Além dos testes específicos da D3, foi executada a suíte padrão de testes do backend.

Comando dos testes de rollback:

`./mvnw clean test -Dtest=AplicacaoRollbackIT`

Comando dos testes de regressão:

`./mvnw clean test`

Ambas as execuções foram concluídas com sucesso.

## 8. Evidências

### 8.1. Testes de rollback

![Execução dos testes de rollback da D3](01-testes-rollback-d3.png)

### 8.2. Testes de regressão

![Execução dos testes de regressão do backend](02-testes-regressao-backend.png)

## 9. Conclusão

Os resultados demonstram que a implementação transacional existente preserva a consistência entre as aplicações e a data de liberação dos talhões nos cenários avaliados.

Foram observados zero casos de inconsistência nos quatro cenários de falha forçada.

Não foi necessário modificar o código de produção, pois os métodos de registro e cancelamento já utilizam a anotação `@Transactional`.

A SCRUM-31 atende ao critério de aceite da D3 nos cenários testados.