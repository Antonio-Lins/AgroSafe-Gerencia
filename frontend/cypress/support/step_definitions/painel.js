
import {
    Given,
    When,
    Then,
} from '@badeball/cypress-cucumber-preprocessor';

import {
    criarDefensivo,
    criarAplicacao,
    consultarTalhao,
} from '../helpers/api.js';

import {
    dataRelativa,
    adicionarDias,
    formatarData,
} from '../helpers/datas.js';

// ---------------------------------------------------------
// Função auxiliar
// ---------------------------------------------------------

export function cardTalhao() {

    return cy.get('@talhaoTeste')
        .then((talhao) => {

            return cy.contains(
                '.painel-talhao h2',
                `Talhão ${talhao.codigo}`
            )
                .closest('.painel-talhao')
                .should('be.visible');
        });
}

// ---------------------------------------------------------
// Given
// ---------------------------------------------------------

Given(
    'que o talhão possui uma aplicação de {int} dias atrás com carência de {int} dias',
    (diasAtras, carencia) => {

        cy.get('@talhaoTeste')
            .then((talhao) => {

                criarDefensivo({
                    diasCarencia: carencia,
                })
                    .then((defensivo) => {

                        const data = dataRelativa(-diasAtras);

                        criarAplicacao({
                            talhaoId: talhao.id,
                            defensivoId: defensivo.id,
                            dataAplicacao: data,
                        })
                            .then((aplicacao) => {

                                expect(
                                    aplicacao.dataLiberacaoCalculada
                                ).to.equal(
                                    adicionarDias(data, carencia)
                                );

                                cy.wrap(aplicacao)
                                    .as('aplicacaoAnterior', {
                                        type: 'static',
                                    });
                            });
                    });
            });
    }
);

// ---------------------------------------------------------
// When
// ---------------------------------------------------------

When('atualizo o painel de talhões', () => {

    cy.visit('/');

    cy.contains('h1', 'Painel de talhões')
        .should('be.visible');

    cardTalhao();
});

// ---------------------------------------------------------
// Then
// ---------------------------------------------------------

Then(
    'o painel deve identificar o talhão como {string}',
    (estado) => {

        cardTalhao()
            .find('.painel-talhao-estado')
            .should('be.visible')
            .and('contain.text', estado);

        cardTalhao()
            .should(
                'have.class',
                estado === 'Livre'
                    ? 'painel-talhao--livre'
                    : 'painel-talhao--quarentena'
            );
    }
);

Then(
    'o painel deve exibir a data de liberação do talhão',
    () => {

        cy.get('@talhaoTeste')
            .then((talhao) => {

                consultarTalhao(talhao.id)
                    .then((persistido) => {

                        const data = formatarData(
                            persistido.dataLiberacao
                        );

                        cardTalhao()
                            .find('.painel-talhao-liberacao')
                            .should('be.visible')
                            .and('contain.text', data);

                        cardTalhao()
                            .find('.painel-talhao-bloqueio')
                            .should('be.visible')
                            .and(
                                'contain.text',
                                `Colheita bloqueada até ${data}`
                            );
                    });
            });
    }
);

Then(
    'o botão de colheita do talhão deve estar desabilitado',
    () => {

        cardTalhao()
            .contains('button', /^Registrar colheita$/)
            .should('be.visible')
            .and('be.disabled');

        cardTalhao()
            .find('a[href*="/colheitas/nova"]')
            .should('not.exist');

        cy.location('pathname')
            .should('eq', '/');
    }
);

Then(
    'o atalho de colheita do talhão deve estar disponível',
    () => {

        cy.get('@talhaoTeste')
            .then((talhao) => {

                cardTalhao()
                    .contains('a', /^Registrar colheita$/)
                    .should('be.visible')
                    .and(
                        'have.attr',
                        'href',
                        `/colheitas/nova?talhaoId=${talhao.id}`
                    );
            });
    }
);
