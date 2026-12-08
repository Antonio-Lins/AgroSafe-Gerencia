
# language: pt

@UI-03 @R2 @regressao
Funcionalidade: Registro de colheitas

  Como usuário do AgroSafe
  Quero registrar colheitas em talhões liberados
  Para manter o controle das atividades agrícolas

  Contexto:
    Dado que estou autenticado como Gestor
    E que existe um talhão cadastrado

  @US-12 @CT-66 @CT-44 @US-19 @smoke
  Esquema do Cenário: Registrar colheita em talhão livre
    Dado que estou autenticado como <perfil>
    Quando atualizo o painel de talhões
    E acesso o registro de colheita pelo atalho do talhão
    E informo a data da colheita de hoje
    E informo a quantidade de colheita "500"
    E confirmo o registro da colheita
    Então a colheita deve ser registrada com sucesso
    E o talhão deve continuar com estado livre

    Exemplos:
      | perfil   |
      | Gestor   |
      | Operador |

  @US-12 @US-14 @CT-32 @RD-01
  Cenário: Permitir colheita no dia exato da liberação
    Dado que o talhão possui uma aplicação de 7 dias atrás com carência de 7 dias
    Quando atualizo o painel de talhões
    Então o painel deve identificar o talhão como "Livre"
    E o atalho de colheita do talhão deve estar disponível
    Quando acesso o registro de colheita pelo atalho do talhão
    E informo a data da colheita de hoje
    E informo a quantidade de colheita "500"
    E confirmo o registro da colheita
    Então a colheita deve ser registrada com sucesso

  @US-13 @CT-67 @RD-01 @excecao @smoke
  Cenário: Rejeitar colheita em talhão em quarentena
    Dado que o talhão possui uma aplicação de hoje com carência de 7 dias
    E que existe outro talhão livre para acessar o formulário
    Quando acesso o formulário pelo outro talhão livre
    E seleciono o talhão em quarentena para a colheita
    Então devo visualizar o aviso de quarentena na colheita
    Quando informo a data da colheita de hoje
    E informo a quantidade de colheita "500"
    E confirmo o registro da colheita
    Então a colheita deve ser rejeitada por quarentena

  @CT-68 @excecao
  Cenário: Registrar colheita sem campos obrigatórios
    Quando atualizo o painel de talhões
    E acesso o registro de colheita pelo atalho do talhão
    E deixo os campos da colheita vazios
    E confirmo o registro da colheita
    Então devo visualizar o erro de colheita "Selecione um talhão."
    E devo visualizar o erro de colheita "A data da colheita é obrigatória."
    E devo visualizar o erro de colheita "A quantidade é obrigatória."
    E o registro de colheita não deve ser enviado à API

  @US-12 @excecao
  Esquema do Cenário: Rejeitar quantidade de colheita inválida
    Quando atualizo o painel de talhões
    E acesso o registro de colheita pelo atalho do talhão
    E informo a data da colheita de hoje
    E informo a quantidade de colheita "<quantidade>"
    E confirmo o registro da colheita
    Então devo visualizar o erro de colheita "A quantidade deve ser maior que zero."
    E o registro de colheita não deve ser enviado à API

    Exemplos:
      | quantidade |
      | 0          |
      | -10        |

  @RD-08 @excecao
  Cenário: Falha de conexão preserva os dados da colheita
    Quando atualizo o painel de talhões
    E acesso o registro de colheita pelo atalho do talhão
    E informo a data da colheita de hoje
    E informo a quantidade de colheita "500"
    E ocorre uma falha de conexão ao registrar a colheita
    E confirmo o registro da colheita
    Então devo visualizar a mensagem de falha de conexão da colheita
    E os dados preenchidos da colheita devem ser preservados
