// Helpers para os testes E2E de rastreabilidade.

export function dataRelativa(dias) {
    const hoje = new Intl.DateTimeFormat('sv-SE', {
        timeZone: 'America/Fortaleza',
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
    }).format(new Date());

    const data = new Date(`${hoje}T12:00:00Z`);

    data.setUTCDate(data.getUTCDate() + dias);

    return data.toISOString().slice(0, 10);
}

export function formatarDataLote(iso) {
    return iso.split('-').reverse().join('/');
}

export function criarTalhaoLotes() {
    const identificador = `${Date.now().toString(36)}-${
        Math.random().toString(36).slice(2, 7)
    }`;

    return cy.request({
        method: 'POST',
        url: '/talhoes',
        body: {
            codigo: `E2E-L-${identificador}`,
            hectares: 10,
            cultura: 'Soja',
        },
    }).then(({ status, body }) => {
        expect(status).to.equal(201);
        expect(body.id).to.exist;

        return body;
    });
}

export function registrarColheitaLote(
    talhaoId,
    dataColheita,
    quantidade,
) {
    return cy.request({
        method: 'POST',
        url: '/colheitas',
        body: {
            talhaoId,
            dataColheita,
            quantidade,
        },
    }).then(({ status, body }) => {
        expect(status).to.equal(201);
        expect(body.id).to.exist;
        expect(body.loteId).to.exist;

        expect(body.loteCodigo)
            .to.be.a('string')
            .and.not.be.empty;

        return {
            id: body.loteId,
            codigo: body.loteCodigo,
            colheitaId: body.id,
            talhaoId: body.talhaoId,
            dataColheita: body.dataColheita,
            quantidade: body.quantidade,
            cancelado: false,
        };
    });
}

export function prepararTresLotes(talhaoId) {
    return registrarColheitaLote(
        talhaoId,
        dataRelativa(-10),
        100,
    ).then((antigo) => {
        return registrarColheitaLote(
            talhaoId,
            dataRelativa(-5),
            200,
        ).then((intermediario) => {
            return registrarColheitaLote(
                talhaoId,
                dataRelativa(-1),
                300,
            ).then((recente) => {
                return [
                    recente,
                    intermediario,
                    antigo,
                ];
            });
        });
    });
}

export function consultarLoteApi(codigo) {
    return cy.request({
        method: 'GET',
        url: `/lotes/${encodeURIComponent(codigo)}`,
    }).then(({ status, body }) => {
        expect(status).to.equal(200);

        return body;
    });
}

export function cancelarColheitaLote(
    colheitaId,
    motivo,
) {
    return cy.request({
        method: 'PATCH',
        url: `/colheitas/${colheitaId}/cancelamento`,
        body: {
            motivo,
        },
    }).then(({ status, body }) => {
        expect(status).to.equal(200);

        return body;
    });
}