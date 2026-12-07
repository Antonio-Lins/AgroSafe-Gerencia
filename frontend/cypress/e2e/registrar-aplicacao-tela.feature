
# language: pt

@UI-02 @R2 @regressao
Funcionalidade: Registro de aplicações de defensivos

  Como usuário do AgroSafe
  Quero registrar aplicações de defensivos nos talhões
  Para controlar os períodos de carência e evitar colheitas indevidas

  Contexto:
    Dado que estou autenticado como Gestor
    E que existe um talhão cadastrado
    E que existe um defensivo com carência de 7 dias

  @US-09 @CT-63 @D2 @smoke
  Esquema do Cenário: Registrar aplicação com sucesso
    Dado que estou autenticado como <perfil>
    Quando acesso a tela de registro de aplicação
    E seleciono o talhão criado para o teste
    E seleciono o defensivo criado para o teste
    E informo a data da aplicação de hoje
    E confirmo o registro da aplicação
    Então a aplicação deve ser registrada com sucesso
    E a liberação da aplicação deve corresponder à data mais 7 dias
    E a liberação do talhão deve corresponder à data mais 7 dias
    E o talhão deve estar em quarentena

    Exemplos:
      | perfil   |
      | Gestor   |
      | Operador |

  @US-09 @CT-63 @D2
  Cenário: Registrar aplicação com data retroativa
    Quando acesso a tela de registro de aplicação
    E seleciono o talhão criado para o teste
    E seleciono o defensivo criado para o teste
    E informo uma data de aplicação de 3 dias atrás
    E confirmo o registro da aplicação
    Então a aplicação deve ser registrada com sucesso
    E a liberação da aplicação deve corresponder à data mais 7 dias
    E a liberação do talhão deve corresponder à data mais 7 dias
    E o talhão deve estar em quarentena

  @US-10 @D2 @D3
  Cenário: Nova aplicação com menor liberação mantém a maior data
    Dado que o talhão possui uma aplicação de hoje com carência de 30 dias
    Quando acesso a tela de registro de aplicação
    E seleciono o talhão criado para o teste
    E seleciono o defensivo criado para o teste
    E informo a data da aplicação de hoje
    E confirmo o registro da aplicação
    Então a aplicação deve ser registrada com sucesso
    E a liberação da aplicação deve corresponder à data mais 7 dias
    E a liberação do talhão deve corresponder à data mais 30 dias
    E o talhão deve estar em quarentena

  @US-10 @D2 @D3
  Cenário: Nova aplicação com maior liberação atualiza o talhão
    Dado que o talhão possui uma aplicação de hoje com carência de 3 dias
    Quando acesso a tela de registro de aplicação
    E seleciono o talhão criado para o teste
    E seleciono o defensivo criado para o teste
    E informo a data da aplicação de hoje
    E confirmo o registro da aplicação
    Então a aplicação deve ser registrada com sucesso
    E a liberação da aplicação deve corresponder à data mais 7 dias
    E a liberação do talhão deve corresponder à data mais 7 dias
    E o talhão deve estar em quarentena

  @US-11 @CT-65 @excecao
  Cenário: Rejeitar aplicação com data futura
    Quando acesso a tela de registro de aplicação
    E seleciono o talhão criado para o teste
    E seleciono o defensivo criado para o teste
    E informo uma data de aplicação futura
    E confirmo o registro da aplicação
    Então devo visualizar o erro de aplicação "A data da aplicação não pode ser futura"
    E o registro de aplicação não deve ser enviado à API
    E o talhão deve permanecer livre

  @CT-64 @excecao
  Cenário: Registro de aplicação sem campos obrigatórios
    Quando acesso a tela de registro de aplicação
    E deixo os campos da aplicação vazios
    E confirmo o registro da aplicação
    Então devo visualizar o erro de aplicação "Selecione um talhão"
    E devo visualizar o erro de aplicação "Selecione um defensivo"
    E devo visualizar o erro de aplicação "Informe a data da aplicação"
    E o registro de aplicação não deve ser enviado à API
    E o talhão deve permanecer livre

  @RD-08 @excecao
  Cenário: Falha de conexão preserva os dados da aplicação
    Quando acesso a tela de registro de aplicação
    E seleciono o talhão criado para o teste
    E seleciono o defensivo criado para o teste
    E informo a data da aplicação de hoje
    E ocorre uma falha de conexão ao registrar a aplicação
    E confirmo o registro da aplicação
    Então devo visualizar a mensagem de falha de conexão da aplicação
    E os dados preenchidos da aplicação devem ser preservados
    E o talhão deve permanecer livre
