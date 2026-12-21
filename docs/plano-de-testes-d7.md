# Plano de Testes — D7: Uso em celular

## 1. Identificação

- **Task:** SCRUM-35
- **Requisito:** D7 — Uso em celular
- **Categoria:** Usabilidade
- **Origem:** RNF02 — Perfil Operador de campo
- **Histórias relacionadas:** US-09, US-12 e US-15.

## 2. Objetivo

Verificar se as telas de aplicação, colheita e painel do AgroSafe funcionam corretamente em dispositivos móveis com largura de 360 px, sem rolagem horizontal e com controles fáceis de tocar.

## 3. Ambiente de teste

- Navegador: Google Chrome ou Chromium.
- Ferramenta: DevTools — Device Toolbar.
- Largura da viewport: 360 px.
- Altura da viewport: 800 px.
- Perfil de acesso: Operador.

## 4. Critérios de aceitação

- Ausência de rolagem horizontal.
- Campos de formulário acessíveis.
- Botões com áreas de toque adequadas.
- Textos legíveis e sem sobreposição.
- Navegação funcional.
- Ausência de elementos cortados.
- Funcionamento dos fluxos principais.

Como referência complementar de usabilidade, serão avaliadas áreas de toque de aproximadamente 44 × 44 px.

## 5. Cenários de teste

### CT-D7-01 — Tela de aplicação

- Acessar a tela de registro de aplicação.
- Verificar a disposição dos campos.
- Interagir com os controles do formulário.
- Verificar a ausência de rolagem horizontal.
- Verificar a acessibilidade dos botões.
- Validar o fluxo de registro.

**Resultado esperado:** formulário funcional em largura de 360 px.

### CT-D7-02 — Tela de colheita

- Acessar a tela de registro de colheita.
- Verificar os campos e informações apresentados.
- Interagir com os controles disponíveis.
- Verificar a ausência de rolagem horizontal.
- Validar o fluxo de registro.

**Resultado esperado:** tela funcional em largura de 360 px.

### CT-D7-03 — Painel inicial

- Acessar o painel inicial.
- Verificar a disposição dos cartões e informações.
- Verificar a legibilidade dos textos.
- Interagir com os controles disponíveis.
- Verificar a ausência de rolagem horizontal.

**Resultado esperado:** painel funcional em largura de 360 px.

### CT-D7-04 — Navegação

- Abrir o menu de navegação em dispositivo móvel.
- Navegar entre aplicação, colheita e painel.
- Verificar o funcionamento dos controles.
- Verificar a ausência de sobreposição de elementos.

**Resultado esperado:** navegação funcional e acessível.

## 6. Resultados

| Cenário | Tela | Status |
|---|---|---|
| CT-D7-01 | Aplicação | Pendente |
| CT-D7-02 | Colheita | Pendente |
| CT-D7-03 | Painel | Pendente |
| CT-D7-04 | Navegação | Pendente |

## 7. Evidências

As evidências serão registradas após a execução dos testes manuais.

## 8. Conclusão

O requisito D7 será considerado atendido quando todas as telas obrigatórias funcionarem corretamente em largura de 360 px, sem rolagem horizontal e com controles adequados para utilização em dispositivos móveis.

A verificação deverá ser repetida a cada sprint, conforme a Definition of Done da equipe.