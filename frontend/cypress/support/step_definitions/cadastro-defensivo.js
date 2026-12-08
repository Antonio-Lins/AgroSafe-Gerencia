
import {
    When,
    Then,
} from '@badeball/cypress-cucumber-preprocessor';

import {
    dadosDefensivo,
} from '../helpers/dadosTeste.js';

import {
    consultarDefensivo,
} from '../helpers/api.js';

// ---------------------------------------------------------
// Funções auxiliares
// ---------------------------------------------------------

function preencherDefensivo(dados) {

    cy.get('#defensivo-nome')
        .clear()
        .type(dados.nomeComercial);

    cy.get('#defensivo-principio')
        .clear()
        .type(dados.principioAtivo);

    cy.get('#defensivo-carencia')
        .clear()
        .type(String(dados.diasCarencia));
}

function interceptarCadastro() {

    cy.intercept(
        'POST',
        '**/defensivos'
    ).as('cadastrarDefensivo');
}

// ---------------------------------------------------------
// When - Quando
// ---------------------------------------------------------

When(
    'preencho os dados válidos de um novo defensivo',
    () => {

        interceptarCadastro();

        dadosDefensivo()
            .then((dados) => {

                cy.wrap(dados)
                    .as('dadosNovoDefensivo', {
                        type: 'static',
                    });

                preencherDefensivo(dados);
            });
    }
);

When(
    'preencho um defensivo com carência de {string} dias',
    (carencia) => {

        interceptarCadastro();

        dadosDefensivo({
            diasCarencia: Number(carencia),
        })
            .then((dados) => {

                preencherDefensivo(dados);

                cy.get('#defensivo-carencia')
                    .should('have.value', carencia);
            });
    }
);

// ---------------------------------------------------------
// Then - Então
// ---------------------------------------------------------

Then(
    'o defensivo deve ser cadastrado com sucesso',
    () => {

        cy.wait('@cadastrarDefensivo')
            .then(({ response }) => {

                expect(response.statusCode)
                    .to.equal(201);

                const defensivo = response.body;

                expect(defensivo)
                    .to.have.property('id');

                cy.wrap(defensivo)
                    .as('defensivoTeste', {
                        type: 'static',
                    });
            });

        cy.get('@dadosNovoDefensivo')
            .then((esperado) => {

                cy.get('@defensivoTeste')
                    .then((defensivo) => {

                        consultarDefensivo(defensivo.id)
                            .then((persistido) => {

                                expect(persistido.nomeComercial)
                                    .to.equal(
                                    esperado.nomeComercial
                                );

                                expect(persistido.principioAtivo)
                                    .to.equal(
                                    esperado.principioAtivo
                                );

                                expect(persistido.diasCarencia)
                                    .to.equal(
                                    esperado.diasCarencia
                                );
                            });
                    });
            });
    }
);

Then(
    'o cadastro de defensivo não deve ser enviado à API',
    () => {

        cy.get('@cadastrarDefensivo.all')
            .should('have.length', 0);
    }
);
