import {
    Given,
    When,
    Then,
} from '@badeball/cypress-cucumber-preprocessor';

import {
    criarTalhao,
    criarDefensivo,
    criarAplicacao,
    criarColheita,
} from '../helpers/api.js';

import {
    identificadorUnico,
} from '../helpers/dadosTeste.js';

import {
    dataRelativa,
} from '../helpers/datas.js';

const SENHA_TESTE = 'Senha@123';

// ---------------------------------------------------------
// Funções auxiliares
// ---------------------------------------------------------

function criarUsuarioUS31(perfil = 'OPERADOR') {
    const identificador = identificadorUnico('E2E-US31');

    const dados = {
        nome: identificador,
        email: `${identificador.toLowerCase()}@agrosafe.test`,
        senha: SENHA_TESTE,
        perfil,
    };

    return cy.request({
        method: 'POST',
        url: '/usuarios',
        body: dados,
        log: false,
    }).then(({ status, body }) => {
        expect(status).to.equal(201);
        expect(body.id).to.exist;
        expect(body.ativo).to.equal(true);

        return body;
    });
}

function consultarUsuarioUS31(id) {
    return cy.request({
        method: 'GET',
        url: '/usuarios',
    }).then(({ status, body }) => {
        expect(status).to.equal(200);

        const usuario = body.find(
            (item) => item.id === id
        );

        expect(usuario, 'Usuário encontrado').to.exist;

        return usuario;
    });
}

function desativarPelaApi(id) {
    return cy.request({
        method: 'PATCH',
        url: `/usuarios/${id}/desativacao`,
    }).then(({ status, body }) => {
        expect(status).to.equal(200);
        expect(body.id).to.equal(id);
        expect(body.ativo).to.equal(false);

        return body;
    });
}

function logarUsuarioUS31(usuario) {
    cy.clearCookies();
    cy.clearLocalStorage();

    return cy.request({
        method: 'POST',
        url: '/api/auth/login',
        body: {
            email: usuario.email,
            senha: SENHA_TESTE,
        },
        log: false,
    }).then(({ status, body }) => {
        expect(status).to.equal(200);
        expect(body.id).to.equal(usuario.id);

        return body;
    });
}

function guardarSessao(alias) {
    return cy.getCookie('JSESSIONID', {
        log: false,
    }).then((cookie) => {
        expect(cookie, 'Cookie da sessão').to.exist;

        return cy.wrap(cookie.value, {
            log: false,
        }).as(alias);
    });
}

function restaurarSessao(alias) {
    cy.clearCookies();

    return cy.get(`@${alias}`).then((valor) => {
        return cy.setCookie('JSESSIONID', valor, {
            log: false,
        });
    });
}

function linhaUsuario(usuario) {
    return cy.contains(
        '.app-conteudo tbody tr',
        usuario.email
    ).should('be.visible');
}

// ---------------------------------------------------------
// Given - Dado que
// ---------------------------------------------------------

Given(
    'que existe um Operador de teste para a US-31',
    () => {
        criarUsuarioUS31('OPERADOR')
            .as('operadorUS31');
    }
);

Given(
    'que o Operador da US-31 foi desativado pela API',
    () => {
        cy.get('@operadorUS31').then((usuario) => {
            desativarPelaApi(usuario.id);
        });
    }
);

Given(
    'que estou autenticado como um Gestor exclusivo da US-31',
    () => {
        criarUsuarioUS31('GESTOR')
            .as('gestorUS31')
            .then((usuario) => {
                return logarUsuarioUS31(usuario);
            });

        cy.visit('/');

        cy.contains('h1', 'Painel de talhões')
            .should('be.visible');
    }
);

Given(
    'que o Operador da US-31 possui uma sessão ativa',
    () => {
        // Preserva a sessão original do Gestor.
        guardarSessao('sessaoGestorUS31');

        cy.get('@operadorUS31').then((usuario) => {
            return logarUsuarioUS31(usuario);
        });

        // Confirma que o Operador possui acesso.
        cy.request('/talhoes')
            .its('status')
            .should('eq', 200);

        // Guarda a sessão que deverá ser invalidada.
        guardarSessao('sessaoOperadorUS31');
    }
);

Given(
    'que o Operador da US-31 possui aplicação e colheita registradas',
    () => {
        criarTalhao().as('talhaoUS31');

        criarDefensivo({
            diasCarencia: 5,
        }).as('defensivoUS31');

        guardarSessao('sessaoGestorUS31');

        cy.get('@operadorUS31').then((usuario) => {
            return logarUsuarioUS31(usuario);
        });

        cy.get('@talhaoUS31').then((talhao) => {
            cy.get('@defensivoUS31').then((defensivo) => {
                criarAplicacao({
                    talhaoId: talhao.id,
                    defensivoId: defensivo.id,
                    dataAplicacao: dataRelativa(-20),
                }).as('aplicacaoUS31');

                criarColheita({
                    talhaoId: talhao.id,
                    dataColheita: dataRelativa(0),
                    quantidade: 500,
                }).as('colheitaUS31');
            });
        });

        // Retorna à sessão do Gestor sem desativar o Operador.
        restaurarSessao('sessaoGestorUS31');

        cy.get('@talhaoUS31').then((talhao) => {
            cy.get('@operadorUS31').then((usuario) => {
                cy.request(`/talhoes/${talhao.id}/historico`)
                    .then(({ status, body }) => {
                        expect(status).to.equal(200);
                        expect(body).to.have.length(2);

                        expect(body.map((item) => item.tipo))
                            .to.have.members([
                            'APLICACAO',
                            'COLHEITA',
                        ]);

                        body.forEach((item) => {
                            expect(item.autorRegistro)
                                .to.equal(usuario.nome);
                        });

                        cy.wrap(body).as('historicoAntesUS31');
                    });
            });
        });

        cy.get('@colheitaUS31').then((colheita) => {
            cy.request(`/lotes/${colheita.loteCodigo}`)
                .then(({ status, body }) => {
                    expect(status).to.equal(200);
                    expect(body.colheitaId).to.equal(colheita.id);
                    expect(body.cancelado).to.equal(false);

                    cy.wrap(body).as('loteAntesUS31');
                });
        });

        cy.visit('/');

        cy.contains('h1', 'Painel de talhões')
            .should('be.visible');
    }
);

// ---------------------------------------------------------
// When - Quando
// ---------------------------------------------------------

When(
    'seleciono a desativação do Operador da US-31',
    () => {
        cy.get('@operadorUS31').then((usuario) => {
            cy.intercept(
                'PATCH',
                `**/usuarios/${usuario.id}/desativacao`
            ).as('desativacaoUS31');

            linhaUsuario(usuario).within(() => {
                cy.contains('button', /^Desativar$/)
                    .should('be.visible')
                    .click();
            });

            cy.contains('dialog h2', /^Desativar usuário\?$/)
                .should('be.visible');

            cy.get('dialog:visible')
                .should('contain.text', usuario.nome);
        });
    }
);

When(
    'confirmo a desativação do usuário',
    () => {
        cy.get('dialog:visible').within(() => {
            cy.contains('button', /^Desativar$/)
                .should('be.enabled')
                .click();
        });

        cy.wait('@desativacaoUS31')
            .then(({ response }) => {
                expect(response.statusCode).to.equal(200);
                expect(response.body.ativo).to.equal(false);
            });

        cy.get('dialog:visible')
            .should('not.exist');
    }
);

When(
    'cancelo a confirmação de desativação',
    () => {
        cy.get('dialog:visible').within(() => {
            cy.contains('button', /^Cancelar$/)
                .should('be.enabled')
                .click();
        });

        cy.get('dialog:visible')
            .should('not.exist');
    }
);

When(
    'tento entrar com as credenciais do Operador da US-31',
    () => {
        cy.request({
            method: 'POST',
            url: '/api/auth/logout',
        });

        cy.clearCookies();
        cy.clearLocalStorage();

        cy.visit('/login');

        cy.get('@operadorUS31').then((usuario) => {
            cy.get('#email')
                .should('be.visible')
                .clear()
                .type(usuario.email);

            cy.get('#senha')
                .clear()
                .type(SENHA_TESTE, {
                    log: false,
                });
        });

        // Alias reaproveitado pelo step de login inválido.
        cy.intercept(
            'POST',
            '**/api/auth/login'
        ).as('loginInvalido');

        cy.contains('button', /^Entrar$/)
            .should('be.enabled')
            .click();
    }
);

When(
    'o Gestor desativa o Operador e retorno à sessão anterior',
    () => {
        restaurarSessao('sessaoGestorUS31');

        cy.get('@operadorUS31').then((usuario) => {
            desativarPelaApi(usuario.id);
        });

        // Recupera exatamente o cookie anterior à desativação.
        restaurarSessao('sessaoOperadorUS31');
    }
);

When(
    'outro Operador tenta desativar o usuário da US-31',
    () => {
        guardarSessao('sessaoGestorUS31');

        criarUsuarioUS31('OPERADOR')
            .then((usuario) => {
                return logarUsuarioUS31(usuario);
            });

        cy.get('@operadorUS31').then((usuario) => {
            cy.request({
                method: 'PATCH',
                url: `/usuarios/${usuario.id}/desativacao`,
                failOnStatusCode: false,
            }).as('tentativaOperadorUS31');
        });
    }
);

// ---------------------------------------------------------
// Then - Então
// ---------------------------------------------------------

Then(
    'devo visualizar a confirmação de desativação',
    () => {
        cy.contains(
            'Usuário desativado com sucesso.'
        ).should('be.visible');
    }
);

Then(
    'o Operador da US-31 deve aparecer como inativo',
    () => {
        cy.get('@operadorUS31').then((usuario) => {
            linhaUsuario(usuario).within(() => {
                cy.get('.badge')
                    .should('have.text', 'Inativo');
            });
        });
    }
);

Then(
    'o cadastro do Operador da US-31 deve permanecer no backend',
    () => {
        cy.get('@operadorUS31').then((usuario) => {
            consultarUsuarioUS31(usuario.id)
                .then((atual) => {
                    expect(atual.id).to.equal(usuario.id);
                    expect(atual.nome).to.equal(usuario.nome);
                    expect(atual.email).to.equal(usuario.email);
                    expect(atual.perfil).to.equal(usuario.perfil);
                    expect(atual.ativo).to.equal(false);
                });
        });
    }
);

Then(
    'o Operador da US-31 deve permanecer ativo',
    () => {
        cy.get('@desativacaoUS31.all')
            .should('have.length', 0);

        cy.get('@operadorUS31').then((usuario) => {
            linhaUsuario(usuario).within(() => {
                cy.get('.badge')
                    .should('have.text', 'Ativo');
            });

            consultarUsuarioUS31(usuario.id)
                .its('ativo')
                .should('eq', true);
        });
    }
);

Then(
    'não devem existir ações administrativas para o Operador inativo da US-31',
    () => {
        cy.get('@operadorUS31').then((usuario) => {
            linhaUsuario(usuario).within(() => {
                cy.contains('button', /^Editar$/)
                    .should('not.exist');

                cy.contains('button', /^Desativar$/)
                    .should('not.exist');

                cy.contains('button', /reativar|excluir/i)
                    .should('not.exist');
            });
        });
    }
);

Then(
    'não devo visualizar a opção de desativar minha conta',
    () => {
        cy.get('@gestorUS31').then((usuario) => {
            linhaUsuario(usuario).within(() => {
                cy.contains('button', /^Desativar$/)
                    .should('not.exist');

                cy.contains('button', /^Editar$/)
                    .should('be.visible');
            });
        });
    }
);

Then(
    'a tentativa de autodesativação pela API deve ser recusada',
    () => {
        cy.get('@gestorUS31').then((usuario) => {
            cy.request({
                method: 'PATCH',
                url: `/usuarios/${usuario.id}/desativacao`,
                failOnStatusCode: false,
            }).then(({ status, body }) => {
                expect(status).to.equal(409);

                expect(body.detail).to.equal(
                    'Não é possível desativar o próprio usuário.'
                );
            });

            consultarUsuarioUS31(usuario.id)
                .its('ativo')
                .should('eq', true);
        });
    }
);

Then(
    'a sessão anterior da US-31 deve ser rejeitada',
    () => {
        cy.intercept(
            'GET',
            '**/api/auth/me'
        ).as('sessaoRevogadaUS31');

        cy.visit('/');

        cy.wait('@sessaoRevogadaUS31')
            .its('response.statusCode')
            .should('eq', 401);
    }
);

Then(
    'a tentativa de desativação pelo Operador deve ser recusada',
    () => {
        cy.get('@tentativaOperadorUS31')
            .its('status')
            .should('eq', 403);
    }
);

Then(
    'o cadastro alvo deve permanecer ativo',
    () => {
        restaurarSessao('sessaoGestorUS31');

        cy.get('@operadorUS31').then((usuario) => {
            consultarUsuarioUS31(usuario.id)
                .its('ativo')
                .should('eq', true);
        });
    }
);

Then(
    'o histórico e o lote do Operador da US-31 devem permanecer preservados',
    () => {
        cy.get('@talhaoUS31').then((talhao) => {
            cy.get('@historicoAntesUS31').then((antes) => {
                cy.request(`/talhoes/${talhao.id}/historico`)
                    .then(({ status, body }) => {
                        expect(status).to.equal(200);
                        expect(body).to.deep.equal(antes);
                    });
            });
        });

        cy.get('@colheitaUS31').then((colheita) => {
            cy.get('@loteAntesUS31').then((antes) => {
                cy.request(`/lotes/${colheita.loteCodigo}`)
                    .then(({ status, body }) => {
                        expect(status).to.equal(200);
                        expect(body).to.deep.equal(antes);
                    });
            });
        });
    }
);