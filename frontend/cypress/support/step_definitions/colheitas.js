import {
    Given,
    When,
    Then,
} from '@badeball/cypress-cucumber-preprocessor';

import {
    criarTalhao,
    consultarTalhao,
} from '../helpers/api.js';

import {
    hoje,
    adicionarDias,
    formatarData,
} from '../helpers/datas.js';

import {
    cardTalhao,
} from './painel.js';

function verificarFormulario() {

    cy.location('pathname')
        .should('eq', '/colheitas/nova');

    cy.contains('h1', 'Registrar colheita')
        .should('be.visible');

    cy.get('#talhaoId')
        .should('be.visible');

    cy.get('#dataColheita')
        .should('be.visible');

    cy.get('#quantidade')
        .should('be.visible');
}

Given(
    'que existe outro talhão livre para acessar o formulário',
    () => {

        criarTalhao()
            .then((talhao) => {

                expect(talhao.estado)
                    .to.equal('LIVRE');

                return talhao;
            })
            .as('outroTalhaoLivre', {
                type: 'static',
            });
    }
);

When(
    'acesso o registro de colheita pelo atalho do talhão',
    () => {

        cardTalhao()
            .contains('a', /^Registrar colheita$/)
            .should('be.visible')
            .click();

        verificarFormulario();

        cy.get('@talhaoTeste')
            .then((talhao) => {

                cy.get('#talhaoId')
                    .should(
                        'have.value',
                        String(talhao.id)
                    );
            });
    }
);

When(
    'acesso o formulário pelo outro talhão livre',
    () => {

        cy.visit('/');

        cy.get('@outroTalhaoLivre')
            .then((talhao) => {

                cy.contains(
                    '.painel-talhao h2',
                    `Talhão ${talhao.codigo}`
                )
                    .closest('.painel-talhao')
                    .contains('a', /^Registrar colheita$/)
                    .should('be.visible')
                    .click();

                verificarFormulario();

                cy.get('#talhaoId')
                    .should(
                        'have.value',
                        String(talhao.id)
                    );
            });
    }
);

When(
    'seleciono o talhão em quarentena para a colheita',
    () => {

        cy.get('@talhaoTeste')
            .then((talhao) => {

                cy.get('#talhaoId')
                    .select(String(talhao.id))
                    .should(
                        'have.value',
                        String(talhao.id)
                    );
            });
    }
);

When('informo a data da colheita de hoje', () => {

    const data = hoje();

    cy.get('#dataColheita')
        .clear()
        .type(data)
        .should('have.value', data);

    cy.wrap(data)
        .as('dataColheitaTeste', {
            type: 'static',
        });
});

When(
    'informo a quantidade de colheita {string}',
    (quantidade) => {

        cy.get('#quantidade')
            .clear()
            .type(quantidade)
            .should('have.value', quantidade);

        cy.wrap(quantidade)
            .as('quantidadeColheitaTeste', {
                type: 'static',
            });
    }
);

When('deixo os campos da colheita vazios', () => {

    cy.get('#talhaoId')
        .select('');

    cy.get('#dataColheita')
        .clear();

    cy.get('#quantidade')
        .clear();
});

When('confirmo o registro da colheita', () => {

    cy.intercept({
        method: 'POST',
        url: '**/colheitas',
        middleware: true,
    }, () => {}).as('registrarColheita');

    cy.get('.colheita-form')
        .contains('button', /^Registrar colheita$/)
        .should('be.visible')
        .and('be.enabled')
        .click();
});

Then('a colheita deve ser registrada com sucesso', () => {

    cy.wait('@registrarColheita')
        .then(({ request, response }) => {

            expect(response.statusCode)
                .to.equal(201);

            expect(response.body)
                .to.have.property('id');

            expect(response.body.talhaoId)
                .to.equal(request.body.talhaoId);

            expect(response.body.dataColheita)
                .to.equal(request.body.dataColheita);

            expect(Number(response.body.quantidade))
                .to.equal(Number(request.body.quantidade));

            expect(response.body.usuarioId)
                .to.exist;

            cy.wrap(response.body)
                .as('colheitaRegistrada', {
                    type: 'static',
                });
        });

    cy.get('.colheita .form-ok')
        .should('be.visible')
        .and(
            'contain.text',
            'Colheita registrada com sucesso!'
        );

    cy.get('.colheita-form')
        .contains('button', /^Registrar colheita$/)
        .should('be.disabled');
});

Then('o talhão deve continuar com estado livre', () => {

    cy.get('@talhaoTeste')
        .then((talhao) => {

            consultarTalhao(talhao.id)
                .its('estado')
                .should('eq', 'LIVRE');
        });
});

Then(
    'devo visualizar o aviso de quarentena na colheita',
    () => {

        cy.get('@aplicacaoAnterior')
            .then((aplicacao) => {

                const data = adicionarDias(
                    aplicacao.dataAplicacao,
                    7
                );

                cy.get('.colheita-quarentena')
                    .should('be.visible')
                    .and(
                        'contain.text',
                        'Talhão em quarentena.'
                    )
                    .and(
                        'contain.text',
                        formatarData(data)
                    );
            });
    }
);

Then(
    'a colheita deve ser rejeitada por quarentena',
    () => {

        cy.wait('@registrarColheita')
            .its('response.statusCode')
            .should('eq', 409);

        cy.get('@aplicacaoAnterior')
            .then((aplicacao) => {

                const data = adicionarDias(
                    aplicacao.dataAplicacao,
                    7
                );

                cy.get('.colheita .form-err[role="alert"]')
                    .should('be.visible')
                    .and(
                        'contain.text',
                        `Talhão em quarentena. Liberação em ${formatarData(data)}.`
                    );
            });

        cy.get('.colheita .form-ok')
            .should('not.exist');

        cy.get('@talhaoTeste')
            .then((talhao) => {

                consultarTalhao(talhao.id)
                    .its('estado')
                    .should('eq', 'EM_QUARENTENA');
            });
    }
);

Then(
    'devo visualizar o erro de colheita {string}',
    (mensagem) => {

        cy.get('.colheita-form')
            .contains('.err', mensagem)
            .should('be.visible');
    }
);

Then(
    'o registro de colheita não deve ser enviado à API',
    () => {

        cy.get('@registrarColheita.all')
            .should('have.length', 0);

        cy.get('.colheita .form-ok')
            .should('not.exist');
    }
);

When(
    'ocorre uma falha de conexão ao registrar a colheita',
    () => {

        cy.intercept(
            'POST',
            '**/colheitas',
            {
                forceNetworkError: true,
            }
        ).as('falhaColheita');
    }
);

Then(
    'devo visualizar a mensagem de falha de conexão da colheita',
    () => {

        cy.wait('@falhaColheita')
            .should('have.property', 'error');

        cy.get('.colheita .form-err[role="alert"]')
            .should('be.visible')
            .and(
                'contain.text',
                'Não foi possível conectar ao servidor. Tente novamente.'
            );

        cy.get('.colheita .form-ok')
            .should('not.exist');
    }
);

Then(
    'os dados preenchidos da colheita devem ser preservados',
    () => {

        cy.get('@talhaoTeste')
            .then((talhao) => {

                cy.get('#talhaoId')
                    .should(
                        'have.value',
                        String(talhao.id)
                    );
            });

        cy.get('@dataColheitaTeste')
            .then((data) => {

                cy.get('#dataColheita')
                    .should('have.value', data);
            });

        cy.get('@quantidadeColheitaTeste')
            .then((quantidade) => {

                cy.get('#quantidade')
                    .should('have.value', quantidade);
            });

        cy.get('.colheita-form')
            .contains('button', /^Registrar colheita$/)
            .should('be.enabled');
    }
);