import {
    fireEvent,
    render,
    screen,
    waitFor,
    within,
} from '@testing-library/react';

import userEvent from '@testing-library/user-event';

import {
    MemoryRouter,
    Route,
    Routes,
} from 'react-router-dom';

import {
    beforeEach,
    describe,
    expect,
    it,
    vi,
} from 'vitest';

import LotesLista from '../pages/LotesLista.jsx';

import { listarLotes } from '../services/loteService.js';

import {
    buscarTalhao,
} from '../../talhoes/services/talhaoService.js';

vi.mock('../services/loteService.js', () => ({
    listarLotes: vi.fn(),
}));

vi.mock('../../talhoes/services/talhaoService.js', () => ({
    buscarTalhao: vi.fn(),
}));

const talhao = {
    id: 1,
    codigo: 'A1',
    cultura: 'Soja',
};

const lotes = [
    {
        id: 1,
        codigo: 'L-US35-001',
        talhaoId: 1,
        talhaoCodigo: 'A1',
        dataColheita: '2026-10-20',
        quantidade: 300,
        cancelado: false,
    },
    {
        id: 2,
        codigo: 'L-US35-002',
        talhaoId: 1,
        talhaoCodigo: 'A1',
        dataColheita: '2026-10-15',
        quantidade: 200,
        cancelado: true,
    },
];

const FILTROS_VAZIOS = {
    dataInicial: '',
    dataFinal: '',
};

function renderizar() {

    return render(
        <MemoryRouter
            initialEntries={[
                '/rastreabilidade/talhao/1',
            ]}
        >
            <Routes>
                <Route
                    path="/rastreabilidade/talhao/:id"
                    element={<LotesLista />}
                />

                <Route
                    path="/rastreabilidade/lote/:codigo"
                    element={<h1>Detalhes do lote</h1>}
                />
            </Routes>
        </MemoryRouter>,
    );
}

function preencherPeriodo(inicio, fim) {

    fireEvent.change(
        screen.getByLabelText('Data inicial'),
        { target: { value: inicio } },
    );

    fireEvent.change(
        screen.getByLabelText('Data final'),
        { target: { value: fim } },
    );
}

describe('LotesLista — US-35 e US-36', () => {

    beforeEach(() => {

        vi.resetAllMocks();

        buscarTalhao.mockResolvedValue({
            ok: true,
            dados: talhao,
        });

        listarLotes.mockResolvedValue({
            ok: true,
            dados: lotes,
        });
    });

    it('carrega e apresenta os lotes do talhão', async () => {

        renderizar();

        const tabela = await screen.findByRole(
            'table',
            { name: 'Lotes do talhão' },
        );

        expect(
            screen.getByRole('heading', {
                name: 'Lotes do talhão A1',
            }),
        ).toBeInTheDocument();

        const linhas = within(tabela).getAllByRole(
            'row',
        );

        expect(linhas).toHaveLength(3);

        expect(linhas[1]).toHaveTextContent(
            'L-US35-001',
        );

        expect(linhas[1]).toHaveTextContent(
            '20/10/2026',
        );

        expect(linhas[1]).toHaveTextContent('300');

        expect(linhas[1]).toHaveTextContent('Ativo');

        expect(linhas[2]).toHaveTextContent(
            'L-US35-002',
        );

        expect(linhas[2]).toHaveTextContent(
            'Cancelado',
        );

        expect(listarLotes).toHaveBeenCalledWith(
            '1',
            FILTROS_VAZIOS,
        );
    });

    it('aplica o filtro e apresenta somente os lotes retornados', async () => {

        const user = userEvent.setup();

        renderizar();

        await screen.findByText('L-US35-001');

        listarLotes.mockResolvedValue({
            ok: true,
            dados: [lotes[1]],
        });

        preencherPeriodo(
            '2026-10-10',
            '2026-10-16',
        );

        await user.click(
            screen.getByRole('button', {
                name: 'Aplicar filtros',
            }),
        );

        await waitFor(() => {

            expect(listarLotes).toHaveBeenLastCalledWith(
                '1',
                {
                    dataInicial: '2026-10-10',
                    dataFinal: '2026-10-16',
                },
            );

            expect(
                screen.queryByText('L-US35-001'),
            ).not.toBeInTheDocument();

            expect(
                screen.getByText('L-US35-002'),
            ).toBeInTheDocument();
        });
    });

    it('permite aplicar somente a data inicial', async () => {

        const user = userEvent.setup();

        renderizar();

        await screen.findByRole('table');

        preencherPeriodo('2026-10-15', '');

        await user.click(
            screen.getByRole('button', {
                name: 'Aplicar filtros',
            }),
        );

        await waitFor(() => {

            expect(listarLotes).toHaveBeenLastCalledWith(
                '1',
                {
                    dataInicial: '2026-10-15',
                    dataFinal: '',
                },
            );
        });
    });

    it('rejeita período inválido e mantém a lista anterior', async () => {

        const user = userEvent.setup();

        renderizar();

        await screen.findByText('L-US35-001');

        const chamadasAnteriores =
            listarLotes.mock.calls.length;

        preencherPeriodo(
            '2026-10-31',
            '2026-10-01',
        );

        await user.click(
            screen.getByRole('button', {
                name: 'Aplicar filtros',
            }),
        );

        expect(
            screen.getByRole('alert'),
        ).toHaveTextContent('Período inválido');

        expect(
            screen.getByLabelText('Data inicial'),
        ).toHaveAttribute('aria-invalid', 'true');

        expect(
            screen.getByText('L-US35-001'),
        ).toBeInTheDocument();

        expect(
            screen.getByText('L-US35-002'),
        ).toBeInTheDocument();

        expect(listarLotes).toHaveBeenCalledTimes(
            chamadasAnteriores,
        );
    });

    it('limpa os filtros e recupera a listagem completa', async () => {

        const user = userEvent.setup();

        renderizar();

        await screen.findByRole('table');

        listarLotes.mockResolvedValue({
            ok: true,
            dados: [lotes[1]],
        });

        preencherPeriodo(
            '2026-10-15',
            '2026-10-15',
        );

        await user.click(
            screen.getByRole('button', {
                name: 'Aplicar filtros',
            }),
        );

        await waitFor(() => {

            expect(
                screen.queryByText('L-US35-001'),
            ).not.toBeInTheDocument();
        });

        listarLotes.mockResolvedValue({
            ok: true,
            dados: lotes,
        });

        await user.click(
            screen.getByRole('button', {
                name: 'Limpar filtros',
            }),
        );

        expect(
            screen.getByLabelText('Data inicial'),
        ).toHaveValue('');

        expect(
            screen.getByLabelText('Data final'),
        ).toHaveValue('');

        expect(
            await screen.findByText('L-US35-001'),
        ).toBeInTheDocument();

        expect(listarLotes).toHaveBeenLastCalledWith(
            '1',
            FILTROS_VAZIOS,
        );
    });

    it('apresenta mensagem para talhão sem lotes', async () => {

        listarLotes.mockResolvedValue({
            ok: true,
            dados: [],
        });

        renderizar();

        expect(
            await screen.findByText(
                'Não há lotes registrados neste talhão.',
            ),
        ).toBeInTheDocument();

        expect(
            screen.queryByRole('table'),
        ).not.toBeInTheDocument();
    });

    it('apresenta mensagem quando o período não possui lotes', async () => {

        const user = userEvent.setup();

        renderizar();

        await screen.findByRole('table');

        listarLotes.mockResolvedValue({
            ok: true,
            dados: [],
        });

        preencherPeriodo(
            '2026-11-01',
            '2026-11-30',
        );

        await user.click(
            screen.getByRole('button', {
                name: 'Aplicar filtros',
            }),
        );

        expect(
            await screen.findByText(
                'Nenhum lote encontrado para o período selecionado.',
            ),
        ).toBeInTheDocument();
    });

    it('apresenta erro de conexão e permite nova tentativa', async () => {

        const user = userEvent.setup();

        listarLotes.mockResolvedValue({
            ok: false,
            status: 0,
            mensagem:
                'Não foi possível conectar ao servidor.',
        });

        renderizar();

        expect(
            await screen.findByRole('alert'),
        ).toHaveTextContent(
            'Não foi possível conectar ao servidor.',
        );

        listarLotes.mockResolvedValue({
            ok: true,
            dados: lotes,
        });

        await user.click(
            screen.getByRole('button', {
                name: 'Tentar de novo',
            }),
        );

        expect(
            await screen.findByText('L-US35-001'),
        ).toBeInTheDocument();

        expect(
            screen.queryByRole('alert'),
        ).not.toBeInTheDocument();
    });

    it('apresenta erro quando o talhão não existe', async () => {

        const erro = {
            ok: false,
            status: 404,
            mensagem: 'Talhão não encontrado.',
        };

        buscarTalhao.mockResolvedValue(erro);
        listarLotes.mockResolvedValue(erro);

        renderizar();

        expect(
            await screen.findByRole('alert'),
        ).toHaveTextContent('Talhão não encontrado.');

        expect(
            screen.queryByRole('table'),
        ).not.toBeInTheDocument();
    });

    it('permite navegar para os detalhes de um lote', async () => {

        const user = userEvent.setup();

        renderizar();

        const link = await screen.findByRole('link', {
            name: 'Ver detalhes do lote L-US35-001',
        });

        expect(link).toHaveAttribute(
            'href',
            '/rastreabilidade/lote/L-US35-001',
        );

        await user.click(link);

        expect(
            await screen.findByRole('heading', {
                name: 'Detalhes do lote',
            }),
        ).toBeInTheDocument();
    });
});