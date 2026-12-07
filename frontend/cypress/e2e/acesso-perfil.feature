
# language: pt

@US-03 @R1 @regressao
Funcionalidade: Controle de acesso por perfil

  Como usuário do AgroSafe
  Quero acessar apenas as funcionalidades permitidas ao meu perfil
  Para preservar a segurança e a integridade dos registros

  @CT-06 @smoke
  Cenário: Gestor pode acessar o cadastro de talhão
    Dado que estou autenticado como Gestor
    Quando acesso a listagem de talhões
    Então devo visualizar a opção "Novo talhão"
    Quando clico na opção "Novo talhão"
    Então devo visualizar o formulário de cadastro de talhão

  @CT-06
  Cenário: Gestor pode acessar o cadastro de defensivo
    Dado que estou autenticado como Gestor
    Quando acesso a listagem de defensivos
    Então devo visualizar a opção "Novo defensivo"
    Quando clico na opção "Novo defensivo"
    Então devo visualizar o formulário de cadastro de defensivo

  @CT-07 @excecao
  Cenário: Operador pode consultar mas não cadastrar talhões
    Dado que estou autenticado como Gestor
    E que existe um talhão cadastrado
    E que estou autenticado como Operador
    Quando acesso a listagem de talhões
    Então devo visualizar a listagem de talhões
    E devo visualizar o talhão criado para o teste
    E não devo visualizar a opção "Novo talhão"
    E não devo visualizar ações de edição ou exclusão
    E devo visualizar a mensagem de acesso restrito ao Gestor

  @CT-07 @excecao
  Cenário: Operador pode consultar mas não cadastrar defensivos
    Dado que estou autenticado como Gestor
    E que existe um defensivo cadastrado
    E que estou autenticado como Operador
    Quando acesso a listagem de defensivos
    Então devo visualizar a listagem de defensivos
    E devo visualizar o defensivo criado para o teste
    E não devo visualizar a opção "Novo defensivo"
    E não devo visualizar ações de edição ou exclusão
    E devo visualizar a mensagem de acesso restrito ao Gestor
