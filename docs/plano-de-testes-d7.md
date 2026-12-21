# Plano de Testes — D7: Uso em celular

## 1. Identificação

- **Task:** SCRUM-35
- **Requisito:** D7 — Uso em celular
- **Categoria:** Usabilidade
- **Origem:** RNF02 — Perfil Operador de campo
- **Histórias relacionadas:** US-09, US-12 e US-15.
- **Data da execução:** 20/12/2026.

## 2. Objetivo

Validar a responsividade e a usabilidade das telas de aplicação, colheita e painel do AgroSafe em dispositivos móveis com largura de 360 px, garantindo a ausência de rolagem horizontal e a utilização adequada dos controles.

## 3. Ambiente de teste

- Sistema operacional: Pop!_OS.
- Navegador: Google Chrome.
- Ferramenta: Chrome DevTools — modo responsivo.
- Resolução: 360 × 800 px.
- Backend: Spring Boot.
- Frontend: React.
- Banco de dados: PostgreSQL.
- Perfil utilizado: Operador.
- Dados de teste: talhões e defensivos fictícios cadastrados previamente pelo Gestor.

## 4. Critérios de aceitação

- Ausência de rolagem horizontal.
- Campos de formulário acessíveis.
- Controles adequados para interação por toque.
- Textos legíveis e sem sobreposição.
- Navegação funcional.
- Funcionamento dos fluxos de aplicação e colheita.
- Compatibilidade das três telas obrigatórias com largura de 360 px.

## 5. Procedimento de teste

1. Iniciar o banco de dados, o backend e o frontend.
2. Acessar o sistema com o perfil Gestor.
3. Cadastrar dados fictícios de talhões e defensivos.
4. Acessar o sistema com o perfil Operador.
5. Abrir o Chrome DevTools.
6. Ativar o modo responsivo.
7. Configurar a resolução para 360 × 800 px.
8. Acessar as telas de painel, aplicação e colheita.
9. Verificar a disposição dos elementos e a utilização dos controles.
10. Executar os fluxos de registro.
11. Verificar a largura da viewport e do documento pelo Console.
12. Registrar as evidências dos testes.

## 6. Cenários de teste

### CT-D7-01 — Registro de aplicação

Verificar a disposição dos campos de talhão, defensivo e data da aplicação, além dos botões de registro e retorno ao painel.

**Resultado:** layout adequado à largura de 360 px, sem excesso de largura no documento.

**Evidências:**

- [Formulário de aplicação](sprints/evidencias/d7/03-aplicacao-360px.png)
- [Registro de aplicação](sprints/evidencias/d7/04-aplicacao-sucesso-360px.png)
- [Validação técnica da largura](sprints/evidencias/d7/08-validacao-aplicacao-360px.png)

### CT-D7-02 — Registro de colheita

Verificar a disposição dos campos de talhão, data e quantidade, além dos botões de registro e retorno ao painel.

**Resultado:** layout adequado à largura de 360 px, sem excesso de largura no documento. Registro de colheita realizado com sucesso.

**Evidências:**

- [Formulário de colheita](sprints/evidencias/d7/05-colheita-360px.png)
- [Colheita registrada com sucesso](sprints/evidencias/d7/06-colheita-sucesso-360px.png)
- [Validação técnica da largura](sprints/evidencias/d7/07-validacao-colheita-360px.png)

### CT-D7-03 — Painel inicial

Verificar a organização dos cartões dos talhões, a apresentação das informações, os estados de quarentena e os controles disponíveis.

**Resultado:** cartões organizados verticalmente, informações legíveis e ausência de excesso de largura no documento.

**Evidências:**

- [Painel inicial](sprints/evidencias/d7/01-painel-360px.png)
- [Validação técnica da largura](sprints/evidencias/d7/09-validacao-painel-360px.png)

### CT-D7-04 — Navegação

Verificar a abertura do menu responsivo e o acesso às funcionalidades disponíveis para o Operador.

**Resultado:** menu responsivo apresentado adequadamente, sem sobreposição visual identificada.

**Evidência:**

- [Menu de navegação](sprints/evidencias/d7/02-menu-360px.png)

## 7. Validação técnica da responsividade

Para verificar a ausência de rolagem horizontal no documento, foram executados os seguintes comandos no Console do Chrome DevTools:

```javascript
window.innerWidth
```

```javascript
document.documentElement.scrollWidth
```

O primeiro comando retorna a largura da viewport e o segundo retorna a largura total do documento.

### Resultados obtidos

| Tela | Viewport | Largura do documento | Excesso horizontal | Resultado |
|---|---:|---:|---|---|
| Aplicação | 360 px | 360 px | Não | Aprovado |
| Colheita | 360 px | 360 px | Não | Aprovado |
| Painel | 360 px | 360 px | Não | Aprovado |

As três telas obrigatórias apresentaram largura do documento igual à largura da viewport.

## 8. Resultado consolidado

| Cenário | Tela | Resultado da avaliação visual |
|---|---|---|
| CT-D7-01 | Aplicação | Aprovado |
| CT-D7-02 | Colheita | Aprovado |
| CT-D7-03 | Painel | Aprovado |
| CT-D7-04 | Navegação | Aprovado |

- Telas obrigatórias avaliadas: 3.
- Telas sem excesso de largura no documento: 3.
- Taxa de aprovação no critério de largura: 100%.
- Evidências registradas: 9.
- Problemas visuais de responsividade identificados: 0.

## 9. Alterações realizadas

A estrutura responsiva existente, desenvolvida a partir do layout-base da Sprint 1, mostrou-se adequada nos cenários avaliados.

Não foram identificadas necessidades de alteração nos componentes ou arquivos CSS para os problemas de responsividade observados.

O trabalho concentrou-se na elaboração do plano de testes, execução dos cenários, validação técnica e documentação das evidências.

## 10. Limitações

A avaliação foi realizada por meio da emulação de dispositivos móveis no Chrome DevTools. Não foram realizados testes em dispositivos móveis físicos.

A facilidade de interação por toque deve ser confirmada durante a execução manual dos controles.

## 11. Conclusão

As telas de aplicação, colheita e painel do AgroSafe apresentaram compatibilidade com a largura de 360 px nos cenários avaliados, sem excesso de largura no documento.

O critério dimensional do requisito D7 foi atendido nas três telas obrigatórias.

A validação deverá ser repetida a cada sprint, conforme estabelecido na Definition of Done da equipe, garantindo a manutenção da responsividade e da usabilidade do sistema.

## 12. Manutenção e regressão

Para garantir a continuidade do atendimento ao requisito D7, a equipe deverá repetir os testes de responsividade a cada sprint, conforme estabelecido na Definition of Done.

O checklist de regressão deverá ser utilizado para registrar os resultados, identificar possíveis regressões e documentar eventuais correções.

- [Checklist de regressão D7](checklist-regressao-d7.md)