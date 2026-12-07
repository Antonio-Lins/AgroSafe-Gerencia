
# language: pt

@UI-01 @regressao
Funcionalidade: Login integrado ao backend

  Como usuário do AgroSafe
  Quero acessar o sistema com minhas credenciais
  Para utilizar as funcionalidades permitidas ao meu perfil

  @CT-60 @smoke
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

  @CT-61
  Cenário: Acesso a uma rota protegida sem sessão
    Dado que não estou autenticado
    Quando tento acessar uma rota protegida
    Então devo ser redirecionado para a página de login

  @CT-62
  Cenário: Logout encerra a sessão
    Dado que estou autenticado como Gestor
    Quando clico no botão Sair
    Então devo ser redirecionado para a página de login
    Quando tento acessar uma rota protegida
    Então devo ser redirecionado para a página de login
