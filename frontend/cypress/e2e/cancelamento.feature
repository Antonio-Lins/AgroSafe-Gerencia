
# language: pt

@R3 @regressao
Funcionalidade: Cancelamento de aplicações e colheitas

  Como Gestor do AgroSafe
  Quero cancelar registros informando um motivo
  Para corrigir registros sem comprometer o histórico

  Contexto:
    Dado que estou autenticado como Gestor
    E que existe um talhão cadastrado

  @US-20 @US-21 @CT-46 @CT-52 @CT-80 @D2 @D5 @D6 @smoke
  Cenário: Cancelar a única aplicação libera o talhão
    Dado que o talhão possui uma aplicação de hoje com carência de 7 dias
    Quando acesso o histórico do talhão criado
    E solicito o cancelamento da aplicação preparada
    E informo o motivo de cancelamento "Aplicação registrada incorretamente"
    E confirmo o cancelamento do registro
    Então o cancelamento deve ser realizado com sucesso
    E o registro deve permanecer cancelado no histórico
    E o talhão deve ficar livre após o cancelamento

  @US-21 @CT-51 @D2 @RD-01 @smoke
  Cenário: Cancelar aplicação de maior liberação recalcula o talhão
    Dado que o talhão possui uma aplicação de hoje com carência de 7 dias
    E que o talhão possui uma aplicação de hoje com carência de 30 dias
    Quando acesso o histórico do talhão criado
    E solicito o cancelamento da aplicação preparada
    E informo o motivo de cancelamento "Correção do registro de aplicação"
    E confirmo o cancelamento do registro
    Então o cancelamento deve ser realizado com sucesso
    E o registro deve permanecer cancelado no histórico
    E a liberação após o cancelamento deve corresponder a hoje mais 7 dias

  @US-21 @CT-53 @D2
  Cenário: Cancelar aplicação de menor liberação mantém a maior data
    Dado que o talhão possui uma aplicação de hoje com carência de 30 dias
    E que o talhão possui uma aplicação de hoje com carência de 7 dias
    Quando acesso o histórico do talhão criado
    E solicito o cancelamento da aplicação preparada
    E informo o motivo de cancelamento "Correção do registro de aplicação"
    E confirmo o cancelamento do registro
    Então o cancelamento deve ser realizado com sucesso
    E o registro deve permanecer cancelado no histórico
    E a liberação após o cancelamento deve corresponder a hoje mais 30 dias

  @US-20 @CT-47 @D5 @RD-05 @excecao
  Cenário: Impedir cancelamento de aplicação sem motivo
    Dado que o talhão possui uma aplicação de hoje com carência de 7 dias
    Quando acesso o histórico do talhão criado
    E solicito o cancelamento da aplicação preparada
    E confirmo o cancelamento do registro
    Então devo visualizar o erro de motivo obrigatório
    E o cancelamento não deve ser enviado à API
    E o registro deve permanecer ativo no backend

  @US-22 @CT-56 @CT-80 @D5 @D6 @smoke
  Cenário: Cancelar colheita preserva o registro no histórico
    Dado que existe uma colheita registrada para o talhão
    Quando acesso o histórico do talhão criado
    E solicito o cancelamento da colheita preparada
    E informo o motivo de cancelamento "Quantidade registrada incorretamente"
    E confirmo o cancelamento do registro
    Então o cancelamento deve ser realizado com sucesso
    E o registro deve permanecer cancelado no histórico
    E o talhão deve continuar com estado livre

  @US-22 @CT-57 @D5 @RD-05 @excecao
  Cenário: Impedir cancelamento de colheita sem motivo
    Dado que existe uma colheita registrada para o talhão
    Quando acesso o histórico do talhão criado
    E solicito o cancelamento da colheita preparada
    E confirmo o cancelamento do registro
    Então devo visualizar o erro de motivo obrigatório
    E o cancelamento não deve ser enviado à API
    E o registro deve permanecer ativo no backend

  @US-23 @CT-83 @excecao
  Cenário: Operador consulta histórico sem cancelar registros
    Dado que existe uma colheita registrada para o talhão
    E que o talhão possui uma aplicação de hoje com carência de 7 dias
    E que estou autenticado como Operador
    Quando acesso o histórico do talhão criado
    Então o Operador deve visualizar os registros sem ações de cancelamento
