# language: pt

@R3 @US-36 @SCRUM-83 @regressao
Funcionalidade: Cancelamento e preservação de lotes
  Como Gestor
  Quero que o lote acompanhe o cancelamento da colheita
  Para preservar a rastreabilidade sem indicar um produto inexistente

  Contexto:
    Dado que existe um Gestor autenticado para os testes de lotes
    E que existe um talhão com três lotes de colheitas

  @smoke
  Cenário: Cancelar uma colheita reflete no lote correspondente
    Quando acesso o histórico do talhão para cancelar uma colheita
    E cancelo a colheita do lote mais recente pela interface
    E acesso a listagem de lotes do talhão de teste
    Então o lote correspondente deve aparecer como cancelado
    E os demais lotes devem permanecer ativos
    Quando acesso os detalhes do lote mais recente
    Então devo visualizar a situação e o motivo do cancelamento do lote
    E o lote deve permanecer preservado no backend
    E não deve existir uma ação para reativar o lote

  Cenário: Operador consulta um lote cancelado
    Dado que a colheita do lote mais recente está cancelada
    E alterno para o perfil Operador nos testes de lotes
    Quando acesso a listagem de lotes do talhão de teste
    Então o lote correspondente deve aparecer como cancelado
    Quando acesso os detalhes do lote mais recente
    Então devo visualizar a situação e o motivo do cancelamento do lote
    E o lote deve permanecer preservado no backend
    E não deve existir uma ação para reativar o lote
    E não devo visualizar a opção de exportar o relatório