import { beforeEach, describe, expect, it, vi } from 'vitest';

import { apiFetch } from '../../../shared/services/api.js';

import {
    listarLotes,
    consultarLote,
    exportarRelatorio,
} from '../services/loteService.js';

vi.mock('../../../shared/services/api.js', () => ({
    apiFetch: vi.fn(),
}));

describe('loteService — US-34, US-35, US-36 e US-37', () => {

    beforeEach(() => {
        vi.resetAllMocks();
    });

    const lote = {
        id: 1,
        codigo: 'L-US35-001',
        talhaoId: 1,
        talhaoCodigo: 'A1',
        dataColheita: '2026-10-20',
        quantidade: 500,
        cancelado: false,
    };

    function simularJson(dados) {
        apiFetch.mockResolvedValue({
            ok: true,
            status: 200,
            json: async () => dados,
        });
    }

    function simularErro(status, mensagem) {
        apiFetch.mockResolvedValue({
            ok: false,
            status,
            json: async () => ({
                detail: mensagem,
            }),
        });
    }

    describe('Listagem de lotes — US-35', () => {

        it('lista os lotes sem filtros de período', async () => {

            simularJson([lote]);

            const resultado = await listarLotes(1);

            expect(apiFetch).toHaveBeenCalledWith(
                '/lotes?talhaoId=1',
            );

            expect(resultado).toEqual({
                ok: true,
                dados: [lote],
            });
        });

        it('envia os filtros de período na query string', async () => {

            simularJson([lote]);

            await listarLotes(1, {
                dataInicial: '2026-10-01',
                dataFinal: '2026-10-31',
            });

            expect(apiFetch).toHaveBeenCalledWith(
                '/lotes?talhaoId=1&dataInicial=2026-10-01&dataFinal=2026-10-31',
            );
        });

        it('envia somente os filtros preenchidos', async () => {

            simularJson([]);

            await listarLotes(1, {
                dataInicial: '',
                dataFinal: '2026-10-31',
            });

            expect(apiFetch).toHaveBeenCalledWith(
                '/lotes?talhaoId=1&dataFinal=2026-10-31',
            );
        });

        it('retorna lista vazia para talhão sem lotes', async () => {

            simularJson([]);

            expect(await listarLotes(1)).toEqual({
                ok: true,
                dados: [],
            });
        });

        it('retorna a mensagem da API para período inválido', async () => {

            const mensagem =
                'Período inválido: a data inicial não pode ser posterior à data final.';

            simularErro(400, mensagem);

            const resultado = await listarLotes(1, {
                dataInicial: '2026-10-31',
                dataFinal: '2026-10-01',
            });

            expect(resultado).toEqual({
                ok: false,
                status: 400,
                mensagem,
                campos: {},
            });
        });

        it('retorna erro de conexão quando a listagem falha', async () => {

            apiFetch.mockRejectedValue(new Error('rede'));

            const resultado = await listarLotes(1);

            expect(resultado.ok).toBe(false);
            expect(resultado.status).toBe(0);

            expect(resultado.mensagem).toMatch(
                /Não foi possível conectar/,
            );
        });
    });

    describe('Consulta detalhada — US-34 e US-36', () => {

        it('consulta o lote pelo código', async () => {

            const detalhe = {
                ...lote,
                aplicacoes: [],
                aplicacoesCanceladas: [],
            };

            simularJson(detalhe);

            expect(
                await consultarLote(lote.codigo),
            ).toEqual({
                ok: true,
                dados: detalhe,
            });

            expect(apiFetch).toHaveBeenCalledWith(
                '/lotes/L-US35-001',
            );
        });

        it('preserva a situação e o motivo de um lote cancelado', async () => {

            const cancelado = {
                ...lote,
                cancelado: true,
                motivoCancelamento: 'Registro incorreto',
            };

            simularJson(cancelado);

            const resultado = await consultarLote(
                lote.codigo,
            );

            expect(resultado.dados.cancelado).toBe(true);

            expect(
                resultado.dados.motivoCancelamento,
            ).toBe('Registro incorreto');
        });

        it('retorna erro 404 para lote inexistente', async () => {

            simularErro(404, 'Lote não encontrado.');

            expect(
                await consultarLote('INEXISTENTE'),
            ).toMatchObject({
                ok: false,
                status: 404,
                mensagem: 'Lote não encontrado.',
            });
        });
    });

    describe('Exportação de relatório — US-37', () => {

        it('retorna o arquivo PDF e seu nome', async () => {

            const arquivo = new Blob(
                ['%PDF-1.7'],
                { type: 'application/pdf' },
            );

            apiFetch.mockResolvedValue({
                ok: true,
                status: 200,
                headers: new Headers({
                    'Content-Type': 'application/pdf',
                }),
                blob: async () => arquivo,
            });

            const resultado = await exportarRelatorio(
                lote.codigo,
            );

            expect(apiFetch).toHaveBeenCalledWith(
                '/lotes/L-US35-001/relatorio',
                {
                    headers: {
                        Accept: 'application/pdf, application/problem+json',
                    },
                },
            );

            expect(resultado).toEqual({
                ok: true,
                dados: {
                    arquivo,
                    nomeArquivo:
                        'agrosafe-lote-L-US35-001.pdf',
                },
            });
        });

        it('retorna erro quando o servidor não envia PDF', async () => {

            apiFetch.mockResolvedValue({
                ok: true,
                status: 200,
                headers: new Headers({
                    'Content-Type': 'application/json',
                }),
                blob: vi.fn(),
            });

            const resultado = await exportarRelatorio(
                lote.codigo,
            );

            expect(resultado.ok).toBe(false);

            expect(resultado.mensagem).toBe(
                'O servidor não retornou um relatório PDF válido.',
            );
        });

        it('retorna erro 403 quando não há permissão', async () => {

            simularErro(
                403,
                'Você não tem permissão para fazer isso.',
            );

            expect(
                await exportarRelatorio(lote.codigo),
            ).toMatchObject({
                ok: false,
                status: 403,
            });
        });

        it('retorna erro 404 para lote inexistente', async () => {

            simularErro(404, 'Lote não encontrado.');

            expect(
                await exportarRelatorio('INEXISTENTE'),
            ).toMatchObject({
                ok: false,
                status: 404,
                mensagem: 'Lote não encontrado.',
            });
        });

        it('retorna erro 401 quando a sessão expirou', async () => {

            simularErro(
                401,
                'Sua sessão expirou. Entre novamente.',
            );

            expect(
                await exportarRelatorio(lote.codigo),
            ).toMatchObject({
                ok: false,
                status: 401,
            });
        });

        it('retorna erro de conexão quando a exportação falha', async () => {

            apiFetch.mockRejectedValue(
                new Error('Falha de rede'),
            );

            expect(
                await exportarRelatorio(lote.codigo),
            ).toMatchObject({
                ok: false,
                status: 0,
            });
        });
    });
});