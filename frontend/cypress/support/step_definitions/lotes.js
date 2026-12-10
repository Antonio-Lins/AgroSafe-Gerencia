import {
    Given,
    When,
    Then,
} from '@badeball/cypress-cucumber-preprocessor';

import {
    criarTalhaoLotes,
    registrarColheitaLote,
    prepararTresLotes,
    dataRelativa,
    formatarDataLote,
    consultarLoteApi,
    cancelarColheitaLote,
} from '../helpers/lotes.js';

const MOTIVO_CANCELAMENTO_LOTE =
    'Colheita registrada por engano - teste E2E';

function autenticarPerfilLotes(perfil) {
    cy.request({
        method: 'POST',
        url: '/api/auth/logout',
        failOnStatusCode: false,
    });

    cy.clearCookies();
    cy.clearLocalStorage();

    cy.visit('/login');

    cy.get('.demo')
        .contains('button', perfil)
        .click();

    cy.intercept(
        'POST',
        '/api/auth/login',
    ).as('loginLotes');

    cy.contains('button', /^Entrar$/)
        .click();

    cy.wait('@loginLotes')
        .its('response.statusCode')
        .should('eq', 200);

    cy.location('pathname')
        .should('eq', '/');

    cy.get('.app-usuario-perfil')
        .should('have.text', perfil);
}

function tabelaLotes() {
    return cy.get(
        'table[aria-label="Lotes do talhão"]',
    );
}

function localizarLote(codigo) {
    return tabelaLotes()
        .contains('tbody tr', codigo);
}

function verificarLote(lote) {
    localizarLote(lote.codigo)
        .should('be.visible')
        .within(() => {

            cy.get('td[data-label="Código do lote"]')
                .should(
                    'have.text',
                    lote.codigo,
                );

            cy.get('td[data-label="Data da colheita"]')
                .should(
                    'have.text',
                    formatarDataLote(
                        lote.dataColheita,
                    ),
                );

            cy.get('td[data-label="Quantidade"]')
                .should(
                    'have.text',
                    Number(lote.quantidade)
                        .toLocaleString('pt-BR', {
                            maximumFractionDigits: 2,
                        }),
                );

            cy.get('td[data-label="Situação"]')
                .should(
                    'contain.text',
                    lote.cancelado
                        ? 'Cancelado'
                        : 'Ativo',
                );
        });
}

// Contexto de autenticação.

Given(
    'que existe um Gestor autenticado para os testes de lotes',
    () => {
        autenticarPerfilLotes('Gestor');
    },
);

Given(
    'alterno para o perfil Operador nos testes de lotes',
    () => {
        autenticarPerfilLotes('Operador');
    },
);

// Preparação dos dados.

Given(
    'que existe um talhão com três lotes de colheitas',
    () => {
        criarTalhaoLotes().then((talhao) => {

            cy.wrap(talhao)
                .as('talhaoLotes', {
                    type: 'static',
                });

            prepararTresLotes(talhao.id)
                .then((lotes) => {

                    cy.wrap(lotes)
                        .as('lotesTeste', {
                            type: 'static',
                        });
                });
        });
    },
);

Given(
    'existe um lote pertencente a outro talhão',
    () => {
        criarTalhaoLotes().then((talhao) => {

            registrarColheitaLote(
                talhao.id,
                dataRelativa(-3),
                400,
            ).then((lote) => {

                cy.wrap(lote)
                    .as('loteOutroTalhao', {
                        type: 'static',
                    });
            });
        });
    },
);

Given(
    'que existe um talhão sem lotes',
    () => {
        criarTalhaoLotes().then((talhao) => {

            cy.wrap(talhao)
                .as('talhaoLotes', {
                    type: 'static',
                });
        });
    },
);

// Navegação.

When(
    'acesso a listagem de lotes do talhão de teste',
    () => {
        cy.get('@talhaoLotes').then((talhao) => {

            cy.intercept({
                method: 'GET',
                pathname: '/talhoes',
            }).as('carregarTalhoesLotes');

            cy.get('#app-menu')
                .contains('a', /^Talhões$/)
                .click();

            cy.wait('@carregarTalhoesLotes')
                .its('response.statusCode')
                .should('eq', 200);

            cy.intercept({
                method: 'GET',
                pathname: `/talhoes/${talhao.id}`,
            }).as('carregarTalhaoLotes');

            cy.intercept({
                method: 'GET',
                pathname: '/lotes',
            }).as('carregarLotes');

            cy.get(
                `a[aria-label="Ver lotes do talhão ${talhao.codigo}"]`,
            )
                .should('be.visible')
                .click();

            cy.wait('@carregarTalhaoLotes')
                .its('response.statusCode')
                .should('eq', 200);

            cy.wait('@carregarLotes')
                .its('response.statusCode')
                .should('eq', 200);

            cy.location('pathname')
                .should(
                    'eq',
                    `/rastreabilidade/talhao/${talhao.id}`,
                );

            cy.contains(
                'h1',
                `Lotes do talhão ${talhao.codigo}`,
            ).should('be.visible');
        });
    },
);

// Filtros.

When(
    'filtro os lotes pelas datas dos dois registros mais recentes',
    () => {
        cy.get('@lotesTeste').then((lotes) => {

            const recente = lotes[0];
            const intermediario = lotes[1];

            cy.intercept({
                method: 'GET',
                pathname: '/lotes',
                query: {
                    dataInicial: intermediario.dataColheita,
                    dataFinal: recente.dataColheita,
                },
            }).as('filtrarLotes');

            cy.get('#lote-data-inicial')
                .clear()
                .type(intermediario.dataColheita);

            cy.get('#lote-data-final')
                .clear()
                .type(recente.dataColheita);

            cy.contains(
                'button',
                /^Aplicar filtros$/,
            ).click();

            cy.wait('@filtrarLotes')
                .then(({ request, response }) => {

                    expect(response.statusCode)
                        .to.equal(200);

                    expect(request.query.dataInicial)
                        .to.equal(
                        intermediario.dataColheita,
                    );

                    expect(request.query.dataFinal)
                        .to.equal(
                        recente.dataColheita,
                    );

                    expect(response.body)
                        .to.have.length(2);

                    expect(
                        response.body.map(
                            (lote) => lote.codigo,
                        ),
                    ).to.deep.equal([
                        recente.codigo,
                        intermediario.codigo,
                    ]);
                });
        });
    },
);

When(
    'limpo os filtros de lotes',
    () => {

        cy.get('@talhaoLotes').then((talhao) => {

            cy.intercept(
                {
                    method: 'GET',
                    pathname: '/lotes',
                },
                (req) => {

                    const params = new URL(
                        req.url,
                    ).searchParams;

                    if (
                        params.get('talhaoId') ===
                        String(talhao.id) &&
                        !params.has('dataInicial') &&
                        !params.has('dataFinal')
                    ) {
                        req.alias = 'limparFiltrosLotes';
                    }
                },
            );

            cy.contains(
                'button',
                /^Limpar filtros$/,
            ).click();

            cy.wait('@limparFiltrosLotes')
                .then(({ request, response }) => {

                    expect(response.statusCode)
                        .to.equal(200);

                    expect(request.query)
                        .not.to.have.property(
                        'dataInicial',
                    );

                    expect(request.query)
                        .not.to.have.property(
                        'dataFinal',
                    );

                    expect(response.body)
                        .to.have.length(3);
                });

            cy.get('#lote-data-inicial')
                .should('have.value', '');

            cy.get('#lote-data-final')
                .should('have.value', '');
        });
    },
);

When(
    'informo um período inválido para os lotes',
    () => {

        tabelaLotes()
            .find('tbody tr')
            .should('have.length', 3);

        cy.get('#lote-data-inicial')
            .clear()
            .type(dataRelativa(-1));

        cy.get('#lote-data-final')
            .clear()
            .type(dataRelativa(-10));

        cy.get('@carregarLotes.all')
            .then((requisicoes) => {

                cy.wrap(requisicoes.length)
                    .as(
                        'quantidadeRequisicoesAntes',
                        { type: 'static' },
                    );
            });

        cy.contains(
            'button',
            /^Aplicar filtros$/,
        ).click();
    },
);

// Verificações da listagem.

Then(
    'os três lotes devem aparecer com seus dados e situação',
    () => {
        cy.get('@lotesTeste').then((lotes) => {

            tabelaLotes()
                .find('tbody tr')
                .should('have.length', 3);

            lotes.forEach(verificarLote);

            tabelaLotes()
                .find('tbody tr')
                .first()
                .should(
                    'contain.text',
                    lotes[0].codigo,
                );
        });
    },
);

Then(
    'o lote do outro talhão não deve aparecer',
    () => {
        cy.get('@loteOutroTalhao').then((lote) => {

            tabelaLotes()
                .should(
                    'not.contain.text',
                    lote.codigo,
                );
        });
    },
);

Then(
    'somente os dois lotes mais recentes devem aparecer',
    () => {
        cy.get('@lotesTeste').then((lotes) => {

            tabelaLotes()
                .find('tbody tr')
                .should('have.length', 2);

            verificarLote(lotes[0]);
            verificarLote(lotes[1]);

            tabelaLotes()
                .should(
                    'not.contain.text',
                    lotes[2].codigo,
                );
        });
    },
);

Then(
    'devo ser informado de que o talhão não possui lotes',
    () => {
        cy.contains(
            'Não há lotes registrados neste talhão.',
        ).should('be.visible');

        cy.get(
            'table[aria-label="Lotes do talhão"]',
        ).should('not.exist');
    },
);

Then(
    'o sistema deve informar que o período de lotes é inválido',
    () => {

        cy.get('#lote-erro-periodo')
            .should('be.visible')
            .and(
                'contain.text',
                'Período inválido',
            );

        cy.get('#lote-data-inicial')
            .should(
                'have.attr',
                'aria-invalid',
                'true',
            );

        cy.get('#lote-data-final')
            .should(
                'have.attr',
                'aria-invalid',
                'true',
            );

        // O período inválido não deve gerar
        // uma nova requisição de listagem.
        cy.get('@quantidadeRequisicoesAntes')
            .then((quantidadeAntes) => {

                cy.get('@carregarLotes.all')
                    .should(
                        'have.length',
                        quantidadeAntes,
                    );
            });
    },
);

// Consulta detalhada.

When(
    'acesso os detalhes do lote mais recente',
    () => {
        cy.get('@lotesTeste').then((lotes) => {

            const lote = lotes[0];

            cy.intercept({
                method: 'GET',
                pathname: `/lotes/${lote.codigo}`,
            }).as('carregarDetalheLote');

            localizarLote(lote.codigo)
                .contains('a', 'Ver detalhes')
                .click();

            cy.wait('@carregarDetalheLote')
                .its('response.statusCode')
                .should('eq', 200);

            cy.location('pathname')
                .should(
                    'eq',
                    `/rastreabilidade/lote/${lote.codigo}`,
                );

            cy.wrap(lote)
                .as('loteSelecionado', {
                    type: 'static',
                });
        });
    },
);

Then(
    'devo visualizar os dados de rastreabilidade do lote',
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
                'Não há aplicações anteriores a esta colheita.',
            ).should('be.visible');

            cy.contains(
                'button',
                /Exportar relatório/i,
            ).should('not.exist');
        });
    },
);

// US-36: acesso ao histórico para cancelar a colheita.

When(
    'acesso o histórico do talhão para cancelar uma colheita',
    () => {
        cy.get('@talhaoLotes').then((talhao) => {

            cy.intercept({
                method: 'GET',
                pathname: '/talhoes',
            }).as('talhoesParaCancelamentoLote');

            cy.get('#app-menu')
                .contains('a', /^Talhões$/)
                .click();

            cy.wait('@talhoesParaCancelamentoLote')
                .its('response.statusCode')
                .should('eq', 200);

            cy.intercept({
                method: 'GET',
                pathname: `/talhoes/${talhao.id}`,
            }).as('talhaoParaCancelamentoLote');

            cy.intercept({
                method: 'GET',
                pathname: `/talhoes/${talhao.id}/historico`,
            }).as('historicoParaCancelamentoLote');

            cy.get(
                `a[aria-label="Ver histórico do talhão ${talhao.codigo}"]`,
            )
                .should('be.visible')
                .click();

            cy.wait('@talhaoParaCancelamentoLote')
                .its('response.statusCode')
                .should('eq', 200);

            cy.wait('@historicoParaCancelamentoLote')
                .its('response.statusCode')
                .should('eq', 200);

            cy.location('pathname')
                .should(
                    'eq',
                    `/talhoes/${talhao.id}/historico`,
                );
        });
    },
);

When(
    'cancelo a colheita do lote mais recente pela interface',
    () => {
        cy.get('@lotesTeste').then((lotes) => {

            const lote = lotes[0];

            cy.intercept({
                method: 'PATCH',
                pathname:
                    `/colheitas/${lote.colheitaId}/cancelamento`,
            }).as('cancelarColheitaDoLote');

            cy.contains(
                'tbody tr',
                formatarDataLote(lote.dataColheita),
            )
                .should('be.visible')
                .within(() => {

                    cy.contains(
                        'button',
                        /^Cancelar$/,
                    ).click();
                });

            cy.get('#cancelamento-motivo')
                .should('be.visible')
                .clear()
                .type(MOTIVO_CANCELAMENTO_LOTE);

            cy.contains(
                'button[type="submit"]',
                /^Cancelar colheita$/,
            )
                .should('be.visible')
                .and('be.enabled')
                .click();

            cy.wait('@cancelarColheitaDoLote')
                .then(({ request, response }) => {

                    expect(request.body.motivo)
                        .to.equal(
                        MOTIVO_CANCELAMENTO_LOTE,
                    );

                    expect(response.statusCode)
                        .to.equal(200);

                    expect(response.body.cancelada)
                        .to.equal(true);
                });

            consultarLoteApi(lote.codigo)
                .then((persistido) => {

                    expect(persistido.cancelado)
                        .to.equal(true);

                    expect(persistido.motivoCancelamento)
                        .to.equal(
                        MOTIVO_CANCELAMENTO_LOTE,
                    );
                });
        });
    },
);

Given(
    'que a colheita do lote mais recente está cancelada',
    () => {
        cy.get('@lotesTeste').then((lotes) => {

            const lote = lotes[0];

            cancelarColheitaLote(
                lote.colheitaId,
                MOTIVO_CANCELAMENTO_LOTE,
            ).then((colheita) => {

                expect(colheita.cancelada)
                    .to.equal(true);
            });

            consultarLoteApi(lote.codigo)
                .then((persistido) => {

                    expect(persistido.cancelado)
                        .to.equal(true);

                    expect(persistido.motivoCancelamento)
                        .to.equal(
                        MOTIVO_CANCELAMENTO_LOTE,
                    );
                });
        });
    },
);

Then(
    'o lote correspondente deve aparecer como cancelado',
    () => {
        cy.get('@lotesTeste').then((lotes) => {

            const lote = lotes[0];

            verificarLote({
                ...lote,
                cancelado: true,
            });

            localizarLote(lote.codigo)
                .find('.estado-lote')
                .should(
                    'have.class',
                    'estado-lote--cancelado',
                )
                .and('contain.text', 'Cancelado')
                .find('svg')
                .should('be.visible');
        });
    },
);

Then(
    'os demais lotes devem permanecer ativos',
    () => {
        cy.get('@lotesTeste').then((lotes) => {

            tabelaLotes()
                .find('tbody tr')
                .should('have.length', 3);

            lotes.slice(1).forEach((lote) => {

                verificarLote(lote);

                consultarLoteApi(lote.codigo)
                    .then((persistido) => {

                        expect(persistido.cancelado)
                            .to.equal(false);

                        expect(
                            persistido.motivoCancelamento,
                        ).to.equal(null);
                    });
            });
        });
    },
);

Then(
    'devo visualizar a situação e o motivo do cancelamento do lote',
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
                            'have.class',
                            'estado-lote--cancelado',
                        )
                        .and(
                            'contain.text',
                            'Cancelado',
                        );
                });

            cy.get('.lote-cancelamento')
                .should('be.visible')
                .within(() => {

                    cy.contains('Lote cancelado')
                        .should('be.visible');

                    cy.contains(
                        'Motivo do cancelamento:',
                    ).should('be.visible');

                    cy.contains(
                        MOTIVO_CANCELAMENTO_LOTE,
                    ).should('be.visible');
                });

            cy.contains(
                'h2',
                'Aplicações anteriores à colheita',
            ).should('be.visible');

            cy.contains(
                'h2',
                'Aplicações canceladas',
            ).should('be.visible');
        });
    },
);

Then(
    'o lote deve permanecer preservado no backend',
    () => {
        cy.get('@loteSelecionado').then((original) => {

            consultarLoteApi(original.codigo)
                .then((persistido) => {

                    expect(persistido.id)
                        .to.equal(original.id);

                    expect(persistido.codigo)
                        .to.equal(original.codigo);

                    expect(persistido.colheitaId)
                        .to.equal(original.colheitaId);

                    expect(persistido.talhaoId)
                        .to.equal(original.talhaoId);

                    expect(persistido.dataColheita)
                        .to.equal(original.dataColheita);

                    expect(Number(persistido.quantidade))
                        .to.equal(
                        Number(original.quantidade),
                    );

                    expect(persistido.cancelado)
                        .to.equal(true);

                    expect(persistido.motivoCancelamento)
                        .to.equal(
                        MOTIVO_CANCELAMENTO_LOTE,
                    );

                    expect(persistido.aplicacoes)
                        .to.be.an('array');

                    expect(
                        persistido.aplicacoesCanceladas,
                    ).to.be.an('array');
                });
        });
    },
);

Then(
    'não deve existir uma ação para reativar o lote',
    () => {
        cy.get('.lote-resumo')
            .should('be.visible');

        cy.contains(
            'button',
            /reativar/i,
        ).should('not.exist');

        cy.contains(
            'a',
            /reativar/i,
        ).should('not.exist');
    },
);

Then(
    'não devo visualizar a opção de exportar o relatório',
    () => {
        cy.contains(
            'button',
            /exportar relatório/i,
        ).should('not.exist');
    },
);

// US-37: exportação do relatório de rastreabilidade.

When(
    'solicito a exportação do relatório do lote',
    () => {
        cy.get('@loteSelecionado').then((lote) => {

            cy.intercept({
                method: 'GET',
                pathname: `/lotes/${lote.codigo}/relatorio`,
            }).as('exportarRelatorioLote');

            cy.contains(
                'button',
                /^Exportar relatório \(PDF\)$/,
            )
                .should('be.visible')
                .and('be.enabled')
                .click();
        });
    },
);

Then(
    'a API deve retornar o relatório em PDF',
    () => {
        cy.get('@loteSelecionado').then((lote) => {

            const nomeArquivo =
                `agrosafe-lote-${lote.codigo}.pdf`;

            cy.wait('@exportarRelatorioLote')
                .then(({ response }) => {

                    expect(response.statusCode)
                        .to.equal(200);

                    expect(
                        response.headers['content-type'],
                    ).to.include('application/pdf');

                    expect(
                        response.headers['content-disposition'],
                    ).to.include('attachment');

                    expect(
                        response.headers['content-disposition'],
                    ).to.include(nomeArquivo);

                    expect(
                        response.headers['cache-control'],
                    ).to.equal('no-store');
                });

            cy.contains(
                'Download do relatório iniciado.',
            ).should('be.visible');

            cy.contains(
                'button',
                /^Exportar relatório \(PDF\)$/,
            ).should('be.enabled');
        });
    },
);

Then(
    'o arquivo PDF do lote deve ser baixado pelo navegador',
    () => {
        cy.get('@loteSelecionado').then((lote) => {

            const nomeArquivo =
                `agrosafe-lote-${lote.codigo}.pdf`;

            const pastaDownloads =
                Cypress.config('downloadsFolder');

            const caminho =
                `${pastaDownloads}/${nomeArquivo}`;

            cy.readFile(caminho, null, {
                timeout: 15000,
            }).should((arquivo) => {

                expect(arquivo.length)
                    .to.be.greaterThan(0);

                const assinatura = arquivo
                    .subarray(0, 5)
                    .toString('ascii');

                expect(assinatura)
                    .to.equal('%PDF-');

                const finalArquivo = arquivo
                    .subarray(-1024)
                    .toString('ascii');

                expect(finalArquivo)
                    .to.include('%%EOF');
            });
        });
    },
);

Then(
    'a API deve impedir a exportação pelo Operador',
    () => {
        cy.get('@loteSelecionado').then((lote) => {

            cy.request({
                method: 'GET',
                url: `/lotes/${lote.codigo}/relatorio`,

                headers: {
                    Accept:
                        'application/pdf, application/problem+json',
                },

                failOnStatusCode: false,
                followRedirect: false,
            }).then(({ status, headers }) => {

                expect(status).to.equal(403);

                expect(headers['content-type'] ?? '')
                    .not.to.include('application/pdf');
            });
        });
    },
);

When(
    'encerro a sessão para os testes de exportação',
    () => {

        cy.request({
            method: 'POST',
            url: '/api/auth/logout',
        }).then(({ status }) => {

            expect(status).to.be.oneOf([200, 204]);
        });

        cy.clearCookies();

        cy.clearLocalStorage();
    },
);

Then(
    'a API deve impedir a exportação sem autenticação',
    () => {
        cy.get('@lotesTeste').then((lotes) => {

            const lote = lotes[0];

            cy.request({
                method: 'GET',
                url: `/lotes/${lote.codigo}/relatorio`,

                headers: {
                    Accept:
                        'application/pdf, application/problem+json',
                },

                failOnStatusCode: false,
                followRedirect: false,
            }).then(({ status, headers }) => {

                expect(status).to.equal(401);

                expect(headers['content-type'] ?? '')
                    .not.to.include('application/pdf');
            });
        });
    },
);