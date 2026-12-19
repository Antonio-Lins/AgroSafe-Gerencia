# language: pt

@US-32 @R3 @regressao
Funcionalidade: Listagem de usuários

  Como Gestor
  Quero visualizar a lista de usuários
  Para consultar quem tem acesso e com qual perfil

  @CT-32-08 @smoke
  Cenário: Gestor visualiza a lista de usuários
    Dado que estou autenticado como Gestor
    Quando acesso a listagem de usuários
    Então devo visualizar o usuário "gestor@agrosafe.com" com perfil "Gestor" e situação "Ativo"
    E devo visualizar o usuário "operador@agrosafe.com" com perfil "Operador" e situação "Ativo"
    E a listagem de usuários não deve exibir senha
    E devo visualizar a opção "Novo usuário"

  @CT-32-09 @excecao
  Cenário: Operador não vê o menu de usuários e não acessa a listagem
    Dado que estou autenticado como Operador
    Então não devo visualizar o item de menu "Usuários"
    Quando tento acessar a listagem de usuários pelo endereço
    Então devo acessar o painel de talhões

  @CT-32-10 @excecao
  Cenário: Usuário sem login é redirecionado para o login
    Dado que não estou autenticado
    Quando tento acessar a listagem de usuários pelo endereço
    Então devo ser redirecionado para a página de login