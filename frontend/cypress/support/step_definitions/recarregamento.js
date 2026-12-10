
import {
    When,
    Then,
} from '@badeball/cypress-cucumber-preprocessor';

import {
    formatarDataLote,
} from '../helpers/lotes.js';

// Acesso direto a uma rota do frontend.
When(
    'acesso a página de rota {string}',
    (rota) => {

        cy.visit(rota);

        cy.location('pathname')
            .should('eq', rota);

        cy.get('#app-menu')
            .should('be.visible');
    },
);

// Reproduz o comportamento do botão de recarregar
// ou da tecla F5 do navegador.
When(
    'recarrego a página atual do AgroSafe',
    () => {

        cy.location('pathname').then((rota) => {

            cy.reload();

            cy.document()
                .its('contentType')
                .should('include', 'text/html');

            cy.location('pathname')
                .should('eq', rota);

            cy.get('#app-menu')
                .should('be.visible');
        });
    },
);

// Verifica se a página React foi renderizada.
Then(
    'a página deve continuar exibindo o título {string}',
    (titulo) => {

        cy.contains('h1', titulo)
            .should('be.visible');
    },
);

// Verifica a persistência da autenticação.
Then(
    'a sessão do Gestor deve permanecer ativa',
    () => {

        cy.get('.app-usuario-perfil')
            .should('be.visible')
            .and('have.text', 'Gestor');

        cy.request({
            method: 'GET',
            url: '/api/auth/me',
        })
            .its('status')
            .should('eq', 200);
    },
);

// Listagem de talhões.
Then(
    'o talhão de teste deve continuar disponível na listagem',
    () => {

        cy.get('@talhaoLotes').then((talhao) => {

            cy.get('table.tabela')
                .contains('tbody tr', talhao.codigo)
                .should('be.visible');

            cy.get(
                `a[aria-label="Ver lotes do talhão ${talhao.codigo}"]`,
            ).should('be.visible');
        });
    },
);

// Formulário de aplicação.
Then(
    'os campos do formulário de aplicação devem continuar disponíveis',
    () => {

        cy.get('#aplicacao-talhao')
            .should('be.visible');

        cy.get('#aplicacao-defensivo')
            .should('be.visible');

        cy.get('#aplicacao-data')
            .should('be.visible');

        cy.get('form button[type="submit"]')
            .should('be.visible');
    },
);

// Formulário de colheita.
Then(
    'os campos do formulário de colheita devem continuar disponíveis',
    () => {

        cy.get('@talhaoLotes').then((talhao) => {

            cy.get('#talhaoId')
                .should('be.visible');

            cy.get('#talhaoId')
                .find(`option[value="${talhao.id}"]`)
                .should('exist');
        });

        cy.get('#dataColheita')
            .should('be.visible');

        cy.get('#quantidade')
            .should('be.visible');

        cy.get('form button[type="submit"]')
            .should('be.visible');
    },
);

// Histórico do talhão.
Then(
    'o histórico do talhão deve continuar disponível',
    () => {

        cy.get('@talhaoLotes').then((talhao) => {

            cy.contains(
                'h1',
                `Histórico do talhão ${talhao.codigo}`,
            ).should('be.visible');

            cy.get(
                'form[aria-label="Filtros do histórico"]',
            ).should('be.visible');
        });

        cy.get('@lotesTeste').then((lotes) => {

            lotes.forEach((lote) => {

                cy.get('table.tabela')
                    .contains(
                        'tbody tr',
                        formatarDataLote(
                            lote.dataColheita,
                        ),
                    )
                    .should('be.visible');
            });
        });
    },
);

// Consulta detalhada de rastreabilidade.
Then(
    'os detalhes do lote devem continuar disponíveis',
    () => {

        cy.get('@loteSelecionado').then((lote) => {

            cy.contains(
                'h1',
                'Rastreabilidade do lote',
            ).should('be.visible');

            cy.get('.lote-resumo')
                .should('be.visible')
                .within(() => {

                    cy.contains(lote.codigo)
                        .should('be.visible');

                    cy.contains(
                        formatarDataLote(
                            lote.dataColheita,
                        ),
                    ).should('be.visible');

                    cy.contains(
                        String(lote.quantidade),
                    ).should('be.visible');

                    cy.get('.estado-lote')
                        .should(
                            'contain.text',
                            'Ativo',
                        );
                });

            cy.contains(
                'h2',
                'Aplicações anteriores à colheita',
            ).should('be.visible');

            cy.contains(
                'button',
                /^Exportar relatório \(PDF\)$/,
            )
                .should('be.visible')
                .and('be.enabled');
        });
    },
);
