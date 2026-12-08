import {
    dadosTalhao,
    dadosDefensivo,
} from './dadosTeste.js';

export function criarTalhao(alteracoes = {}) {

    return dadosTalhao(alteracoes)
        .then((dados) => {

            return cy.request({
                method: 'POST',
                url: '/talhoes',
                body: dados,
            });
        })
        .then((resposta) => {

            expect(resposta.status).to.equal(201);

            expect(resposta.body)
                .to.have.property('id');

            return resposta.body;
        });
}

export function criarDefensivo(
    alteracoes = {},
    tipo = 'valido'
) {

    return dadosDefensivo(alteracoes, tipo)
        .then((dados) => {

            return cy.request({
                method: 'POST',
                url: '/defensivos',
                body: dados,
            });
        })
        .then((resposta) => {

            expect(resposta.status).to.equal(201);

            expect(resposta.body)
                .to.have.property('id');

            return resposta.body;
        });
}

export function consultarTalhao(id) {

    return cy.request({
        method: 'GET',
        url: `/talhoes/${id}`,
    })
        .then((resposta) => {

            expect(resposta.status).to.equal(200);

            return resposta.body;
        });
}

export function consultarDefensivo(id) {

    return cy.request({
        method: 'GET',
        url: `/defensivos/${id}`,
    })
        .then((resposta) => {

            expect(resposta.status).to.equal(200);

            return resposta.body;
        });
}

export function criarAplicacao(dados) {

    return cy.request({
        method: 'POST',
        url: '/aplicacoes',
        body: dados,
    })
        .then((resposta) => {

            expect(resposta.status)
                .to.equal(201);

            expect(resposta.body)
                .to.have.property('id');

            return resposta.body;
        });
}

export function criarColheita(dados) {

    return cy.request({
        method: 'POST',
        url: '/colheitas',
        body: dados,
    })
        .then((resposta) => {

            expect(resposta.status)
                .to.equal(201);

            expect(resposta.body)
                .to.have.property('id');

            return resposta.body;
        });
}