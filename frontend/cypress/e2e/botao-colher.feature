
# language: pt

@US-14 @R2 @regressao
Funcionalidade: Disponibilidade da colheita no painel

  Como usuário do AgroSafe
  Quero identificar quando um talhão está disponível para colheita
  Para evitar colher durante o período de carência

  Contexto:
    Dado que estou autenticado como Gestor
    E que existe um talhão cadastrado

  @CT-31 @CT-33 @CT-45 @US-19 @RD-01 @RD-09 @smoke
  Cenário: Botão de colheita bloqueado durante a quarentena
    Dado que o talhão possui uma aplicação de hoje com carência de 7 dias
    Quando atualizo o painel de talhões
    Então o painel deve identificar o talhão como "Em quarentena"
    E o painel deve exibir a data de liberação do talhão
    E o botão de colheita do talhão deve estar desabilitado

  @CT-32 @CT-34 @RD-09
  Cenário: Botão de colheita habilitado após o período de carência
    Dado que o talhão possui uma aplicação de 8 dias atrás com carência de 7 dias
    Quando atualizo o painel de talhões
    Então o painel deve identificar o talhão como "Livre"
    E o atalho de colheita do talhão deve estar disponível
