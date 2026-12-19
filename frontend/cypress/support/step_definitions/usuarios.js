import {
    When,
    Then,
} from '@badeball/cypress-cucumber-preprocessor';

// ---------------------------------------------------------
// When - Quando
// ---------------------------------------------------------

When('acesso a listagem de usuários', () => {

    cy.intercept(
        'GET',
        '/usuarios'
    ).as('carregarUsuarios');

    cy.get('.app-menu')
        .find('a[href="/gestao/usuarios"]')
        .should('be.visible')
        .click();

    cy.location('pathname')
        .should('eq', '/gestao/usuarios');

    cy.wait('@carregarUsuarios')
        .its('response.statusCode')
        .should('eq', 200);

    cy.contains('h1', /^Usuários$/)
        .should('be.visible');
});

When(
    'tento acessar a listagem de usuários pelo endereço',
    () => {

        cy.visit('/gestao/usuarios');
    }
);

// ---------------------------------------------------------
// Then - Então
// ---------------------------------------------------------

Then(
    'devo visualizar o usuário {string} com perfil {string} e situação {string}',
    (email, perfil, situacao) => {

        cy.contains('.app-conteudo tr', email)
            .should('be.visible')
            .within(() => {

                cy.get('td[data-label="Perfil"]')
                    .should('have.text', perfil);

                cy.contains('.badge', situacao)
                    .should('be.visible');
            });
    }
);

Then('a listagem de usuários não deve exibir senha', () => {

    cy.get('.app-conteudo table')
        .should('be.visible')
        .invoke('text')
        .should('not.match', /senha|hash/i);
});

Then(
    'não devo visualizar o item de menu {string}',
    (rotulo) => {

        cy.get('.app-menu')
            .contains('a', new RegExp(`^${rotulo}$`))
            .should('not.exist');
    }
);