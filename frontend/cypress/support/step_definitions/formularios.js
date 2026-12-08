import {
    When,
    Then,
} from '@badeball/cypress-cucumber-preprocessor';

When('confirmo o cadastro', () => {

    cy.get('dialog[open]')
        .contains('button', /^Salvar$/)
        .should('be.visible')
        .and('be.enabled')
        .click();
});

Then('o formulário deve permanecer aberto', () => {

    cy.get('dialog[open]')
        .should('be.visible');
});

Then('o formulário deve ser fechado', () => {

    cy.get('dialog[open]')
        .should('not.exist');
});

Then(
    'devo visualizar a mensagem de validação {string}',
    (mensagem) => {

        cy.get('dialog[open]')
            .contains('.err', mensagem)
            .should('be.visible');
    }
);

Then(
    'devo visualizar a mensagem de sucesso {string}',
    (mensagem) => {

        cy.contains('.avisos .aviso', mensagem)
            .should('be.visible');
    }
);