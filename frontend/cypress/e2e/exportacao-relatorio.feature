# language: pt

@R3 @US-37 @SCRUM-84 @regressao
Funcionalidade: Exportação do relatório de rastreabilidade
  Como Gestor
  Quero exportar o relatório de rastreabilidade de um lote
  Para disponibilizar suas informações em auditorias

  Contexto:
    Dado que existe um Gestor autenticado para os testes de lotes
    E que existe um talhão com três lotes de colheitas

  @smoke
  Cenário: Gestor exporta relatório de lote ativo
    Quando acesso a listagem de lotes do talhão de teste
    E acesso os detalhes do lote mais recente
    E solicito a exportação do relatório do lote
    Então a API deve retornar o relatório em PDF
    E o arquivo PDF do lote deve ser baixado pelo navegador

  Cenário: Gestor exporta relatório de lote cancelado
    Dado que a colheita do lote mais recente está cancelada
    Quando acesso a listagem de lotes do talhão de teste
    E acesso os detalhes do lote mais recente
    Então devo visualizar a situação e o motivo do cancelamento do lote
    Quando solicito a exportação do relatório do lote
    Então a API deve retornar o relatório em PDF
    E o arquivo PDF do lote deve ser baixado pelo navegador

  @excecao
  Cenário: Operador não pode exportar relatório
    Dado alterno para o perfil Operador nos testes de lotes
    Quando acesso a listagem de lotes do talhão de teste
    E acesso os detalhes do lote mais recente
    Então não devo visualizar a opção de exportar o relatório
    E a API deve impedir a exportação pelo Operador

  @excecao
  Cenário: Usuário não autenticado não pode exportar relatório
    Quando encerro a sessão para os testes de exportação
    Então a API deve impedir a exportação sem autenticação