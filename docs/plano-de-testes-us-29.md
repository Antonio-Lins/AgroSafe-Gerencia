# Plano de testes: US-29 · Cadastrar usuário

**Autoria dos testes:** Antonio
**Conferência (QA):** a confirmar com o QA da sprint
**Ticket:** SCRUM-14
**Endpoint coberto:** `POST /usuarios`
**Tela coberta:** `/usuarios/novo` (somente Gestor)
**Automação (backend):** `backend/src/test/java/br/com/agrosafe/backend/controller/UsuarioCadastroIntegracaoTest.java`
**Automação (front-end):** `frontend/src/features/usuarios/tests/usuarioService.test.js` e `frontend/src/features/usuarios/tests/UsuarioNovo.test.jsx`

## Escopo

- **Dentro:** cadastro de usuário com nome, e-mail, senha e perfil; senha guardada em hash (BCrypt); validação de campos obrigatórios, formato de e-mail, tamanho da senha (8 a 72 bytes em UTF-8) e perfil; e-mail único sem diferenciar maiúsculas de minúsculas; acesso por perfil (só Gestor) e acesso sem login; tela de cadastro e item de menu exclusivo do Gestor.
- **Fora:** edição (US-30), desativação (US-31) e listagem de usuários (US-32); o login em si (US-02). Aqui, o login é usado apenas para provar que a senha foi gravada corretamente (CT-29-13).

## Rastreabilidade com os critérios de aceite

| Cenário do Gherkin | Casos de teste |
|---|---|
| Cadastrar usuário com sucesso | CT-29-01, CT-29-11, CT-29-13, CT-29-18 |
| Campos obrigatórios vazios | CT-29-02, CT-29-14 |
| E-mail já existente | CT-29-03, CT-29-12, CT-29-19 |
| Operador tenta cadastrar usuário | CT-29-04, CT-29-20, VM-29-02 |
| Sem login (acesso não autenticado) | CT-29-05 |
| Dados inválidos (e-mail, senha, perfil) | CT-29-06 a CT-29-10, CT-29-15 a CT-29-17 |

## Casos de teste automatizados: backend

| ID | Cenário | Pré-condição | Perfil | Resultado esperado |
|---|---|---|---|---|
| CT-29-01 | Cadastro com sucesso | Dados válidos, e-mail novo | Gestor | 201; resposta com `id`, `nome`, `email`, `perfil` e sem senha nem hash; usuário gravado; senha gravada diferente da digitada e conferida pelo BCrypt |
| CT-29-02 | Campos obrigatórios vazios | Nome, e-mail, senha vazios e perfil nulo | Gestor | 400 com `campos.nome`, `campos.email`, `campos.senha` e `campos.perfil`; nenhum usuário novo gravado |
| CT-29-03 | E-mail já existente | Usuário `joao@fazenda.com` já cadastrado | Gestor | 409 com "E-mail já está em uso."; nenhum usuário novo gravado |
| CT-29-04 | Operador tenta cadastrar | Dados válidos | Operador | 403; nenhum usuário gravado |
| CT-29-05 | Cadastro sem login | Dados válidos | Sem login | 401; nenhum usuário gravado |
| CT-29-06 | E-mail com formato inválido | E-mail `joao` | Gestor | 400 com `campos.email` = "Informe um e-mail válido"; nada gravado |
| CT-29-07 | Senha com menos de 8 caracteres | Senha de 7 caracteres | Gestor | 400 com `campos.senha` = "A senha deve ter de 8 a 72 caracteres"; a senha digitada não aparece na resposta; nada gravado |
| CT-29-08 | Senha com mais de 72 bytes | Senha de 73 caracteres | Gestor | 400 com a mesma mensagem de `campos.senha`; nada gravado |
| CT-29-09 | Senha com acentos conta bytes | 40 letras "ã" (40 caracteres, 80 bytes) | Gestor | 400 com a mesma mensagem de `campos.senha`; nada gravado |
| CT-29-10 | Perfil inexistente | Perfil `ADMIN` | Gestor | 400 com `campos.perfil` = "Perfil inválido. Use GESTOR ou OPERADOR"; nada gravado |
| CT-29-11 | Senhas nos limites | Senhas de exatamente 8 e de 72 bytes | Gestor | 201 nos dois casos; usuários gravados |
| CT-29-12 | E-mail em minúsculas e único | Cadastro com `JOAO@FAZENDA.COM`, depois `joao@fazenda.com` | Gestor | 1º: 201 e e-mail gravado em minúsculas; 2º: 409 "E-mail já está em uso." |
| CT-29-13 | Gestor cadastrado autentica | Gestor cadastrado pela API | Gestor | 201 com perfil `GESTOR`; `POST /api/auth/login` com a senha informada devolve 200 |

## Casos de teste automatizados: front-end

### Tela de cadastro (`UsuarioNovo.test.jsx`)

| ID | Cenário | Ação | Resultado esperado |
|---|---|---|---|
| CT-29-14 | Campos obrigatórios vazios | Clicar em Cadastrar sem preencher | Mensagens de nome, e-mail, senha e perfil obrigatórios; API não é chamada |
| CT-29-15 | E-mail com formato inválido | Digitar `joao` no e-mail | "Informe um e-mail válido"; API não é chamada |
| CT-29-16 | Senha com menos de 8 caracteres | Digitar senha de 7 caracteres | "A senha deve ter de 8 a 72 caracteres"; API não é chamada |
| CT-29-17 | Senha conta bytes | Digitar 40 letras "ã" | Mesma mensagem de senha; API não é chamada |
| CT-29-18 | Cadastro com sucesso | Preencher tudo e cadastrar | API chamada com os dados corretos; mensagem "Usuário João Silva cadastrado com sucesso."; formulário limpo |
| CT-29-19 | E-mail já em uso (409) | API responde 409 | Mensagem embaixo do campo de e-mail, com borda de erro; sem faixa de erro geral nem de sucesso |
| CT-29-20 | Acesso recusado (403) | API responde 403 | Faixa de erro geral com "Você não tem permissão para fazer isso." |
| CT-29-21 | Cancelar | Clicar em Cancelar | Volta ao início; API não é chamada |

### Serviço de API (`usuarioService.test.js`)

| ID | Cenário | Resultado esperado |
|---|---|---|
| CT-29-22 | Envio dos dados | `POST /usuarios` com o corpo em JSON; retorno `ok` com os dados do usuário |
| CT-29-23 | E-mail em uso (409) | Retorno com `ok: false`, `status` 409 e a mensagem do servidor |
| CT-29-24 | Campos obrigatórios (400) | Retorno com `campos` indicando cada campo |
| CT-29-25 | Sem permissão (403) | Retorno com a mensagem padrão de permissão |
| CT-29-26 | Falha de conexão | Retorno com `status` 0 e mensagem de falha de conexão |

## Verificação manual

| ID | Passo | Resultado esperado |
|---|---|---|
| VM-29-01 | Entrar como Gestor e olhar o menu | Item "Novo usuário" visível; o clique abre `/usuarios/novo` |
| VM-29-02 | Entrar como Operador e olhar o menu; digitar `/usuarios/novo` na barra de endereço | Item "Novo usuário" não aparece; o endereço direto leva de volta ao início |
| VM-29-03 | Cadastrar um usuário pela tela e depois entrar com ele | Login funciona com o e-mail e a senha informados |
| VM-29-04 | Abrir `/usuarios/novo` em 360 px de largura | Sem rolagem horizontal; campos e botões fáceis de tocar (critério D7) |

## Como executar

```bash
cd backend
./mvnw test -Dtest=UsuarioCadastroIntegracaoTest   # só esta classe
./mvnw verify                                      # tudo, como no CI

cd ../frontend
npx vitest run src/features/usuarios               # só os testes de usuários
npm run lint
```

## Observações

- Os testes de backend que precisam de perfil usam `@WithMockUser`. Só o CT-29-13 usa o login de verdade, para provar que a senha gravada em hash é aceita na autenticação.
- Cada teste de backend roda dentro de uma transação desfeita ao final, então não deixa usuários no banco. Como a carga inicial já cria usuários, os testes comparam a quantidade antes e depois, em vez de esperar zero.
- A regra de senha conta **bytes** em UTF-8 (limite do BCrypt), por isso 40 letras "ã" são recusadas (CT-29-09 e CT-29-17).
- O e-mail é normalizado para minúsculas no servidor antes de gravar e antes de checar a unicidade (CT-29-12).
- O formato do e-mail é conferido nos dois lados, com regras ligeiramente diferentes: o front exige um ponto no domínio (por exemplo `joao@fazenda.com`), enquanto a validação do servidor aceita também `joao@fazenda`. Vale combinar com o time se o servidor deve ficar igual ao front.

## Pendências de definição

- **Aparece na listagem de usuários:** esse trecho do critério de aceite depende da US-32 (listar usuário). Nesta US, o cadastro é comprovado pelo teste de backend (CT-29-01), pelo login do novo usuário (CT-29-13, VM-29-03) e pelo teste da tela (CT-29-18).
- **Novo usuário nasce ativo:** depende do campo `ativo`, ligado à US-31 (desativar usuário). Confirmar com quem faz a US-31 qual PR cria o campo, e acrescentar então um caso de teste para o cadastro.

## Critérios de pronto da US-29

- [ ] Todos os casos CT-29-01 a CT-29-26 passam no CI
- [ ] Verificações manuais VM-29-01 a VM-29-04 executadas
- [ ] QA conferiu que os testes estão neste plano e no plano de testes da sprint
- [ ] Pull request revisado por outra pessoa do time
- [ ] Build da `main` continua verde após o merge
- [ ] Demonstrado na review da sprint e aceito pelo PO (aceite registrado na issue)
- [ ] Bugs encontrados registrados como issue Bug