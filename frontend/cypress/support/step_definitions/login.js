
import {
    Given,
    When,
    Then,
} from '@badeball/cypress-cucumber-preprocessor';

// ---------------------------------------------------------
// Funções auxiliares
// ---------------------------------------------------------

function abrirLogin() {

    cy.visit('/login');

    cy.get('#email')
        .should('be.visible');

    cy.get('#senha')
        .should('be.visible');
}

function selecionarContaDemo(perfil) {

    cy.contains('.demo button', perfil)
        .should('be.visible')
        .click();
}

function realizarLogin() {

    // Intercepta a requisição apenas para observá-la.
    // A resposta continua vindo do backend real.
    cy.intercept(
        'POST',
        '**/api/auth/login'
    ).as('login');

    cy.contains('button', /^Entrar$/)
        .should('be.enabled')
        .click();

    cy.wait('@login')
        .its('response.statusCode')
        .should('eq', 200);
}

function verificarPainel() {

    cy.location('pathname')
        .should('eq', '/');

    cy.contains('h1', 'Painel de talhões')
        .should('be.visible');
}

// ---------------------------------------------------------
// Given - Dado que
// ---------------------------------------------------------

Given('que estou na página de login', () => {

    abrirLogin();
});

Given('que não estou autenticado', () => {

    cy.clearCookies();
    cy.clearLocalStorage();

    abrirLogin();
});

Given(
    'que estou autenticado como {word}',
    (perfil) => {

        cy.request({
            method: 'POST',
            url: '/api/auth/logout',
        });

        cy.clearCookies();
        cy.clearLocalStorage();

        abrirLogin();

        selecionarContaDemo(perfil);

        realizarLogin();

        verificarPainel();

        cy.get('.app-usuario-perfil')
            .should('be.visible')
            .and('have.text', perfil);
    }
);

// ---------------------------------------------------------
// When - Quando
// ---------------------------------------------------------

When(
    'utilizo a conta de demonstração {string}',
    (perfil) => {

        selecionarContaDemo(perfil);
    }
);

When('clico no botão Entrar', () => {

    realizarLogin();
});

When('tento acessar uma rota protegida', () => {
    cy.visit('/');
});

When('clico no botão Sair', () => {

    cy.intercept(
        'POST',
        '**/api/auth/logout'
    ).as('logout');

    cy.contains('button', /^Sair$/)
        .should('be.visible')
        .click();

    cy.wait('@logout')
        .its('response.statusCode')
        .should('be.oneOf', [200, 204]);
});

When('informo o e-mail {string}', (email) => {

    cy.get('#email').clear();

    if (email !== '') {
        cy.get('#email').type(email);
    }
});

When('informo a senha {string}', (senha) => {

    cy.get('#senha').clear();

    if (senha !== '') {
        cy.get('#senha').type(senha, {
            log: false,
        });
    }
});

When('tento entrar com credenciais inválidas', () => {

    cy.intercept(
        'POST',
        '**/api/auth/login'
    ).as('loginInvalido');

    cy.contains('button', /^Entrar$/)
        .should('be.enabled')
        .click();
});

// ---------------------------------------------------------
// Then - Então
// ---------------------------------------------------------

Then('devo acessar o painel de talhões', () => {

    verificarPainel();
});

Then(
    'devo estar autenticado com o perfil {string}',
    (perfil) => {

        cy.get('.app-usuario-perfil')
            .should('be.visible')
            .and('have.text', perfil);

        cy.request('/api/auth/me')
            .its('body.perfil')
            .should('eq', perfil.toUpperCase());
    }
);

Then(
    'devo ser redirecionado para a página de login',
    () => {

        cy.location('pathname')
            .should('eq', '/login');

        cy.get('#email')
            .should('be.visible');

        cy.get('#senha')
            .should('be.visible');

        cy.request({
            method: 'GET',
            url: '/api/auth/me',
            failOnStatusCode: false,
        })
            .its('status')
            .should('eq', 401);
    }
);

Then('o login deve ser rejeitado', () => {

    cy.wait('@loginInvalido')
        .its('response.statusCode')
        .should('eq', 401);

    cy.get('[role="alert"]')
        .should('be.visible')
        .and('have.text', 'E-mail ou senha inválidos.');
});

Then('devo permanecer na página de login', () => {

    cy.location('pathname')
        .should('eq', '/login');

    cy.get('#email')
        .should('be.visible');

    cy.get('#senha')
        .should('be.visible');
});

Then('não devo possuir uma sessão autenticada', () => {

    cy.request({
        method: 'GET',
        url: '/api/auth/me',
        failOnStatusCode: false,
    })
        .its('status')
        .should('eq', 401);
});

Then(
    'o formulário não deve permitir o login incompleto',
    () => {

        cy.intercept(
            'POST',
            '**/api/auth/login'
        ).as('loginIncompleto');

        cy.contains('button', /^Entrar$/)
            .then(($botao) => {

                if ($botao.is(':disabled')) {

                    expect($botao).to.be.disabled;

                } else {

                    cy.wrap($botao).click();

                    cy.get('.err')
                        .filter(':visible')
                        .should(($elementos) => {

                            const mensagem =
                                $elementos.text().trim();

                            expect(mensagem).not.to.equal('');
                        });
                }
            });

        cy.get('@loginIncompleto.all')
            .should('have.length', 0);
    }
);