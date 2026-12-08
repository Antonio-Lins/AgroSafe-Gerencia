
# language: pt

@US-05 @R1 @regressao
Funcionalidade: Cadastro de talhões

  Como Gestor do AgroSafe
  Quero cadastrar talhões com dados válidos
  Para controlar as áreas de cultivo da propriedade

  Contexto:
    Dado que estou autenticado como Gestor

  @CT-11 @smoke
  Cenário: Cadastro de talhão com dados válidos
    Quando acesso a listagem de talhões
    E clico na opção "Novo talhão"
    E preencho os dados válidos de um novo talhão
    E confirmo o cadastro
    Então o talhão deve ser cadastrado com sucesso
    E devo visualizar a mensagem de sucesso "Talhão salvo."
    E o formulário deve ser fechado
    E devo visualizar o talhão criado para o teste

  @CT-12 @excecao
  Cenário: Cadastro de talhão sem campos obrigatórios
    Quando acesso a listagem de talhões
    E clico na opção "Novo talhão"
    E monitoro as requisições de cadastro de talhão
    E confirmo o cadastro
    Então devo visualizar a mensagem de validação "O código é obrigatório"
    E devo visualizar a mensagem de validação "Os hectares são obrigatórios"
    E devo visualizar a mensagem de validação "A cultura é obrigatória"
    E o cadastro de talhão não deve ser enviado à API
    E o formulário deve permanecer aberto

  @CT-13 @excecao
  Cenário: Cadastro de talhão com código duplicado
    Dado que existe um talhão cadastrado
    Quando acesso a listagem de talhões
    E clico na opção "Novo talhão"
    E preencho os dados com o código do talhão existente
    E confirmo o cadastro
    Então o cadastro deve ser rejeitado por código duplicado
    E o formulário deve permanecer aberto
    E deve existir apenas um talhão com esse código
