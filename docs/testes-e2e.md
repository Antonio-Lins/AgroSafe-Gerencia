# Testes E2E — AgroSafe

## 1. Objetivo

Os testes end-to-end (E2E) do AgroSafe verificam os principais fluxos de utilização do sistema, considerando a integração entre frontend, backend e banco de dados.

A automação utiliza Cypress e Cucumber, com cenários escritos em Gherkin, seguindo a abordagem BDD e os critérios de aceite das histórias de usuário.

## 2. Tecnologias

- Cypress;
- @badeball/cypress-cucumber-preprocessor;
- Gherkin;
- React e Vite;
- Spring Boot;
- H2 em memória;
- GitHub Actions.

## 3. Estrutura de diretórios

```text
frontend/
├── cypress/
│   ├── e2e/
│   ├── fixtures/
│   └── support/
│       ├── helpers/
│       ├── step_definitions/
│       └── e2e.js
├── cypress.config.js
└── .cypress-cucumber-preprocessorrc.json
```

- **e2e:** arquivos `.feature` contendo os cenários Gherkin.
- **fixtures:** dados-base fictícios utilizados nos testes.
- **helpers:** funções reutilizáveis para criação de registros pela API, geração de dados únicos e manipulação de datas.
- **step_definitions:** implementação dos passos definidos nos cenários Gherkin.

## 4. Execução local

O backend deve estar em execução na porta 8080, utilizando um banco dedicado aos testes. Recomenda-se utilizar a configuração padrão com H2 em memória.

Na pasta `frontend`, instalar as dependências:

```bash
npm ci
```

Iniciar o frontend:

```bash
npm run dev
```

Com o backend e o frontend em execução, utilizar outro terminal na pasta `frontend` para executar um dos comandos abaixo.

### Modo interativo

```bash
npm run e2e:open
```

Permite selecionar os arquivos `.feature`, acompanhar a execução e investigar falhas pela interface do Cypress.

### Suíte completa

```bash
npm run e2e:run
```

Executa todos os cenários E2E em modo headless.

### Testes smoke

```bash
npm run e2e:smoke
```

Executa somente os cenários identificados com a tag `@smoke`.

## 5. Convenções BDD

Os cenários devem ser escritos em português, utilizando `# language: pt` no início dos arquivos `.feature`.

Os arquivos são organizados por funcionalidade, com reutilização de steps sempre que possível.

Tags utilizadas:

| Tag | Finalidade |
|---|---|
| @US-XX | História de usuário relacionada |
| @CT-XX | Caso do plano de teste |
| @UI-XX | Requisito de interface |
| @RX | Release relacionada |
| @smoke | Cenários essenciais |
| @regressao | Cenários de regressão |
| @excecao | Cenários de erro ou exceção |
| @RD-XX | Risco relacionado |
| @DX | Driver de qualidade relacionado |

## 6. Dados e isolamento dos testes

Cada cenário deve preparar seus próprios dados, evitando dependências de outros cenários ou de registros cadastrados manualmente.

Os helpers utilizam identificadores únicos para evitar conflitos entre execuções.

A preparação de registros pode ser realizada diretamente pela API, enquanto a funcionalidade sob teste deve ser exercitada pela interface.

O banco H2 em memória é reinicializado ao reiniciar o processo do backend. O isolamento do Cypress não implica a limpeza automática do banco entre cenários.

Não executar os testes contra bancos que contenham dados reais.

## 7. Integração contínua

O workflow de CI contém um job dedicado aos testes E2E, responsável por:

1. Configurar Java e Node.js;
2. Instalar as dependências;
3. Compilar e iniciar o backend;
4. Iniciar o frontend;
5. Aguardar a disponibilidade dos serviços;
6. Executar a suíte completa do Cypress;
7. Publicar evidências e logs em caso de falha.

Os artefatos de falhas ficam disponíveis no GitHub Actions por sete dias, sem serem versionados no repositório.

## 8. Cobertura inicial

| Funcionalidade | Execuções automatizadas |
|---|---:|
| Autenticação | 9 |
| Controle de acesso por perfil | 4 |
| Cadastro de talhões | 3 |
| Cadastro de defensivos | 4 |
| Registro de aplicações | 8 |
| Disponibilidade do botão de colheita | 2 |
| Registro de colheitas | 8 |
| Cancelamentos e recálculo da liberação | 7 |
| **Total** | **45** |

A suíte inicial possui 45 execuções automatizadas, incluindo 14 testes smoke.

A cobertura deverá ser ampliada conforme a evolução das histórias de usuário, dos planos de teste e dos riscos do projeto.

Os testes E2E complementam, mas não substituem, os testes unitários, de integração, de API e de usabilidade.

## Rastreabilidade de lotes — Sprint 4 / Release 3

A suíte E2E foi ampliada para validar as funcionalidades
de rastreabilidade de lotes e a regressão do recarregamento
das páginas do sistema.

### US-35 — Listagem de lotes por talhão e período

- Listagem dos lotes associados ao talhão.
- Isolamento entre lotes de diferentes talhões.
- Aplicação e limpeza dos filtros de período.
- Tratamento de períodos inválidos.
- Mensagem para talhões sem lotes.
- Consulta de rastreabilidade pelo Operador.

### US-36 — Cancelamento e preservação de lotes

- Reflexo do cancelamento da colheita no lote correspondente.
- Preservação dos dados e do código do lote cancelado.
- Exibição da situação e do motivo do cancelamento.
- Preservação dos demais lotes.
- Consulta de lotes cancelados pelo Operador.
- Ausência de ação de reativação.

### US-37 — Exportação de relatório de rastreabilidade

- Exportação de relatórios PDF de lotes ativos e cancelados.
- Validação dos cabeçalhos HTTP da exportação.
- Verificação do download e dos marcadores do arquivo PDF.
- Restrição da exportação ao perfil Gestor.
- Rejeição de requisições sem autenticação.

### Regressão do recarregamento de páginas

Foram adicionados cenários para verificar o acesso direto
e o recarregamento das rotas do frontend, garantindo que
o proxy do Vite não encaminhe indevidamente requisições
de navegação ao backend.

Páginas contempladas:

- Talhões.
- Defensivos.
- Registro de aplicação.
- Registro de colheita.
- Histórico do talhão.
- Listagem e detalhes de lotes.

### Preparação dos dados

Os cenários de rastreabilidade utilizam a API real para
cadastrar talhões e registrar colheitas, aproveitando a
geração automática de lotes implementada na US-33.

Cada cenário utiliza dados exclusivos e datas relativas
ao dia de execução, considerando o fuso America/Fortaleza.

### Resultados da ampliação

- 18 novos cenários E2E.
- 6 novos cenários classificados como smoke.
- 63 cenários E2E acumulados.
- 20 cenários smoke acumulados.

## US-31 — Desativação de usuários

A US-31 foi implementada por meio da desativação lógica de usuários,
em substituição à exclusão física, garantindo a preservação dos
registros e do histórico de rastreabilidade.

### Automação E2E

- Feature: `frontend/cypress/e2e/desativacao-usuario.feature`.
- Step definitions: `frontend/cypress/support/step_definitions/desativacao-usuarios.js`.
- Quantidade: 8 cenários.
- Release: 3.
- Sprint: 5.

### Regras verificadas

A cobertura de testes da US contempla:

- Desativação de usuários por um Gestor autorizado.
- Atualização da situação do usuário na listagem.
- Confirmação da operação de desativação.
- Impedimento da autodesativação.
- Restrições de acesso para usuários não autorizados.
- Impedimento de autenticação de usuários inativos.
- Invalidação de sessões anteriormente autenticadas.
- Preservação do histórico e dos registros associados aos usuários.
- Proteção contra operações administrativas concorrentes.

Essas regras são verificadas de forma complementar pelos testes
automatizados de frontend, backend, PostgreSQL e E2E.

### Execução isolada

Na pasta `frontend`:

    npm run e2e:run -- --spec "cypress/e2e/desativacao-usuario.feature"

### Validação

- Cenários E2E executados com sucesso.
- Suíte completa de regressão E2E aprovada.
- Suíte smoke aprovada.
- Testes executados com frontend e backend reais.