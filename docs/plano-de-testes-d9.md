# Plano de testes — D9: Poucos passos para registrar

**Origem:** RF04 (atalhos), perfil Operador de campo.
**USs relacionadas:** US-09, US-12, US-17.
**Medida (sugestão):** até 5 toques desde o painel até o registro concluído.

## Como contar
- Conta como **toque**: tocar em botão ou link, ou escolher uma opção em uma lista.
- **Não** conta: digitar em campo que já está com foco (o teclado já está aberto).
- Cronometrar do primeiro toque no painel até a mensagem de sucesso.

## Preparação
1. Subir backend e frontend.
2. Entrar como `operador@agrosafe.com`.
3. Ter ao menos um talhão **livre**, um talhão **em quarentena** e um defensivo cadastrado.

## MT-D9-01 — Registrar aplicação (esperado: 3 toques)
| # | Ação | Toques |
|---|------|--------|
| 1 | No card do talhão livre, tocar em **Registrar aplicação** | 1 |
| 2 | Conferir: talhão já selecionado, data de hoje preenchida, foco no defensivo | 0 |
| 3 | Escolher o defensivo | 2 |
| 4 | Tocar em **Registrar aplicação** | 3 |
| 5 | Conferir a mensagem de sucesso e a data de liberação | 0 |

## MT-D9-02 — Registrar colheita (esperado: 2 toques)
| # | Ação | Toques |
|---|------|--------|
| 1 | No card do talhão livre, tocar em **Registrar colheita** | 1 |
| 2 | Conferir: talhão já selecionado, data de hoje preenchida, foco na quantidade | 0 |
| 3 | Digitar a quantidade (campo já focado) | 0 |
| 4 | Tocar em **Registrar colheita** | 2 |
| 5 | Conferir a mensagem de sucesso | 0 |

## MT-D9-03 — Talhão em quarentena
- O atalho **Registrar colheita** aparece desabilitado e a data de liberação é exibida.
- O atalho **Registrar aplicação** continua disponível.

## MT-D9-04 — Voltar ao painel
- Na tela de aplicação e na de colheita, **Voltar ao painel** leva ao painel em 1 toque.

## Registro de resultados
| Teste | Perfil | Toques | Tempo (s) | Passou? |
|-------|--------|--------|-----------|---------|
| MT-D9-01 | Operador | | | |
| MT-D9-02 | Operador | | | |

**Critério de aceite:** MT-D9-01 e MT-D9-02 com no máximo 5 toques.

## Automatizado
`frontend/src/features/home/tests/AtalhosRegistroRapido.test.jsx` conta os toques do fluxo painel → registro e falha se passar de 5.