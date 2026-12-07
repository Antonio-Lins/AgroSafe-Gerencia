export function hoje() {

    const partes = new Intl.DateTimeFormat('pt-BR', {
        timeZone: 'America/Fortaleza',
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
    }).formatToParts(new Date());

    const ano = partes.find(
        (parte) => parte.type === 'year'
    ).value;

    const mes = partes.find(
        (parte) => parte.type === 'month'
    ).value;

    const dia = partes.find(
        (parte) => parte.type === 'day'
    ).value;

    return `${ano}-${mes}-${dia}`;
}

export function adicionarDias(data, dias) {

    const resultado = new Date(
        `${data}T00:00:00Z`
    );

    resultado.setUTCDate(
        resultado.getUTCDate() + dias
    );

    return resultado.toISOString().slice(0, 10);
}

export function dataRelativa(dias = 0) {

    return adicionarDias(hoje(), dias);
}

export function formatarData(data) {

    return data.split('-').reverse().join('/');
}