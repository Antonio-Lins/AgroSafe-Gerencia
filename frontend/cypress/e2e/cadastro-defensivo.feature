
# language: pt

@US-05 @R1 @regressao
Funcionalidade: Cadastro de defensivos

  Como Gestor do AgroSafe
  Quero cadastrar defensivos com períodos de carência válidos
  Para garantir o cálculo correto das datas de liberação

  Contexto:
    Dado que estou autenticado como Gestor

  @CT-14 @smoke
  Cenário: Cadastro de defensivo com dados válidos
    Quando acesso a listagem de defensivos
    E clico na opção "Novo defensivo"
    E preencho os dados válidos de um novo defensivo
    E confirmo o cadastro
    Então o defensivo deve ser cadastrado com sucesso
    E devo visualizar a mensagem de sucesso "Defensivo cadastrado com sucesso."
    E o formulário deve ser fechado
    E devo visualizar o defensivo criado para o teste

  @CT-15 @excecao
  Esquema do Cenário: Cadastro de defensivo com carência zero ou negativa
    Quando acesso a listagem de defensivos
    E clico na opção "Novo defensivo"
    E preencho um defensivo com carência de "<carencia>" dias
    E confirmo o cadastro
    Então devo visualizar a mensagem de validação "A carência deve ser um inteiro maior que zero"
    E o cadastro de defensivo não deve ser enviado à API
    E o formulário deve permanecer aberto

    Exemplos:
      | carencia |
      | 0        |
      | -1       |

  @CT-16 @excecao
  Cenário: Cadastro de defensivo com carência não inteira
    Quando acesso a listagem de defensivos
    E clico na opção "Novo defensivo"
    E preencho um defensivo com carência de "2.5" dias
    E confirmo o cadastro
    Então devo visualizar a mensagem de validação "A carência deve ser um inteiro maior que zero"
    E o cadastro de defensivo não deve ser enviado à API
    E o formulário deve permanecer aberto
