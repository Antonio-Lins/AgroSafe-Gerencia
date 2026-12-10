# language: pt

@R3 @bug @regressao
Funcionalidade: Recarregamento das páginas do AgroSafe
  Como usuário autenticado
  Quero recarregar as páginas do sistema
  Para continuar utilizando a interface sem receber respostas JSON ou erros do servidor

  Contexto:
    Dado que existe um Gestor autenticado para os testes de lotes

  @smoke
  Cenário: Recarregar a listagem de talhões
    Dado que existe um talhão sem lotes
    Quando acesso a página de rota "/talhoes"
    E recarrego a página atual do AgroSafe
    Então a página deve continuar exibindo o título "Talhões"
    E o talhão de teste deve continuar disponível na listagem
    E a sessão do Gestor deve permanecer ativa

  @smoke
  Cenário: Recarregar a listagem de defensivos
    Quando acesso a página de rota "/defensivos"
    E recarrego a página atual do AgroSafe
    Então a página deve continuar exibindo o título "Defensivos"
    E a sessão do Gestor deve permanecer ativa

  Cenário: Recarregar o formulário de aplicação
    Quando acesso a página de rota "/aplicacoes/nova"
    E recarrego a página atual do AgroSafe
    Então a página deve continuar exibindo o título "Registrar aplicação"
    E os campos do formulário de aplicação devem continuar disponíveis
    E a sessão do Gestor deve permanecer ativa

  Cenário: Recarregar o formulário de colheita
    Dado que existe um talhão sem lotes
    Quando acesso a página de rota "/colheitas/nova"
    E recarrego a página atual do AgroSafe
    Então a página deve continuar exibindo o título "Registrar colheita"
    E os campos do formulário de colheita devem continuar disponíveis
    E a sessão do Gestor deve permanecer ativa

  Cenário: Recarregar o histórico de um talhão
    Dado que existe um talhão com três lotes de colheitas
    Quando acesso o histórico do talhão para cancelar uma colheita
    E recarrego a página atual do AgroSafe
    Então o histórico do talhão deve continuar disponível
    E a sessão do Gestor deve permanecer ativa

  Cenário: Recarregar as páginas de rastreabilidade
    Dado que existe um talhão com três lotes de colheitas
    Quando acesso a listagem de lotes do talhão de teste
    E recarrego a página atual do AgroSafe
    Então os três lotes devem aparecer com seus dados e situação
    Quando acesso os detalhes do lote mais recente
    E recarrego a página atual do AgroSafe
    Então os detalhes do lote devem continuar disponíveis
    E a sessão do Gestor deve permanecer ativa