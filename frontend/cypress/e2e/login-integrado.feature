
# language: pt

@regressao
Funcionalidade: Login integrado ao backend

  Como usuário do AgroSafe
  Quero acessar o sistema com minhas credenciais
  Para utilizar as funcionalidades permitidas ao meu perfil

  @US-02 @UI-01 @CT-02 @CT-60 @R1 @R2 @smoke
  Esquema do Cenário: Login válido redireciona ao painel
    Dado que estou na página de login
    Quando utilizo a conta de demonstração "<perfil>"
    E clico no botão Entrar
    Então devo acessar o painel de talhões
    E devo estar autenticado com o perfil "<perfil>"

    Exemplos:
      | perfil   |
      | Gestor   |
      | Operador |

  @US-02 @CT-03 @R1 @excecao
  Cenário: Login com senha incorreta
    Dado que estou na página de login
    Quando utilizo a conta de demonstração "Gestor"
    E informo a senha "senha-incorreta"
    E tento entrar com credenciais inválidas
    Então o login deve ser rejeitado
    E devo permanecer na página de login
    E não devo possuir uma sessão autenticada

  @US-02 @CT-04 @R1 @excecao
  Cenário: Login com usuário inexistente
    Dado que estou na página de login
    Quando informo o e-mail "inexistente@example.invalid"
    E informo a senha "senha-teste"
    E tento entrar com credenciais inválidas
    Então o login deve ser rejeitado
    E devo permanecer na página de login
    E não devo possuir uma sessão autenticada

  @US-02 @CT-05 @R1 @excecao
  Esquema do Cenário: Login sem preencher campos obrigatórios
    Dado que estou na página de login
    Quando informo o e-mail "<email>"
    E informo a senha "<senha>"
    Então o formulário não deve permitir o login incompleto
    E devo permanecer na página de login
    E não devo possuir uma sessão autenticada

    Exemplos:
      | email              | senha      |
      |                    |            |
      | gestor@agrosafe.com|            |
      |                    | senha-teste|

  @US-03 @UI-01 @CT-08 @CT-61 @R1 @R2 @excecao
  Cenário: Acesso a uma rota protegida sem sessão
    Dado que não estou autenticado
    Quando tento acessar uma rota protegida
    Então devo ser redirecionado para a página de login

  @UI-01 @CT-62 @R2
  Cenário: Logout encerra a sessão
    Dado que estou autenticado como Gestor
    Quando clico no botão Sair
    Então devo ser redirecionado para a página de login
    Quando tento acessar uma rota protegida
    Então devo ser redirecionado para a página de login
