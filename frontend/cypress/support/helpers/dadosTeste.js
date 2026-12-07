export function identificadorUnico(prefixo = 'E2E') {

    const timestamp = Date.now().toString(36);

    const aleatorio = Math.random()
        .toString(36)
        .substring(2, 10);

    return `${prefixo}-${timestamp}-${aleatorio}`;
}

export function dadosTalhao(alteracoes = {}) {

    return cy.fixture('talhoes.json')
        .then(({ valido }) => {

            return {
                ...valido,
                codigo: identificadorUnico(valido.codigo),
                ...alteracoes,
            };
        });
}

export function dadosDefensivo(
    alteracoes = {},
    tipo = 'valido'
) {

    return cy.fixture('defensivos.json')
        .then((fixtures) => {

            const base = fixtures[tipo];

            return {
                ...base,
                nomeComercial: identificadorUnico(
                    base.nomeComercial
                ),
                ...alteracoes,
            };
        });
}