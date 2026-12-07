
import {
    When,
    Then,
} from '@badeball/cypress-cucumber-preprocessor';

import {
    dadosTalhao,
} from '../helpers/dadosTeste.js';

import {
    consultarTalhao,
} from '../helpers/api.js';

// ---------------------------------------------------------
// Funções auxiliares
// ---------------------------------------------------------

function preencherTalhao(dados) {

    cy.get('#talhao-codigo')
        .clear()
        .type(dados.codigo);

    cy.get('#talhao-hectares')
        .clear()
        .type(String(dados.hectares));

    cy.get('#talhao-cultura')
        .clear()
        .type(dados.cultura);
}

function interceptarCadastro() {

    cy.intercept(
        'POST',
        '**/talhoes'
    ).as('cadastrarTalhao');
}

// ---------------------------------------------------------
// When - Quando
// ---------------------------------------------------------

When(
    'preencho os dados válidos de um novo talhão',
    () => {

        interceptarCadastro();

        dadosTalhao()
            .then((dados) => {

                cy.wrap(dados)
                    .as('dadosNovoTalhao', {
                        type: 'static',
                    });

                preencherTalhao(dados);
            });
    }
);

When(
    'preencho os dados com o código do talhão existente',
    () => {

        interceptarCadastro();

        cy.get('@talhaoTeste')
            .then((talhao) => {

                preencherTalhao({
                    codigo: talhao.codigo,
                    hectares: 25,
                    cultura: 'Soja',
                });
            });
    }
);

When(
    'monitoro as requisições de cadastro de talhão',
    () => {

        interceptarCadastro();
    }
);

// ---------------------------------------------------------
// Then - Então
// ---------------------------------------------------------

Then(
    'o talhão deve ser cadastrado com sucesso',
    () => {

        cy.wait('@cadastrarTalhao')
            .then(({ response }) => {

                expect(response.statusCode)
                    .to.equal(201);

                const talhao = response.body;

                expect(talhao)
                    .to.have.property('id');

                cy.wrap(talhao)
                    .as('talhaoTeste', {
                        type: 'static',
                    });
            });

        cy.get('@dadosNovoTalhao')
            .then((esperado) => {

                cy.get('@talhaoTeste')
                    .then((talhao) => {

                        consultarTalhao(talhao.id)
                            .then((persistido) => {

                                expect(persistido.codigo)
                                    .to.equal(esperado.codigo);

                                expect(Number(persistido.hectares))
                                    .to.equal(esperado.hectares);

                                expect(persistido.cultura)
                                    .to.equal(esperado.cultura);

                                expect(persistido.estado)
                                    .to.equal('LIVRE');
                            });
                    });
            });
    }
);

Then(
    'o cadastro de talhão não deve ser enviado à API',
    () => {

        cy.get('@cadastrarTalhao.all')
            .should('have.length', 0);
    }
);

Then(
    'o cadastro deve ser rejeitado por código duplicado',
    () => {

        cy.wait('@cadastrarTalhao')
            .its('response.statusCode')
            .should('eq', 422);

        cy.get('@talhaoTeste')
            .then((talhao) => {

                cy.get('dialog[open] [role="alert"]')
                    .should('be.visible')
                    .and(
                        'contain.text',
                        `O código "${talhao.codigo}" já está em uso.`
                    );
            });
    }
);

Then(
    'deve existir apenas um talhão com esse código',
    () => {

        cy.get('@talhaoTeste')
            .then((talhao) => {

                cy.request('GET', '/talhoes')
                    .then(({ body }) => {

                        const encontrados = body.filter(
                            (item) =>
                                item.codigo === talhao.codigo
                        );

                        expect(encontrados)
                            .to.have.length(1);

                        expect(encontrados[0].id)
                            .to.equal(talhao.id);

                        expect(encontrados[0].cultura)
                            .to.equal(talhao.cultura);

                        expect(Number(encontrados[0].hectares))
                            .to.equal(Number(talhao.hectares));
                    });
            });
    }
);
