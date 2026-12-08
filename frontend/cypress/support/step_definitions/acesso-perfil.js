
import {
    When,
    Then,
} from '@badeball/cypress-cucumber-preprocessor';

// ---------------------------------------------------------
// Funções auxiliares
// ---------------------------------------------------------

function acessarListagem(rota, titulo) {

    cy.intercept(
        'GET',
        rota
    ).as('carregarListagem');

    cy.get('.app-menu')
        .find(`a[href="${rota}"]`)
        .should('be.visible')
        .click();

    cy.location('pathname')
        .should('eq', rota);

    cy.wait('@carregarListagem')
        .its('response.statusCode')
        .should('eq', 200);

    cy.contains('h1', titulo)
        .should('be.visible');

    cy.get('.app-conteudo .card')
        .should('be.visible');
}

// ---------------------------------------------------------
// When - Quando
// ---------------------------------------------------------

When('acesso a listagem de talhões', () => {

    acessarListagem('/talhoes', 'Talhões');
});

When('acesso a listagem de defensivos', () => {

    acessarListagem('/defensivos', 'Defensivos');
});

When('clico na opção {string}', (opcao) => {

    cy.contains(
        '.app-conteudo button',
        opcao
    )
        .should('be.visible')
        .and('be.enabled')
        .click();
});

// ---------------------------------------------------------
// Then - Então
// ---------------------------------------------------------

Then('devo visualizar a opção {string}', (opcao) => {

    cy.contains(
        '.app-conteudo button',
        opcao
    )
        .should('be.visible')
        .and('be.enabled');
});

Then(
    'devo visualizar o formulário de cadastro de talhão',
    () => {

        cy.get('dialog[open]')
            .should('be.visible')
            .within(() => {

                cy.contains('h2', 'Novo talhão')
                    .should('be.visible');

                cy.get('form')
                    .should('be.visible');

                cy.contains('button', /^Salvar$/)
                    .should('be.visible')
                    .and('be.enabled');
            });
    }
);

Then(
    'devo visualizar o formulário de cadastro de defensivo',
    () => {

        cy.get('dialog[open]')
            .should('be.visible')
            .within(() => {

                cy.contains('h2', 'Novo defensivo')
                    .should('be.visible');

                cy.get('#defensivo-nome')
                    .should('be.visible');

                cy.get('#defensivo-principio')
                    .should('be.visible');

                cy.get('#defensivo-carencia')
                    .should('be.visible');

                cy.contains('button', /^Salvar$/)
                    .should('be.visible')
                    .and('be.enabled');
            });
    }
);

Then('devo visualizar a listagem de talhões', () => {

    cy.contains('h1', /^Talhões$/)
        .should('be.visible');

    cy.get('.app-conteudo .card')
        .should('be.visible');
});

Then('devo visualizar a listagem de defensivos', () => {

    cy.contains('h1', /^Defensivos$/)
        .should('be.visible');

    cy.get('.app-conteudo .card')
        .should('be.visible');
});

Then(
    'não devo visualizar a opção {string}',
    (opcao) => {

        cy.contains(
            '.app-conteudo button',
            opcao
        )
            .should('not.exist');
    }
);

Then(
    'não devo visualizar ações de edição ou exclusão',
    () => {

        cy.contains(
            '.app-conteudo button',
            /^Editar$/
        )
            .should('not.exist');

        cy.contains(
            '.app-conteudo button',
            /^Excluir$/
        )
            .should('not.exist');
    }
);

Then(
    'devo visualizar a mensagem de acesso restrito ao Gestor',
    () => {

        cy.get('.app-conteudo .ro')
            .should('be.visible')
            .and('contain.text', 'Operador')
            .and('contain.text', 'Gestor');
    }
);

Then(
    'devo visualizar o talhão criado para o teste',
    () => {

        cy.get('@talhaoTeste')
            .then((talhao) => {

                cy.contains(
                    '.app-conteudo',
                    talhao.codigo
                )
                    .should('be.visible');
            });
    }
);

Then(
    'devo visualizar o defensivo criado para o teste',
    () => {

        cy.get('@defensivoTeste')
            .then((defensivo) => {

                cy.contains(
                    '.app-conteudo',
                    defensivo.nomeComercial
                )
                    .should('be.visible');
            });
    }
);