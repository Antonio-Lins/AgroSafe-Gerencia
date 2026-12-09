# language: pt

@R3 @US-35 @SCRUM-82 @regressao
Funcionalidade: Listagem de lotes por talhão e período
  Como Gestor ou Operador
  Quero listar os lotes de um talhão e filtrar por período
  Para localizar rapidamente os lotes gerados pelas colheitas

  Contexto:
    Dado que existe um Gestor autenticado para os testes de lotes

  @smoke
  Cenário: Listar lotes de um talhão
    Dado que existe um talhão com três lotes de colheitas
    E existe um lote pertencente a outro talhão
    Quando acesso a listagem de lotes do talhão de teste
    Então os três lotes devem aparecer com seus dados e situação
    E o lote do outro talhão não deve aparecer

  Cenário: Filtrar lotes por período
    Dado que existe um talhão com três lotes de colheitas
    Quando acesso a listagem de lotes do talhão de teste
    E filtro os lotes pelas datas dos dois registros mais recentes
    Então somente os dois lotes mais recentes devem aparecer

  Cenário: Limpar filtros da listagem de lotes
    Dado que existe um talhão com três lotes de colheitas
    Quando acesso a listagem de lotes do talhão de teste
    E filtro os lotes pelas datas dos dois registros mais recentes
    E limpo os filtros de lotes
    Então os três lotes devem aparecer com seus dados e situação

  Cenário: Consultar talhão sem lotes
    Dado que existe um talhão sem lotes
    Quando acesso a listagem de lotes do talhão de teste
    Então devo ser informado de que o talhão não possui lotes

  @excecao
  Cenário: Informar período inválido na listagem de lotes
    Dado que existe um talhão com três lotes de colheitas
    Quando acesso a listagem de lotes do talhão de teste
    E informo um período inválido para os lotes
    Então o sistema deve informar que o período de lotes é inválido
    E os três lotes devem aparecer com seus dados e situação

  @smoke
  Cenário: Operador consulta os detalhes de um lote
    Dado que existe um talhão com três lotes de colheitas
    E alterno para o perfil Operador nos testes de lotes
    Quando acesso a listagem de lotes do talhão de teste
    E acesso os detalhes do lote mais recente
    Então devo visualizar os dados de rastreabilidade do lote