import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { describe, it, expect, vi, beforeEach } from 'vitest';

import Inicio from '../pages/Inicio.jsx';
import AplicacaoNova from '../../aplicacoes/pages/AplicacaoNova.jsx';
import RegistrarColheita from '../../colheitas/pages/RegistrarColheita.jsx';

import { useAuth } from '../../auth/AuthContext.jsx';
import { listarTalhoes } from '../../talhoes/services/talhaoService.js';
import { listarDefensivos } from '../../defensivos/services/defensivoService.js';
import { registrarAplicacao } from '../../aplicacoes/services/aplicacaoService.js';
import { registrarColheita } from '../../colheitas/services/colheitaService.js';

vi.mock('../../auth/AuthContext.jsx', () => ({ useAuth: vi.fn() }));
vi.mock('../../talhoes/services/talhaoService.js', () => ({ listarTalhoes: vi.fn() }));
vi.mock('../../defensivos/services/defensivoService.js', () => ({ listarDefensivos: vi.fn() }));
vi.mock('../../aplicacoes/services/aplicacaoService.js', () => ({ registrarAplicacao: vi.fn() }));
vi.mock('../../colheitas/services/colheitaService.js', () => ({ registrarColheita: vi.fn() }));

/** D9: até 5 toques desde o painel até o registro concluído (sugestão). */
const LIMITE_DE_TOQUES = 5;

const talhoes = [
    { id: 1, codigo: 'A1', cultura: 'Soja', hectares: 10, estado: 'LIVRE', dataLiberacao: null },
    { id: 2, codigo: 'A2', cultura: 'Milho', hectares: 5, estado: 'LIVRE', dataLiberacao: null },
];

const defensivos = [
    { id: 7, nomeComercial: 'Produto A', principioAtivo: 'Principio A', diasCarencia: 10 },
];

function renderizarApp() {
    return render(
        <MemoryRouter initialEntries={['/']}>
            <Routes>
                <Route path="/" element={<Inicio />} />
                <Route path="/aplicacoes/nova" element={<AplicacaoNova />} />
                <Route path="/colheitas/nova" element={<RegistrarColheita />} />
            </Routes>
        </MemoryRouter>
    );
}

/**
 * Conta cada toque na tela: clique em botão/link ou escolha em lista.
 * Digitar em campo que já está com foco não é toque (o teclado já está aberto).
 */
function criarOperador() {
    const user = userEvent.setup();
    let toques = 0;

    return {
        user,
        get toques() {
            return toques;
        },
        async tocar(elemento) {
            toques += 1;
            await user.click(elemento);
        },
        async escolher(elemento, valor) {
            toques += 1;
            await user.selectOptions(elemento, valor);
        },
    };
}

describe('D9 - Poucos passos para registrar (Operador)', () => {
    beforeEach(() => {
        vi.resetAllMocks();

        useAuth.mockReturnValue({
            usuario: { nome: 'Operador AgroSafe' },
            ehGestor: false,
        });

        listarTalhoes.mockResolvedValue({ ok: true, dados: talhoes });
        listarDefensivos.mockResolvedValue({ ok: true, dados: defensivos });
    });

    it('registra uma aplicação em até 5 toques a partir do painel', async () => {
        registrarAplicacao.mockResolvedValue({
            ok: true,
            dados: {
                talhaoCodigo: 'A2',
                defensivoNome: 'Produto A',
                dataAplicacao: '2026-12-20',
                dataLiberacaoCalculada: '2026-12-30',
                dataLiberacaoTalhao: '2026-12-30',
            },
        });

        const operador = criarOperador();
        renderizarApp();

        // Toque 1: atalho do talhão A2 no painel.
        const cartao = (await screen.findByRole('heading', { name: 'Talhão A2' })).closest('article');
        await operador.tocar(cartao.querySelector('a[href*="/aplicacoes/nova"]'));

        // Talhão já selecionado pelo atalho e foco direto no defensivo.
        const defensivo = await screen.findByLabelText('Defensivo');
        expect(screen.getByLabelText('Talhão')).toHaveValue('2');
        expect(defensivo).toHaveFocus();

        // Toque 2: escolher o defensivo. A data já vem com hoje.
        await operador.escolher(defensivo, '7');

        // Toque 3: confirmar.
        await operador.tocar(screen.getByRole('button', { name: 'Registrar aplicação' }));

        expect(await screen.findByText('Aplicação registrada com sucesso!')).toBeInTheDocument();
        expect(registrarAplicacao).toHaveBeenCalledWith(
            expect.objectContaining({ talhaoId: 2, defensivoId: 7 })
        );
        expect(operador.toques).toBeLessThanOrEqual(LIMITE_DE_TOQUES);
    });

    it('registra uma colheita em até 5 toques a partir do painel', async () => {
        registrarColheita.mockResolvedValue({ ok: true, dados: { id: 10 } });

        const operador = criarOperador();
        renderizarApp();

        // Toque 1: atalho do talhão A1 no painel.
        const cartao = (await screen.findByRole('heading', { name: 'Talhão A1' })).closest('article');
        await operador.tocar(cartao.querySelector('a[href*="/colheitas/nova"]'));

        // Talhão já selecionado, data de hoje preenchida e foco direto na quantidade.
        const quantidade = await screen.findByLabelText('Quantidade');
        expect(screen.getByLabelText('Talhão')).toHaveValue('1');
        expect(screen.getByLabelText('Data da colheita')).not.toHaveValue('');
        expect(quantidade).toHaveFocus();

        // Digitar com o campo já focado não conta como toque.
        await operador.user.keyboard('500');

        // Toque 2: confirmar.
        await operador.tocar(screen.getByRole('button', { name: 'Registrar colheita' }));

        expect(await screen.findByText('Colheita registrada com sucesso!')).toBeInTheDocument();
        expect(registrarColheita).toHaveBeenCalledWith(
            expect.objectContaining({ talhaoId: 1, quantidade: 500 })
        );
        expect(operador.toques).toBeLessThanOrEqual(LIMITE_DE_TOQUES);
    });

    it('o painel não oferece atalho de colheita para talhão em quarentena', async () => {
        listarTalhoes.mockResolvedValue({
            ok: true,
            dados: [{ ...talhoes[0], estado: 'EM_QUARENTENA', dataLiberacao: '2026-12-30' }],
        });

        renderizarApp();

        await screen.findByRole('heading', { name: 'Talhão A1' });

        expect(screen.queryByRole('link', { name: 'Registrar colheita' })).not.toBeInTheDocument();
        expect(screen.getByRole('button', { name: 'Registrar colheita' })).toBeDisabled();
        expect(screen.getByRole('link', { name: 'Registrar aplicação' })).toBeInTheDocument();
    });

    it('permite voltar ao painel a partir do registro de aplicação', async () => {
        const operador = criarOperador();
        renderizarApp();

        const cartao = (await screen.findByRole('heading', { name: 'Talhão A1' })).closest('article');
        await operador.tocar(cartao.querySelector('a[href*="/aplicacoes/nova"]'));

        await operador.tocar(await screen.findByRole('link', { name: 'Voltar ao painel' }));

        expect(await screen.findByRole('heading', { name: 'Painel de talhões' })).toBeInTheDocument();
    });
});