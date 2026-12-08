import {
    Given,
    When,
    Then,
} from '@badeball/cypress-cucumber-preprocessor';

import {
    criarColheita,
    consultarTalhao,
} from '../helpers/api.js';

import {
    hoje,
    adicionarDias,
} from '../helpers/datas.js';

function consultarHistorico() {

    return cy.get('@talhaoTeste')
        .then((talhao) => {

            return cy.request(
                'GET',
                `/talhoes/${talhao.id}/historico`
            );
        })
        .then(({ status, body }) => {

            expect(status).to.equal(200);

            expect(body).to.be.an('array');

            return body;
        });
}

function localizarRegistro(registro) {

    return cy.contains(
        'tbody tr',
        registro.detalhe
    );
}

function abrirCancelamento(registro) {

    cy.wrap(registro)
        .as('registroCancelamento', {
            type: 'static',
        });

    localizarRegistro(registro)
        .should('be.visible')
        .within(() => {

            cy.contains('button', /^Cancelar$/)
                .should('be.visible')
                .and('be.enabled')
                .click();
        });

    cy.get('dialog[open]')
        .should('be.visible');

    cy.get('#cancelamento-motivo')
        .should('be.visible');
}

Given(
    'que existe uma colheita registrada para o talhão',
    () => {

        cy.get('@talhaoTeste')
            .then((talhao) => {

                criarColheita({
                    talhaoId: talhao.id,
                    dataColheita: hoje(),
                    quantidade: 500,
                })
                    .as('colheitaTeste', {
                        type: 'static',
                    });
            });
    }
);

When('acesso o histórico do talhão criado', () => {

    cy.intercept(
        'GET',
        '**/talhoes'
    ).as('carregarTalhoesHistorico');

    cy.get('.app-menu')
        .find('a[href="/talhoes"]')
        .should('be.visible')
        .click();

    cy.location('pathname')
        .should('eq', '/talhoes');

    cy.wait('@carregarTalhoesHistorico')
        .its('response.statusCode')
        .should('eq', 200);

    cy.get('@talhaoTeste')
        .then((talhao) => {

            cy.intercept(
                'GET',
                `**/talhoes/${talhao.id}`
            ).as('carregarTalhaoHistorico');

            cy.intercept(
                'GET',
                `**/talhoes/${talhao.id}/historico`
            ).as('carregarHistorico');

            cy.get(
                `a[href="/talhoes/${talhao.id}/historico"]`
            )
                .should('be.visible')
                .click();

            cy.location('pathname')
                .should(
                    'eq',
                    `/talhoes/${talhao.id}/historico`
                );

            cy.wait('@carregarTalhaoHistorico')
                .its('response.statusCode')
                .should('eq', 200);

            cy.wait('@carregarHistorico')
                .its('response.statusCode')
                .should('eq', 200);

            cy.contains(
                'h1',
                `Histórico do talhão ${talhao.codigo}`
            )
                .should('be.visible');

            cy.get('table.tabela tbody tr')
                .should('be.visible');
        });
});

When(
    'solicito o cancelamento da aplicação preparada',
    () => {

        cy.get('@aplicacaoAnterior')
            .then((aplicacao) => {

                consultarHistorico()
                    .then((historico) => {

                        const registro = historico.find(
                            (item) =>
                                item.tipo === 'APLICACAO'
                                && item.id === aplicacao.id
                        );

                        expect(registro).to.exist;

                        abrirCancelamento({
                            ...registro,
                            detalhe: registro.defensivoNome,
                            endpoint:
                                `/aplicacoes/${registro.id}/cancelamento`,
                        });
                    });
            });
    }
);

When(
    'solicito o cancelamento da colheita preparada',
    () => {

        cy.get('@colheitaTeste')
            .then((colheita) => {

                consultarHistorico()
                    .then((historico) => {

                        const registro = historico.find(
                            (item) =>
                                item.tipo === 'COLHEITA'
                                && item.id === colheita.id
                        );

                        expect(registro).to.exist;

                        abrirCancelamento({
                            ...registro,
                            detalhe: 'Quantidade: 500',
                            endpoint:
                                `/colheitas/${registro.id}/cancelamento`,
                        });
                    });
            });
    }
);

When(
    'informo o motivo de cancelamento {string}',
    (motivo) => {

        cy.get('#cancelamento-motivo')
            .clear()
            .type(motivo)
            .should('have.value', motivo);

        cy.wrap(motivo)
            .as('motivoCancelamentoTeste', {
                type: 'static',
            });
    }
);

When('confirmo o cancelamento do registro', () => {

    cy.get('@registroCancelamento')
        .then((registro) => {

            cy.intercept(
                'PATCH',
                `**${registro.endpoint}`
            ).as('cancelarRegistro');
        });

    cy.get('dialog[open]')
        .find('button[type="submit"]')
        .should('be.visible')
        .and('be.enabled')
        .click();
});

Then(
    'o cancelamento deve ser realizado com sucesso',
    () => {

        cy.get('@registroCancelamento')
            .then((registro) => {

                cy.get('@motivoCancelamentoTeste')
                    .then((motivo) => {

                        cy.wait('@cancelarRegistro')
                            .then(({ request, response }) => {

                                expect(response.statusCode)
                                    .to.equal(200);

                                expect(request.body.motivo)
                                    .to.equal(motivo);

                                const dados = response.body;

                                const campoId =
                                    registro.tipo === 'APLICACAO'
                                        ? 'aplicacaoId'
                                        : 'colheitaId';

                                expect(dados[campoId])
                                    .to.equal(registro.id);

                                expect(dados.cancelada)
                                    .to.equal(true);

                                expect(dados.motivoCancelamento)
                                    .to.equal(motivo);

                                expect(dados.canceladaPorId)
                                    .to.exist;

                                expect(dados.canceladaEm)
                                    .to.exist;

                                cy.wrap(dados)
                                    .as('resultadoCancelamento', {
                                        type: 'static',
                                    });
                            });
                    });

                const mensagem =
                    registro.tipo === 'APLICACAO'
                        ? 'Aplicação cancelada.'
                        : 'Colheita cancelada.';

                cy.contains('.avisos .aviso', mensagem)
                    .should('be.visible');
            });

        cy.get('dialog[open]')
            .should('not.exist');
    }
);


Then(
    'o registro deve permanecer cancelado no histórico',
    () => {

        cy.get('@registroCancelamento')
            .then((registro) => {

                cy.get('@motivoCancelamentoTeste')
                    .then((motivo) => {

                        localizarRegistro(registro)
                            .should('be.visible')
                            .and('have.class', 'hist-cancelado')
                            .within(() => {

                                cy.get('.badge.cancelada')
                                    .should('be.visible')
                                    .and(
                                        'have.text',
                                        'Cancelada'
                                    );

                                cy.get('.hist-motivo')
                                    .should('be.visible')
                                    .and(
                                        'contain.text',
                                        motivo
                                    );

                                cy.contains(
                                    'button',
                                    /^Cancelar$/
                                )
                                    .should('not.exist');
                            });

                        consultarHistorico()
                            .then((historico) => {

                                const persistido = historico.find(
                                    (item) =>
                                        item.id === registro.id
                                        && item.tipo === registro.tipo
                                );

                                expect(persistido).to.exist;

                                expect(persistido.cancelado)
                                    .to.equal(true);

                                expect(persistido.motivoCancelamento)
                                    .to.equal(motivo);

                                expect(persistido.dataHoraCancelamento)
                                    .to.exist;

                                expect(persistido.autorCancelamento)
                                    .to.be.a('string')
                                    .and.not.be.empty;

                                expect(persistido.dataReferencia)
                                    .to.equal(
                                    registro.dataReferencia
                                );

                                expect(
                                    persistido.dataLiberacaoCalculada
                                ).to.equal(
                                    registro.dataLiberacaoCalculada
                                );

                                expect(persistido.quantidade)
                                    .to.equal(registro.quantidade);

                                expect(persistido.defensivoId)
                                    .to.equal(registro.defensivoId);

                                expect(persistido.autorRegistro)
                                    .to.equal(registro.autorRegistro);

                                expect(persistido.dataHoraRegistro)
                                    .to.equal(registro.dataHoraRegistro);
                            });
                    });
            });
    }
);


Then(
    'o talhão deve ficar livre após o cancelamento',
    () => {

        cy.get('@resultadoCancelamento')
            .its('dataLiberacaoTalhao')
            .should('eq', null);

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
    }
);

Then(
    'a liberação após o cancelamento deve corresponder a hoje mais {int} dias',
    (dias) => {

        cy.get('@registroCancelamento')
            .then((registro) => {

                const esperado = adicionarDias(
                    registro.dataReferencia,
                    dias
                );

                cy.get('@resultadoCancelamento')
                    .its('dataLiberacaoTalhao')
                    .should('eq', esperado);

                cy.get('@talhaoTeste')
                    .then((talhao) => {

                        consultarTalhao(talhao.id)
                            .then((persistido) => {

                                expect(persistido.dataLiberacao)
                                    .to.equal(esperado);

                                expect(persistido.estado)
                                    .to.equal('EM_QUARENTENA');
                            });
                    });
            });
    }
);

Then(
    'devo visualizar o erro de motivo obrigatório',
    () => {

        cy.get('dialog[open]')
            .should('be.visible')
            .contains(
                '.err',
                'O motivo do cancelamento é obrigatório'
            )
            .should('be.visible');
    }
);

Then(
    'o cancelamento não deve ser enviado à API',
    () => {

        cy.get('@cancelarRegistro.all')
            .should('have.length', 0);
    }
);


Then(
    'o registro deve permanecer ativo no backend',
    () => {

        cy.get('@registroCancelamento')
            .then((registro) => {

                consultarHistorico()
                    .then((historico) => {

                        const persistido = historico.find(
                            (item) =>
                                item.id === registro.id
                                && item.tipo === registro.tipo
                        );

                        expect(persistido).to.exist;

                        expect(persistido.cancelado)
                            .to.equal(false);

                        expect(persistido.motivoCancelamento)
                            .to.equal(null);

                        expect(persistido.dataHoraCancelamento)
                            .to.equal(null);

                        expect(persistido.autorCancelamento)
                            .to.equal(null);
                    });

                if (registro.tipo === 'APLICACAO') {

                    cy.get('@talhaoTeste')
                        .then((talhao) => {

                            consultarTalhao(talhao.id)
                                .then((persistido) => {

                                    expect(persistido.dataLiberacao)
                                        .to.equal(
                                        registro.dataLiberacaoCalculada
                                    );

                                    expect(persistido.estado)
                                        .to.equal('EM_QUARENTENA');
                                });
                        });
                }
            });
    }
);


Then(
    'o Operador deve visualizar os registros sem ações de cancelamento',
    () => {

        cy.get('.ro')
            .should('be.visible')
            .and('contain.text', 'Operador')
            .and('contain.text', 'só o Gestor cancela registros');

        cy.get('table.tabela tbody tr')
            .should('have.length', 2);

        cy.get('table.tabela tbody')
            .contains('.badge', /^Aplicação$/)
            .should('be.visible');

        cy.get('table.tabela tbody')
            .contains('.badge', /^Colheita$/)
            .should('be.visible');

        cy.get('table.tabela tbody')
            .contains('button', /^Cancelar$/)
            .should('not.exist');
    }
);