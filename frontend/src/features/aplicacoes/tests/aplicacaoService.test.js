
import { describe, it, expect, vi, beforeEach } from 'vitest';

import { apiFetch } from '../../../shared/services/api.js';
import { ERRO_DE_REDE } from '../../../shared/services/erros.js';
import { registrarAplicacao } from '../services/aplicacaoService.js';

vi.mock('../../../shared/services/api.js', () => ({
    apiFetch: vi.fn(),
}));

const aplicacao = {
    talhaoId: 1,
    defensivoId: 2,
    dataAplicacao: '2026-11-26',
};

describe('aplicacaoService - RD-08', () => {

    beforeEach(() => {
        vi.resetAllMocks();
    });

    it('trata falha de conexão durante o registro', async () => {

        apiFetch.mockRejectedValue(
            new TypeError('Failed to fetch')
        );

        const resultado = await registrarAplicacao(aplicacao);

        expect(resultado).toEqual({
            ok: false,
            ...ERRO_DE_REDE,
        });
    });

    it('permite registrar após restabelecer a conexão', async () => {

        apiFetch
            .mockRejectedValueOnce(
                new TypeError('Failed to fetch')
            )
            .mockResolvedValueOnce({
                ok: true,
                status: 201,
                json: async () => ({
                    id: 10,
                    ...aplicacao,
                }),
            });

        const primeiraTentativa =
            await registrarAplicacao(aplicacao);

        expect(primeiraTentativa.ok).toBe(false);
        expect(primeiraTentativa.status).toBe(0);

        const segundaTentativa =
            await registrarAplicacao(aplicacao);

        expect(segundaTentativa.ok).toBe(true);
        expect(segundaTentativa.dados.id).toBe(10);

        expect(apiFetch).toHaveBeenCalledTimes(2);

        expect(apiFetch).toHaveBeenNthCalledWith(
            1,
            '/aplicacoes',
            {
                method: 'POST',
                body: JSON.stringify(aplicacao),
            }
        );

        expect(apiFetch).toHaveBeenNthCalledWith(
            2,
            '/aplicacoes',
            {
                method: 'POST',
                body: JSON.stringify(aplicacao),
            }
        );
    });
});
