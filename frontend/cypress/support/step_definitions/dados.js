import {
    Given,
} from '@badeball/cypress-cucumber-preprocessor';

import {
    criarTalhao,
    criarDefensivo,
} from '../helpers/api.js';

Given('que existe um talhão cadastrado', () => {

    criarTalhao()
        .as('talhaoTeste', {
            type: 'static',
        });
});

Given('que existe um defensivo cadastrado', () => {

    criarDefensivo()
        .as('defensivoTeste', {
            type: 'static',
        });
});

Given(
    'que existe um defensivo com carência de {int} dias',
    (dias) => {

        criarDefensivo({
            diasCarencia: dias,
        })
            .as('defensivoTeste', {
                type: 'static',
            });
    }
);

Given('que existe um talhão livre para colheita', () => {

    criarTalhao()
        .then((talhao) => {

            expect(talhao.estado)
                .to.equal('LIVRE');

            return talhao;
        })
        .as('talhaoTeste', {
            type: 'static',
        });
});