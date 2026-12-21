# Checklist de Regressão — D7: Uso em celular

## Objetivo

Garantir que as telas de aplicação, colheita e painel permaneçam funcionais em dispositivos móveis com largura de 360 px a cada sprint, conforme o requisito D7 e a Definition of Done da equipe.

## Identificação

- Requisito: D7 — Uso em celular.
- Task de referência: SCRUM-35.
- Origem: RNF02.
- Histórias relacionadas: US-09, US-12 e US-15.

## Ambiente

- Sprint:
- Data:
- Responsável:
- Versão testada:
- Navegador:
- Resolução: 360 × 800 px.
- Perfil: Operador.

## Preparação

- [ ] Backend em execução.
- [ ] Frontend em execução.
- [ ] Banco de dados disponível.
- [ ] Talhões cadastrados.
- [ ] Defensivos cadastrados.
- [ ] Autenticação com perfil Operador.
- [ ] DevTools configurado para largura de 360 px.

## Painel inicial

- [ ] Ausência de rolagem horizontal.
- [ ] Cartões organizados corretamente.
- [ ] Informações dos talhões legíveis.
- [ ] Estados dos talhões apresentados corretamente.
- [ ] Botões acessíveis e funcionais.

## Registro de aplicação

- [ ] Ausência de rolagem horizontal.
- [ ] Seleção de talhão funcional.
- [ ] Seleção de defensivo funcional.
- [ ] Campo de data acessível.
- [ ] Botão de registro acessível.
- [ ] Registro realizado com sucesso utilizando dados válidos.
- [ ] Retorno ao painel funcional.

## Registro de colheita

- [ ] Ausência de rolagem horizontal.
- [ ] Seleção de talhão funcional.
- [ ] Campo de data acessível.
- [ ] Campo de quantidade acessível.
- [ ] Botão de registro acessível.
- [ ] Registro realizado com sucesso utilizando dados válidos.
- [ ] Retorno ao painel funcional.

## Navegação e controles

- [ ] Menu responsivo funcional.
- [ ] Ausência de elementos sobrepostos.
- [ ] Ausência de elementos cortados horizontalmente.
- [ ] Textos legíveis.
- [ ] Controles fáceis de tocar.

## Validação técnica

Executar no Console do navegador:

`window.innerWidth`

`document.documentElement.scrollWidth`

| Tela | Viewport | Largura do documento | Resultado |
|---|---|---|---|
| Painel | | | |
| Aplicação | | | |
| Colheita | | | |

Resultado esperado: viewport de 360 px e largura do documento igual a 360 px.

## Registro de impedimentos

| Problema encontrado | Tela | Ação corretiva | Status |
|---|---|---|---|
| | | | |

## Resultado da regressão

- [ ] Aprovado.
- [ ] Reprovado.

O requisito D7 será considerado aprovado quando as três telas obrigatórias funcionarem em largura de 360 px, sem rolagem horizontal e com controles adequados para interação.

## Referências

- [Plano de testes D7](plano-de-testes-d7.md)
- [Evidências da validação inicial](sprints/evidencias/d7/)