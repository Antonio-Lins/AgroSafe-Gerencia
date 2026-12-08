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
    hoje,
    adicionarDias,
    dataRelativa,
    formatarData,
} from '../helpers/datas.js';

function preencherDataAplicacao(data) {

    cy.get('#aplicacao-data')
        .clear()
        .type(data)
        .should('have.value', data);

    cy.wrap(data)
        .as('dataAplicacaoTeste', {
            type: 'static',
        });
}

Given(
    'que o talhão possui uma aplicação de hoje com carência de {int} dias',
    (dias) => {

        cy.get('@talhaoTeste')
            .then((talhao) => {

                consultarTalhao(talhao.id)
                    .then((talhaoAntes) => {

                        criarDefensivo({
                            diasCarencia: dias,
                        })
                            .then((defensivo) => {

                                const data = hoje();

                                const liberacaoAplicacao =
                                    adicionarDias(data, dias);

                                const liberacaoAnterior =
                                    talhaoAntes.dataLiberacao;

                                const liberacaoEsperadaTalhao =
                                    liberacaoAnterior &&
                                    liberacaoAnterior > liberacaoAplicacao
                                        ? liberacaoAnterior
                                        : liberacaoAplicacao;

                                criarAplicacao({
                                    talhaoId: talhao.id,
                                    defensivoId: defensivo.id,
                                    dataAplicacao: data,
                                })
                                    .then((aplicacao) => {

                                        expect(
                                            aplicacao.dataLiberacaoCalculada
                                        ).to.equal(liberacaoAplicacao);

                                        expect(
                                            aplicacao.dataLiberacaoTalhao
                                        ).to.equal(liberacaoEsperadaTalhao);

                                        cy.wrap(aplicacao)
                                            .as('aplicacaoAnterior', {
                                                type: 'static',
                                            });
                                    });
                            });
                    });
            });
    }
);

When('acesso a tela de registro de aplicação', () => {

    cy.get('.app-menu')
        .find('a[href="/aplicacoes/nova"]')
        .should('be.visible')
        .click();

    cy.location('pathname')
        .should('eq', '/aplicacoes/nova');

    cy.contains('h1', 'Registrar aplicação')
        .should('be.visible');

    cy.get('#aplicacao-talhao')
        .should('be.visible');

    cy.get('#aplicacao-defensivo')
        .should('be.visible');

    cy.get('#aplicacao-data')
        .should('be.visible');
});

When('seleciono o talhão criado para o teste', () => {

    cy.get('@talhaoTeste')
        .then((talhao) => {

            cy.get('#aplicacao-talhao')
                .select(String(talhao.id))
                .should('have.value', String(talhao.id));
        });
});

When('seleciono o defensivo criado para o teste', () => {

    cy.get('@defensivoTeste')
        .then((defensivo) => {

            cy.get('#aplicacao-defensivo')
                .select(String(defensivo.id))
                .should('have.value', String(defensivo.id));
        });
});

When('informo a data da aplicação de hoje', () => {

    preencherDataAplicacao(hoje());
});

When(
    'informo uma data de aplicação de {int} dias atrás',
    (dias) => {

        preencherDataAplicacao(
            dataRelativa(-dias)
        );
    }
);

When('informo uma data de aplicação futura', () => {

    preencherDataAplicacao(
        dataRelativa(2)
    );
});

When('deixo os campos da aplicação vazios', () => {

    cy.get('#aplicacao-talhao')
        .select('');

    cy.get('#aplicacao-defensivo')
        .select('');

    cy.get('#aplicacao-data')
        .clear()
        .should('have.value', '');
});

When('confirmo o registro da aplicação', () => {

    cy.intercept({
        method: 'POST',
        url: '**/aplicacoes',
        middleware: true,
    }, () => {}).as('registrarAplicacao');

    cy.get('.pagina-aplicacao')
        .contains('button', /^Registrar aplicação$/)
        .should('be.visible')
        .and('be.enabled')
        .click();
});

Then('a aplicação deve ser registrada com sucesso', () => {

    cy.wait('@registrarAplicacao')
        .then(({ request, response }) => {

            expect(response.statusCode)
                .to.equal(201);

            expect(response.body)
                .to.have.property('id');

            expect(response.body.cancelada)
                .to.equal(false);

            expect(response.body.talhaoId)
                .to.equal(request.body.talhaoId);

            expect(response.body.defensivoId)
                .to.equal(request.body.defensivoId);

            expect(response.body.dataAplicacao)
                .to.equal(request.body.dataAplicacao);

            cy.wrap(response.body)
                .as('aplicacaoRegistrada', {
                    type: 'static',
                });
        });

    cy.get('.aplicacao-resultado')
        .should('be.visible')
        .and(
            'contain.text',
            'Aplicação registrada com sucesso!'
        );
});

Then(
    'a liberação da aplicação deve corresponder à data mais {int} dias',
    (dias) => {

        cy.get('@dataAplicacaoTeste')
            .then((data) => {

                const esperado =
                    adicionarDias(data, dias);

                cy.get('@aplicacaoRegistrada')
                    .its('dataLiberacaoCalculada')
                    .should('eq', esperado);

                cy.get('.aplicacao-resultado')
                    .contains(
                        'p',
                        'Liberação desta aplicação:'
                    )
                    .should(
                        'contain.text',
                        formatarData(esperado)
                    );
            });
    }
);

Then(
    'a liberação do talhão deve corresponder à data mais {int} dias',
    (dias) => {

        cy.get('@dataAplicacaoTeste')
            .then((data) => {

                const esperado =
                    adicionarDias(data, dias);

                cy.get('@aplicacaoRegistrada')
                    .its('dataLiberacaoTalhao')
                    .should('eq', esperado);

                cy.get('.aplicacao-resultado')
                    .contains(
                        'p',
                        'Liberação atual do talhão:'
                    )
                    .should(
                        'contain.text',
                        formatarData(esperado)
                    );

                cy.get('@talhaoTeste')
                    .then((talhao) => {

                        consultarTalhao(talhao.id)
                            .its('dataLiberacao')
                            .should('eq', esperado);
                    });
            });
    }
);

Then('o talhão deve estar em quarentena', () => {

    cy.get('@talhaoTeste')
        .then((talhao) => {

            consultarTalhao(talhao.id)
                .its('estado')
                .should('eq', 'EM_QUARENTENA');
        });

    cy.get('.pagina-aplicacao')
        .contains(
            '.campo-ajuda',
            'Estado atual: Em quarentena'
        )
        .should('be.visible');
});

Then(
    'devo visualizar o erro de aplicação {string}',
    (mensagem) => {

        cy.get('.pagina-aplicacao')
            .contains('.err', mensagem)
            .should('be.visible');
    }
);

Then(
    'o registro de aplicação não deve ser enviado à API',
    () => {

        cy.get('@registrarAplicacao.all')
            .should('have.length', 0);

        cy.get('.aplicacao-resultado')
            .should('not.exist');
    }
);

Then('o talhão deve permanecer livre', () => {

    cy.get('@talhaoTeste')
        .then((talhao) => {

            consultarTalhao(talhao.id)
                .then((persistido) => {

                    expect(persistido.estado)
                        .to.equal('LIVRE');

                    expect(persistido.dataLiberacao)
                        .to.equal(null);
                });
        });
});

When(
    'ocorre uma falha de conexão ao registrar a aplicação',
    () => {

        cy.intercept(
            'POST',
            '**/aplicacoes',
            {
                forceNetworkError: true,
            }
        ).as('falhaAplicacao');
    }
);

Then(
    'devo visualizar a mensagem de falha de conexão da aplicação',
    () => {

        cy.wait('@falhaAplicacao')
            .should('have.property', 'error');

        cy.get('.pagina-aplicacao [role="alert"]')
            .should('be.visible')
            .and(
                'contain.text',
                'Não foi possível conectar ao servidor. Tente novamente.'
            );

        cy.get('.aplicacao-resultado')
            .should('not.exist');
    }
);

Then(
    'os dados preenchidos da aplicação devem ser preservados',
    () => {

        cy.get('@talhaoTeste')
            .then((talhao) => {

                cy.get('#aplicacao-talhao')
                    .should(
                        'have.value',
                        String(talhao.id)
                    );
            });

        cy.get('@defensivoTeste')
            .then((defensivo) => {

                cy.get('#aplicacao-defensivo')
                    .should(
                        'have.value',
                        String(defensivo.id)
                    );
            });

        cy.get('@dataAplicacaoTeste')
            .then((data) => {

                cy.get('#aplicacao-data')
                    .should('have.value', data);
            });

        cy.get('.pagina-aplicacao')
            .contains('button', /^Registrar aplicação$/)
            .should('be.enabled');
    }
);