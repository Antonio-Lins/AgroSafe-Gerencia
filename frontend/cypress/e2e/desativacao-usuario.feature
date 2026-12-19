# language: pt

@US-31 @SCRUM-16 @R3 @regressao
Funcionalidade: Desativação de usuários
  Como Gestor
  Quero desativar usuários que não precisam mais de acesso
  Para impedir novos acessos sem perder os registros históricos

  Contexto:
    Dado que estou autenticado como Gestor
    E que existe um Operador de teste para a US-31

  @CT-31-E2E-01 @smoke
  Cenário: Gestor desativa um usuário ativo
    Quando acesso a listagem de usuários
    E seleciono a desativação do Operador da US-31
    E confirmo a desativação do usuário
    Então devo visualizar a confirmação de desativação
    E o Operador da US-31 deve aparecer como inativo
    E o cadastro do Operador da US-31 deve permanecer no backend

  @CT-31-E2E-02
  Cenário: Cancelar a confirmação de desativação
    Quando acesso a listagem de usuários
    E seleciono a desativação do Operador da US-31
    E cancelo a confirmação de desativação
    Então o Operador da US-31 deve permanecer ativo

  @CT-31-E2E-03
  Cenário: Usuário inativo permanece na listagem após recarregamento
    Dado que o Operador da US-31 foi desativado pela API
    Quando acesso a listagem de usuários
    E recarrego a página atual do AgroSafe
    Então o Operador da US-31 deve aparecer como inativo
    E não devem existir ações administrativas para o Operador inativo da US-31

  @CT-31-E2E-04 @excecao
  Cenário: Gestor não pode desativar a própria conta
    Dado que estou autenticado como um Gestor exclusivo da US-31
    Quando acesso a listagem de usuários
    Então não devo visualizar a opção de desativar minha conta
    E a tentativa de autodesativação pela API deve ser recusada

  @CT-31-E2E-05 @excecao
  Cenário: Usuário inativo não consegue realizar login
    Dado que o Operador da US-31 foi desativado pela API
    Quando tento entrar com as credenciais do Operador da US-31
    Então o login deve ser rejeitado
    E devo permanecer na página de login
    E não devo possuir uma sessão autenticada

  @CT-31-E2E-06 @excecao
  Cenário: Desativação invalida uma sessão anteriormente aberta
    Dado que o Operador da US-31 possui uma sessão ativa
    Quando o Gestor desativa o Operador e retorno à sessão anterior
    Então a sessão anterior da US-31 deve ser rejeitada
    E devo ser redirecionado para a página de login

  @CT-31-E2E-07 @excecao
  Cenário: Operador não pode desativar outro usuário
    Quando outro Operador tenta desativar o usuário da US-31
    Então a tentativa de desativação pelo Operador deve ser recusada
    E o cadastro alvo deve permanecer ativo

  @CT-31-E2E-08
  Cenário: Desativação preserva o histórico e a rastreabilidade
    Dado que o Operador da US-31 possui aplicação e colheita registradas
    Quando acesso a listagem de usuários
    E seleciono a desativação do Operador da US-31
    E confirmo a desativação do usuário
    Então o Operador da US-31 deve aparecer como inativo
    E o histórico e o lote do Operador da US-31 devem permanecer preservados