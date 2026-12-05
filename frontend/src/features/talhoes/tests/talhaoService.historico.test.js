import { beforeEach, describe, expect, it, vi } from 'vitest';

import { apiFetch } from '../../../shared/services/api.js';
import { buscarTalhao, consultarHistorico } from '../services/talhaoService.js';

vi.mock('../../../shared/services/api.js', () => ({
    apiFetch: vi.fn(),
}));

describe('talhaoService - histórico (US-23)', () => {
    beforeEach(() => {
        vi.resetAllMocks();
    });

    it('consulta GET /talhoes/{id}/historico e devolve os registros', async () => {
        const dados = [{ tipo: 'COLHEITA', id: 10 }];
        apiFetch.mockResolvedValue({ ok: true, status: 200, json: async () => dados });

        const resultado = await consultarHistorico(1);

        expect(apiFetch).toHaveBeenCalledWith('/talhoes/1/historico', undefined);
        expect(resultado).toEqual({ ok: true, dados });
    });

    it('devolve lista vazia quando o talhão não tem registros', async () => {
        apiFetch.mockResolvedValue({ ok: true, status: 200, json: async () => [] });

        const resultado = await consultarHistorico(1);

        expect(resultado).toEqual({ ok: true, dados: [] });
    });

    it('devolve status 404 e a mensagem da API para talhão inexistente', async () => {
        apiFetch.mockResolvedValue({
            ok: false,
            status: 404,
            json: async () => ({ detail: 'Talhão não encontrado.' }),
        });

        const resultado = await consultarHistorico(999);

        expect(resultado.ok).toBe(false);
        expect(resultado.status).toBe(404);
        expect(resultado.mensagem).toBe('Talhão não encontrado.');
    });

    it('devolve erro de conexão quando a requisição falha', async () => {
        apiFetch.mockRejectedValue(new Error('rede'));

        const resultado = await consultarHistorico(1);

        expect(resultado.ok).toBe(false);
        expect(resultado.status).toBe(0);
    });

    it('busca o talhão por id em GET /talhoes/{id}', async () => {
        const talhao = { id: 1, codigo: 'A1' };
        apiFetch.mockResolvedValue({ ok: true, status: 200, json: async () => talhao });

        const resultado = await buscarTalhao(1);

        expect(apiFetch).toHaveBeenCalledWith('/talhoes/1', undefined);
        expect(resultado).toEqual({ ok: true, dados: talhao });
    });
});