
import { apiFetch } from '../../../shared/services/api.js';
import { ERRO_DE_REDE, extrairErro } from '../../../shared/services/erros.js';

/**
 * US-34, US-35 e US-36: consultas de rastreabilidade.
 *
 * Mantém o mesmo contrato dos demais services do AgroSafe:
 * { ok: true, dados }
 * { ok: false, status, mensagem, campos }
 */
async function chamar(url) {
    try {
        const resposta = await apiFetch(url);

        if (!resposta.ok) {
            return {
                ok: false,
                ...(await extrairErro(resposta)),
            };
        }

        return {
            ok: true,
            dados: await resposta.json(),
        };
    } catch {
        return {
            ok: false,
            ...ERRO_DE_REDE,
        };
    }
}

// US-35: listagem de lotes por talhão e período.
export function listarLotes(talhaoId, filtros = {}) {
    const params = new URLSearchParams();

    params.set('talhaoId', String(talhaoId));

    if (filtros.dataInicial) {
        params.set('dataInicial', filtros.dataInicial);
    }

    if (filtros.dataFinal) {
        params.set('dataFinal', filtros.dataFinal);
    }

    return chamar(`/lotes?${params.toString()}`);
}

// US-34 e US-36: consulta detalhada do lote.
export function consultarLote(codigo) {
    return chamar(`/lotes/${encodeURIComponent(codigo)}`);
}

// US-37: obtém o PDF gerado pelo backend.
export async function exportarRelatorio(codigo) {
    try {
        const resposta = await apiFetch(
            `/lotes/${encodeURIComponent(codigo)}/relatorio`,
            {
                headers: {
                    Accept: 'application/pdf, application/problem+json',
                },
            },
        );

        if (!resposta.ok) {
            return {
                ok: false,
                ...(await extrairErro(resposta)),
            };
        }

        const tipo = resposta.headers.get('Content-Type') ?? '';

        if (!tipo.includes('application/pdf')) {
            return {
                ok: false,
                status: resposta.status,
                mensagem: 'O servidor não retornou um relatório PDF válido.',
                campos: {},
            };
        }

        const arquivo = await resposta.blob();

        const codigoSeguro = codigo.replace(
            /[^a-zA-Z0-9_-]/g,
            '_',
        );

        return {
            ok: true,
            dados: {
                arquivo,
                nomeArquivo: `agrosafe-lote-${codigoSeguro}.pdf`,
            },
        };
    } catch {
        return {
            ok: false,
            ...ERRO_DE_REDE,
        };
    }
}
