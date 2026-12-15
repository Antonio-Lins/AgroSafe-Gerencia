# AgroSafe — Sprint Planning 5

**Release:** 3 (Sprints 4 e 5)  
**Planning:** 15/12/2026  
**Período de trabalho adotado neste planejamento:** 15/12/2026 a 23/12/2026  
**Stack:** Spring Boot, PostgreSQL e React  
**Versão:** final do planejamento, com escopo, atribuições e critérios definidos.

## 1. Equipe e responsabilidades

| Integrante | Papel na Release 3 | Responsabilidade na Sprint 5 |
|---|---|---|
| Antonio Lins | PO + DevOps | Escopo, prioridade, aceite, cadastro de usuários, CI, homologação, tag/release e documentação da API |
| Joaquim Laureano | Scrum Master | Cerimônias, impedimentos, métricas, edição e listagem de usuários, acompanhamento dos riscos |
| João Gabriel | QA | Desativação de usuários, plano de testes, revisão cruzada, métricas, regressão, evidências e relatório de qualidade |

Todos desenvolvem e testam. Nenhum autor aprova seu próprio PR. Os papéis permanecem inalterados nesta sprint e a rotação ocorre na Release 4.

## 2. Contexto, objetivo e escopo

A Sprint 4 teve período registrado de 01 a 10/12/2026. A Review e a Retrospective serão realizadas em 15/12, junto à Planning 5. O board apresenta 37 SP concluídos, correspondentes ao histórico (SCRUM-65/66/67) e à rastreabilidade (SCRUM-80 a 84). A regressão desenvolvida durante S4 contempla 63 cenários E2E, incluindo 20 smoke, conforme o histórico de execução informado. O aceite formal, a DoD e a situação da CI na main são verificados nas cerimônias; resultados não são presumidos neste plano.

**Sprint Goal:** disponibilizar a gestão de usuários e perfis de acesso pela interface web, preservando a autoria e a integridade dos registros históricos após a retirada de acesso, e consolidar a Release 3 mediante validação dos drivers, regressão integrada, homologação e documentação.

O escopo inclui o EP09 — Gestão de usuários, como evolução do MVP original. A proposta do projeto será atualizada pelo PO para registrar essa ampliação. A US-31 passa definitivamente de remoção física para desativação lógica. A aplicação web responsiva é o canal de acesso móvel do AgroSafe; o app móvel nativo fica fora do escopo do projeto. Não haverá novas USs nesta sprint além das quatro existentes.

## 3. Sprint Backlog

### 3.1 User Stories

Todos os itens pertencem ao EP09 — Gestão de usuários, Sprint 5, Release 3. As prioridades abaixo são as adotadas para execução da sprint.

| Ticket | História | SP | Prioridade | Responsável |
|---|---|---:|---|---|
| SCRUM-14 | US-29 — Cadastrar usuário | 5 | Alta | Antonio |
| SCRUM-15 | US-30 — Editar usuário | 3 | Média | Joaquim |
| SCRUM-16 | US-31 — Desativar usuários | 5 | Alta | João |
| SCRUM-17 | US-32 — Listar usuários | 3 | Alta | Joaquim |
| | **Total** | **16** | | |

| Integrante | SP funcionais | Trabalho adicional sem SP de US |
|---|---:|---|
| Antonio | 5 | Segurança, CI, API, homologação e release |
| Joaquim | 6 | Cerimônias, métricas, impedimentos e relatório de processo |
| João | 5 | QA, desativação, testes dos drivers e relatório de qualidade |

Os 16 SP reservam capacidade para o encerramento da Release 3; não constituem meta de velocity. Drivers e tarefas de qualidade não somam Story Points. A ordem funcional será cadastro e listagem, edição, desativação e validação integrada. A execução será paralela com contratos compartilhados.

### 3.2 Drivers de qualidade

Drivers D e riscos RD são registros distintos. O encaminhamento abaixo estabelece o escopo de qualidade da Sprint 5; a marcação de conclusão no Jira depende da comprovação dos critérios, não apenas da existência de testes.

| Ticket | Driver | Evidência S4 | Encaminhamento | Responsável |
|---|---|---|---|---|
| SCRUM-29 | D1 — Bloqueio de colheita em quarentena | Testes de backend e E2E | Encerrar na Review S4 mediante evidência; manter regressão S5 | João (QA) |
| SCRUM-30 | D2 — Cálculo correto da data de liberação | Cálculo, maior carência, recálculo, datas-limite e fuso | Encerrar na Review S4 mediante comprovação Q-07 aplicável 6/6; manter regressão S5 | João |
| SCRUM-31 | D3 — Consistência entre aplicação e talhão | Rollback PostgreSQL | S5: testar concorrência e consistência transacional | Antonio, validação João |
| SCRUM-32 | D4 — Imutabilidade de aplicações e colheitas | Testes negativos PUT/DELETE e integridade | Encerrar na Review S4 mediante evidência Q-11; manter regressão S5 | Antonio |
| SCRUM-33 | D5 — Cancelamento justificado | Motivo, autor, horário e histórico testados | Encerrar na Review S4 mediante evidência completa; manter regressão S5 | João |
| SCRUM-34 | D6 — Preservação do histórico | Carência congelada, exclusões bloqueadas e lotes preservados | S5: preservar autoria após edição e desativação de usuários | Joaquim, implementação US-31 por João |
| SCRUM-35 | D7 — Uso em celular | Menu responsivo e telas web | S5: checklist a 360 px e correções | Antonio, validação João |
| SCRUM-36 | D8 — Estado do talhão visível de imediato | Texto, ícone e cor | S5: validar compreensão, data de liberação e bloqueio | João |
| SCRUM-37 | D9 — Poucos passos para registrar | Fluxos E2E e tratamento de rede | S5: medir tarefas de aplicação e colheita e eliminar fricções | Joaquim, validação João |

D3, D6, D7, D8 e D9 compõem o Sprint Backlog de qualidade. D1, D2, D4 e D5 serão avaliados para encerramento na Review S4; eventual evidência faltante será executada como parte da tarefa de regressão integrada S5, sem duplicação de tickets. Todos os drivers continuam sujeitos à regressão. Nenhum resultado é marcado como aprovado antecipadamente.

## 4. Critérios de aceite e refinamento das histórias

Os quatro tickets existentes serão atualizados com os critérios abaixo, consolidados a partir do backlog original (p. 20–23) e das regras de segurança e preservação definidas neste planejamento. Todos pertencem ao EP09, Sprint 5 e Release 3.

### SCRUM-14 — US-29: Cadastrar usuário (5 SP)

Como Gestor, quero cadastrar usuários com seu perfil, para dar acesso ao sistema à equipe da fazenda.

```gherkin
Cenário: Cadastrar usuário com sucesso
  Dado que estou logado como Gestor na tela de cadastro de usuários
  Quando informo nome, e-mail, senha e perfil Operador e confirmo
  Então o usuário é salvo com a senha armazenada em hash
  E aparece na listagem de usuários

Cenário: Campos obrigatórios vazios
  Dado que estou na tela de cadastro de usuários
  Quando deixo nome, e-mail, senha ou perfil vazio e confirmo
  Então o usuário não é salvo
  E o sistema indica os campos obrigatórios

Cenário: E-mail já existente
  Dado que já existe um usuário com o e-mail joao@fazenda.com
  Quando tento cadastrar outro usuário com o mesmo e-mail
  Então o usuário não é salvo
  E o sistema informa que o e-mail já está em uso

Cenário: Operador tenta cadastrar usuário
  Dado que estou logado como Operador
  Quando tento acessar o cadastro ou seu endpoint
  Então o acesso é negado
```

**Regras de implementação:** somente Gestores ativos podem cadastrar Gestores e Operadores. O novo usuário nasce ativo; e-mail normalizado com unicidade sem distinção de maiúsculas/minúsculas e restrição no banco. Senha de 8 a 72 bytes UTF-8, armazenada com BCrypt; nunca retornar senha ou hash em DTOs nem registrá-los em logs. Validar nome, e-mail e perfil no servidor.

```gherkin
Cenário: Cadastrar um Gestor e autenticar
  Dado que estou autenticado como Gestor ativo
  Quando cadastro outro Gestor com dados válidos
  Então o novo usuário nasce ativo e consegue entrar com perfil Gestor

Cenário: E-mail duplicado com diferença de maiúsculas
  Dado que existe um usuário com e-mail joao@fazenda.com
  Quando tento cadastrar JOAO@FAZENDA.COM
  Então o cadastro é recusado

Cenário: Dados inválidos
  Dado que estou autenticado como Gestor
  Quando envio e-mail inválido, senha fora dos limites ou perfil inexistente
  Então o cadastro é recusado com mensagem de validação

Cenário: Cadastro sem autenticação
  Dado que não estou autenticado
  Quando solicito cadastro pela API
  Então recebo HTTP 401 e nenhum usuário é criado
```

### SCRUM-15 — US-30: Editar usuário (3 SP)

Como Gestor, quero editar os dados e o perfil de um usuário, para manter o acesso atualizado.

```gherkin
Cenário: Editar usuário com sucesso
  Dado que estou logado como Gestor e existe um usuário cadastrado
  Quando altero o nome ou o perfil e confirmo
  Então a alteração é salva
  E a listagem exibe os novos dados

Cenário: Campo obrigatório vazio
  Dado que estou editando um usuário
  Quando apago um campo obrigatório e confirmo
  Então a alteração não é salva
  E o sistema indica o campo que precisa ser preenchido

Cenário: E-mail já existente
  Dado que existem dois usuários com e-mails diferentes
  Quando tento alterar o e-mail de um deles para o do outro
  Então a alteração não é salva
  E o sistema informa que o e-mail já está em uso

Cenário: Operador tenta editar usuário
  Dado que estou logado como Operador
  Quando tento acessar a edição ou seu endpoint
  Então o acesso é negado
```

**Regras de implementação:** edição de nome, e-mail e perfil de usuários ativos; senha e estado ativo/inativo não são editáveis por esta US. O Gestor não pode alterar o próprio perfil. A operação preserva ID e relacionamentos; o histórico exibe o nome atual do autor vinculado, sem criar snapshots retroativos. Mudanças de e-mail ou perfil invalidam sessões anteriores; o usuário deve autenticar novamente. Usuários inativos permanecem consultáveis, sem edição ou reativação nesta sprint. Não expor senha/hash.

```gherkin
Cenário: Alterar e-mail ou perfil
  Dado que um usuário ativo possui uma sessão autenticada
  Quando outro Gestor modifica seu e-mail ou perfil
  Então a sessão anterior perde acesso às rotas protegidas
  E um novo login utiliza os dados e permissões atualizados

Cenário: Preservar autoria após edição
  Dado que um usuário possui registros históricos
  Quando seu nome é alterado
  Então seu ID e as referências de autoria são preservados
  E o histórico apresenta seu nome atualizado

Cenário: Impedir alteração do próprio perfil
  Dado que estou autenticado como Gestor
  Quando tento alterar meu próprio perfil para Operador
  Então a operação é recusada

Cenário: Editar usuário inativo ou inexistente
  Dado que estou autenticado como Gestor
  Quando tento editar um usuário inativo
  Então recebo HTTP 409 e os dados permanecem inalterados
  Quando tento editar um identificador inexistente
  Então recebo HTTP 404

Cenário: Editar sem autenticação
  Dado que não estou autenticado
  Quando tento editar um usuário pela API
  Então recebo HTTP 401
```

### SCRUM-16 — US-31: Desativar usuários (5 SP)

A remoção física foi substituída definitivamente pela desativação lógica, alternativa prevista no backlog original. A SCRUM-16 mantém sua identidade, estimativa e vínculo com D6.

**História:** Como Gestor, quero desativar usuários que não precisam mais de acesso, para impedir novos acessos sem perder a autoria e o histórico de suas operações.

```gherkin
Cenário: Desativar usuário ativo
  Dado que estou logado como Gestor e existe outro usuário ativo
  Quando solicito e confirmo sua desativação
  Então seu acesso é desabilitado
  E ele permanece identificado como Inativo na listagem

Cenário: Desativar usuário com registros históricos
  Dado que o usuário possui aplicações, colheitas ou cancelamentos associados
  Quando o Gestor desativa esse usuário
  Então os registros, lotes e referências de autoria permanecem preservados
  E o histórico continua consultável

Cenário: Usuário inativo tenta entrar
  Dado que um usuário foi desativado
  Quando informa credenciais válidas
  Então a autenticação é recusada

Cenário: Sessão anterior à desativação
  Dado que um usuário possui sessão autenticada
  Quando seu acesso é desativado por outro Gestor
  Então suas próximas requisições protegidas são recusadas

Cenário: Impedir desativação do próprio usuário ou do último Gestor ativo
  Dado que estou logado como Gestor
  Quando tento desativar meu próprio acesso ou deixar o sistema sem Gestor ativo
  Então a operação é recusada
  E nenhum acesso é alterado

Cenário: Operador ou usuário sem login tenta desativar
  Dado que sou Operador ou não estou autenticado
  Quando tento desativar um usuário pela API
  Então a operação é recusada
  E o usuário alvo permanece inalterado
```

**Regras de implementação:** migration com coluna `ativo` obrigatória e valor inicial verdadeiro para usuários existentes; desativação lógica sem DELETE físico, sem cascata e sem alteração dos IDs. O backend verifica a situação e a versão da autenticação em cada requisição protegida. Desativação invalida a sessão anterior; login de inativo é recusado. O e-mail do usuário inativo continua reservado. A desativação do próprio Gestor é proibida; alterações administrativas que afetem a quantidade de Gestores ativos serão serializadas em transação para impedir que operações concorrentes deixem o sistema sem Gestor. Reativação, exclusão definitiva e redefinição de senha estão fora do escopo. A segunda tentativa de desativação de um usuário já inativo retorna sucesso sem alterar registros.

```gherkin
Cenário: Desativar usuário inexistente
  Dado que estou autenticado como Gestor
  Quando solicito a desativação de um identificador inexistente
  Então recebo HTTP 404

Cenário: Repetir desativação
  Dado que um usuário já está inativo
  Quando outro Gestor solicita novamente a desativação
  Então o usuário permanece inativo sem mudanças no histórico

Cenário: Preservar ao menos um Gestor em operações concorrentes
  Dado que existem dois Gestores ativos
  Quando ambos tentam desativar simultaneamente o outro Gestor
  Então pelo menos um Gestor permanece ativo
  E a operação que violaria essa regra é recusada
```

### SCRUM-17 — US-32: Listar usuários (3 SP)

Como Gestor, quero visualizar a lista de usuários, para consultar quem tem acesso e com qual perfil.

```gherkin
Cenário: Listar usuários
  Dado que estou logado como Gestor e existem usuários cadastrados
  Quando acesso a listagem de usuários
  Então vejo nome, e-mail e perfil de cada usuário
  E a senha não é exibida

Cenário: Listagem com apenas o meu usuário
  Dado que estou logado como Gestor e não há outros usuários
  Quando acesso a listagem
  Então vejo apenas o meu usuário
  E a opção de cadastrar um novo

Cenário: Acesso sem login ou como Operador
  Dado que não estou autenticado ou estou logado como Operador
  Quando tento acessar a listagem de usuários
  Então sou redirecionado para login ou o acesso é negado
```

**Regras de implementação:** listar usuários ativos e inativos, com nome, e-mail, perfil e situação, ordenados por nome e ID; apresentar ações de edição e desativação somente quando permitidas. Não exibir senha/hash na API ou na interface. Exibir carregamento, mensagem de erro e opção de tentar novamente. Filtros e paginação não fazem parte do escopo desta sprint.

```gherkin
Cenário: Listar usuários inativos
  Dado que existe um usuário desativado
  Quando o Gestor acessa a listagem
  Então o usuário aparece com situação Inativo
  E não há ação para reativá-lo ou excluí-lo

Cenário: Falha de comunicação
  Dado que estou na tela de usuários
  Quando a consulta à API falha
  Então vejo uma mensagem de erro e posso tentar novamente
```

## 5. Contratos e sequência de execução

### 5.1 Contratos compartilhados

| Operação | Endpoint | Responsável | Resultado |
|---|---|---|---|
| Cadastrar | POST `/usuarios` | Antonio | 201 |
| Listar | GET `/usuarios` | Joaquim | 200 |
| Consultar para edição | GET `/usuarios/{id}` | Joaquim | 200 |
| Editar | PUT `/usuarios/{id}` | Joaquim | 200 |
| Desativar | PATCH `/usuarios/{id}/desativacao` | João | 200 |

Rotas administrativas exigem Gestor ativo no servidor. Sem autenticação: 401; perfil sem permissão: 403; identificador inexistente: 404; entrada inválida: 400; conflito de e-mail, usuário inativo para edição ou violação da regra do Gestor: 409. O DTO público contém `id`, `nome`, `email`, `perfil` e `ativo`, nunca senha/hash. O cadastro recebe senha; edição não recebe senha nem estado. A interface utiliza `/gestao/usuarios` para evitar sobreposição com a API `/usuarios`.

Antonio implementará a base compartilhada: migration Flyway seguinte à última existente na main, campos `ativo` (true para registros existentes) e versão de autenticação (inicial zero), normalização/unicidade de e-mail, verificação de estado e versão em requisições protegidas, e login compatível. A versão é incrementada em alterações de e-mail/perfil e desativação. Sessões anteriores são recusadas quando a versão persistida diverge; os serviços de edição e desativação reutilizam esse mecanismo. Operações que alteram acesso de Gestores utilizam um bloqueio transacional comum; o usuário executor é revalidado dentro da transação. João valida a preservação e concorrência; Joaquim utiliza o contrato compartilhado. A migration será única para o modelo de usuário, evitando alterações concorrentes no esquema.

### 5.2 Cronograma de trabalho

| Período | Entrega |
|---|---|
| 15/12 | Review/Retrospective S4, conclusão da sprint anterior, Planning S5, configuração Jira, contratos e plano de testes |
| 16–18/12 | Base de usuários e segurança; desenvolvimento paralelo de cadastro, listagem, edição e desativação; testes por US |
| 21–22/12 | Integração incremental, regressão Java/PostgreSQL/Vitest/Cypress, validação dos drivers e homologação |
| 23/12 | Review/Retrospective S5, aceite, DoD, relatórios, tag/release e encerramento R3 |

Cada entrega será integrada por PR vinculado ao Jira, revisado por outro integrante e com CI verde. A equipe demonstrará o fluxo cadastrar → listar → editar → autenticar → desativar → consultar o histórico preservado. O QA verificará os critérios por US e executará regressão completa no incremento integrado. O PO registra o aceite com evidências e o SM registra impedimentos e acompanha o board.

## 6. Tarefas técnicas e de qualidade

Registrar estas atividades como tarefas no Jira, reutilizando tickets equivalentes, sem duplicação e sem Story Points de US. Sprint 5, Release 3, prioridade alta.

| Tarefa | Responsável | Critério de conclusão |
|---|---|---|
| Consolidar segurança e ambiente de homologação R3 | Antonio | CI da main verde; sessão/perfis, variáveis sem segredos, migrations PostgreSQL e refresh das páginas verificados no ambiente de entrega; execução documentada |
| Validar drivers e regressão integrada R3 | João | Plano de Teste S5, matriz de aceite, resultados reais, regressão Java/H2/PostgreSQL, Vitest e Cypress completo/smoke, evidências e bugs no Jira |
| Validar usabilidade em campo | João, com Joaquim | Checklist a 360 px, tarefas de aplicação/colheita/estado, avaliação com 3–5 pessoas, nota Q-15 e correções; registrar resultados e limitações reais |
| Consolidar documentação e métricas R3 | Joaquim, com todos | Release notes, relatório de qualidade, relatório de processo, relatório CI, riscos, DoD, documentação no Drive e transição de papéis |

A separação entre rotas SPA e API será validada na homologação e corrigida caso haja defeito. Não será realizada refatoração geral de prefixos nesta sprint. O teste de concorrência de aplicação/colheita integra D3; defeitos encontrados serão registrados e corrigidos de acordo com sua severidade e a DoD.

## 7. Plano de qualidade e evidências

| Métrica | Meta original relevante | Ação S5 |
|---|---|---|
| Q-01 | ≥70% linhas na camada service (mínimo 60%) | JaCoCo real; distinguir linhas, instruções e branches |
| Q-02 | 0 bugs críticos/altos abertos no fechamento da release | Triagem e correção antes do fechamento conforme DoD |
| Q-03/Q-04 | 100% cenários aceitos (mínimo 95% Q-03); 100% Gherkin nas USs prontas | Matriz de cenários, evidências e DoR |
| Q-05/Q-06 | 100% PRs revisados; ≥90% CI verde na main (mínimo 80%) | Contabilizar PRs e execuções reais; investigar falhas |
| Q-07/Q-08 | R3: 6/6 casos críticos aplicáveis; 5/6 passos ponta a ponta | Mapear cenários e resultados; não inferir pelo total de testes |
| Q-09/Q-10 | 100% regras com teste direto API (mínimo 90% Q-09); 100% rotas com autorização testada | Testar inclusive novas rotas de usuários |
| Q-11 | 0 endpoints PUT/DELETE de aplicações/colheitas; 100% tentativas negadas | Regressão da imutabilidade |
| Q-12/Q-13 | 100% rastro completo; 3/3 preservação ao fim da R4 | Medir na Sprint 5; incluir autoria após desativação como evidência complementar |
| Q-14/Q-15 | 100% telas aprovadas em 360 px; nota média ≥4 (mínimo 3,5) | Checklist e teste de usabilidade com 3–5 pessoas |

Riscos prioritários: RD-06 (histórico e usuários), RD-02 (concorrência residual), RD-07 (evidências responsivas), RD-09 (compreensão em campo). Manter RD-01/03/04/05/08 em regressão. Atualizar planilha de riscos sem alterar retroativamente níveis ou responsáveis. Registrar o bug do recarregamento com ID real do Jira e status final após merge; validar no ambiente de homologação. Risco adicional: usuário desativado continuar com sessão válida ou último Gestor perder acesso; tratamento por validação backend, testes e política de sessão. Registrar e avaliar na planilha oficial com evidências e responsáveis; não atribuir pontuações sem avaliação.

## 8. Definition of Ready e Definition of Done

- DoR por US: história no padrão, sucesso/exceção em Gherkin, estimativa, prioridade, dependências e contratos esclarecidos, responsável, Sprint 5 e Release 3. Mover para Pronto para sprint após conferência.
- DoD por US: critérios aceitos, testes novos/atualizados, segurança, frontend integrado quando aplicável, PR vinculado e revisado, CI verde, documentação e evidências. Aplicar template oficial do projeto.
- DoD de Sprint: meta, aceite/rejeição das USs, incremento demonstrado, pendências devolvidas ao backlog, CI na main, bugs com evidências/severidade, regressão, métricas, riscos, retrospectiva e documentação. QA verifica item a item, PO aceita, SM mantém o acordo.
- DoD de Release: verificar a aba oficial Release 3 (Sim/Não/N/A com evidência; Não exige plano), sem declarar antecipadamente concluída.

## 9. Fechamento da Release 3

| Entrega | Responsável principal |
|---|---|
| Versão demonstrada, aceite, release notes e backlog repriorizado | Antonio (PO) |
| Homologação e demonstração, tag/release GitHub, README, API atualizada, relatório de pipeline | Antonio (DevOps) |
| Regressão, relatório de qualidade da release (métricas/bugs), segurança básica, planos de teste e qualidade no Drive | João (QA) |
| Velocity/burndown/impedimentos, retrospectiva de release, riscos, avaliação entre pares, DoD/documentos no Drive, papéis R4 e passagem de bastão | Joaquim (SM) |

Usar `docs/releases/` para os relatórios de release, conforme DoD. Guardar esta Planning em `docs/`. Reconfirmar a CI da main, não apenas a do PR. Não aplicar antecipadamente os critérios exclusivos de Release 4, mas preparar sua documentação.

## 10. Escopo final do projeto e Release 4

A conclusão das quatro USs de gestão de usuários encerra o escopo funcional planejado da versão web, desde que os critérios de aceite sejam atendidos e as entregas anteriores permaneçam integradas. O MVP original não exigia gestão de usuários; sua inclusão é uma evolução do produto.

O aplicativo móvel nativo opcional do PDF (EP10 original, US-33 a US-35 originais) não será implementado. O EP10 no Jira já corresponde à rastreabilidade; seus números não serão reutilizados. A interface web responsiva cobre o uso em celular. Não serão criadas histórias de app nativo nem funcionalidades artificiais para preencher a próxima release.

A Release 4 (Sprint 6) permanece no calendário do projeto e terá foco em estabilização final: correção de defeitos residuais, testes finais de segurança, integridade, usabilidade, regressão, homologação, documentação de instalação e uso, métricas finais, entrega e verificação da DoD de Release 4. O backlog de qualidade será composto pelos resultados reais da Release 3, sem comprometer novos épicos funcionais. A Sprint 7 mencionada como reserva no PDF original não integra o calendário de sete sprints (0 a 6) adotado pela equipe.

## 11. Checklist de execução e encerramento

- [ ] Realizar Review/Retrospective S4, registrar aceite, métricas, riscos e DoD; concluir Sprint 4 no Jira.
- [ ] Configurar Sprint 5 com as quatro USs, cinco drivers, tarefas técnicas, responsáveis, prioridades e Release 3.
- [ ] Atualizar SCRUM-16 para desativação; atualizar a proposta do projeto para incluir EP09 e registrar o app nativo fora de escopo.
- [ ] Conferir DoR, critérios em Gherkin, estimativas, campos Sprint/Release e mover USs para Pronto para sprint.
- [ ] Apresentar Sprint Goal, papéis e DoD de Sprint/Release; iniciar Sprint 5.
- [ ] Desenvolver, testar e integrar as USs por PR revisado com CI verde.
- [ ] Executar Plano de Teste S5, validar drivers e reunir evidências de regressão, usabilidade e segurança.
- [ ] Atualizar Jira, plano de qualidade, registro de riscos, documentação e métricas.
- [ ] Realizar Review e Retrospective S5, verificar DoD por US e DoD da Release 3.
- [ ] Publicar versão homologada, release notes, relatórios e tag/release; realizar passagem de bastão para R4.

## 12. Referências

- `AgroSafe Backlog completo, épicos e USs (US-09 a US-35).pdf`, p. 1–2 e 20–23: escopo, estimativas e critérios originais do EP09; app opcional nas páginas 23–26.
- `AgroSafe-Proposta-de-projeto.docx (2).pdf`, v1.0: MVP web, layout utilizável em celular e app opcional.
- `AgroSafe_Planning_Sprint_4_Release_3.md`: papéis R3, 37 SP, equivalências Jira/PDF e fechamento da release.
- Capturas do Jira de 29/11 e 14/12: tickets de gestão de usuários, drivers e situação da Sprint 4.
- `Plano_de_Qualidade (2).xlsx`, `AgroSafe_Definition_of_Done_Sprint_Release.xlsx`, `AgroSafe_Acompanhamento_Riscos_Sprint4.xlsx`: metas, critérios de encerramento e riscos.

**Nota de registro:** o período de 15 a 23/12 foi adotado como calendário interno deste plano, pois não consta uma data oficial da Sprint 5 nas fontes consultadas. O documento define o trabalho, mas não comprova que o Jira foi atualizado, que as cerimônias ocorreram ou que os critérios de qualidade foram executados. Os checklists registram atividades a realizar, não decisões de escopo pendentes.
