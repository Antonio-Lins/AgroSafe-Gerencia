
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

Given('que estou autenticado como Gestor', () => {

    abrirLogin();

    selecionarContaDemo('Gestor');

    realizarLogin();

    verificarPainel();
});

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