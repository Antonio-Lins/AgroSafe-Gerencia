import {
    render,
    screen,
    within,
    waitFor,
} from '@testing-library/react';

import userEvent from '@testing-library/user-event';

import {
    MemoryRouter,
    Route,
    Routes,
} from 'react-router-dom';

import {
    afterEach,
    beforeEach,
    describe,
    expect,
    it,
    vi,
} from 'vitest';

import LoteDetalhe from '../pages/LoteDetalhe.jsx';

import { useAuth } from '../../auth/AuthContext.jsx';

import {
    consultarLote,
    exportarRelatorio,
} from '../services/loteService.js';

vi.mock('../../auth/AuthContext.jsx', () => ({
    useAuth: vi.fn(),
}));

vi.mock('../services/loteService.js', () => ({
    consultarLote: vi.fn(),
    exportarRelatorio: vi.fn(),
}));

const CODIGO = 'L-US37-001';

const lote = {
    id: 1,
    codigo: CODIGO,
    colheitaId: 10,
    talhaoId: 1,
    talhaoCodigo: 'A1',
    dataColheita: '2026-10-20',
    quantidade: 500,
    cancelado: false,
    motivoCancelamento: null,
    aplicacoes: [
        {
            id: 1,
            defensivo: 'Produto Ativo',
            principioAtivo: 'Ativo A',
            dataAplicacao: '2026-10-05',
            dataLiberacao: '2026-10-15',
            cancelada: false,
            motivoCancelamento: null,
        },
    ],
    aplicacoesCanceladas: [
        {
            id: 2,
            defensivo: 'Produto Cancelado',
            principioAtivo: 'Ativo B',
            dataAplicacao: '2026-10-02',
            dataLiberacao: '2026-10-12',
            cancelada: true,
            motivoCancelamento: 'Aplicação incorreta',
        },
    ],
    mensagem: null,
};

function renderizar(codigo = CODIGO) {

    return render(
        <MemoryRouter
            initialEntries={[
                `/rastreabilidade/lote/${codigo}`,
            ]}
        >
            <Routes>
                <Route
                    path="/rastreabilidade/lote/:codigo"
                    element={<LoteDetalhe />}
                />
            </Routes>
        </MemoryRouter>,
    );
}

const botaoExportar = () =>
    screen.getByRole('button', {
        name: 'Exportar relatório (PDF)',
    });

describe('LoteDetalhe — US-34, US-36 e US-37', () => {

    beforeEach(() => {

        vi.resetAllMocks();

        useAuth.mockReturnValue({
            usuario: {
                nome: 'Gestor Teste',
                perfil: 'GESTOR',
            },
            ehGestor: true,
        });

        consultarLote.mockResolvedValue({
            ok: true,
            dados: lote,
        });
    });

    afterEach(() => {

        vi.restoreAllMocks();
        vi.unstubAllGlobals();
    });

    it('exibe os dados de identificação do lote ativo', async () => {

        renderizar();

        expect(
            await screen.findByText('Ativo'),
        ).toBeInTheDocument();

        expect(
            screen.getByText('A1'),
        ).toBeInTheDocument();

        expect(
            screen.getByText('20/10/2026'),
        ).toBeInTheDocument();

        expect(
            screen.getByText('500'),
        ).toBeInTheDocument();

        expect(consultarLote).toHaveBeenCalledWith(
            CODIGO,
        );

        expect(
            screen.getByRole('link', {
                name: 'Voltar para lotes',
            }),
        ).toHaveAttribute(
            'href',
            '/rastreabilidade/talhao/1',
        );
    });

    it('separa aplicações ativas e canceladas', async () => {

        renderizar();

        const tabelaAtivas =
            await screen.findByRole('table', {
                name: 'Aplicações anteriores à colheita',
            });

        const tabelaCanceladas =
            screen.getByRole('table', {
                name: 'Aplicações canceladas',
            });

        expect(
            within(tabelaAtivas).getByText(
                'Produto Ativo',
            ),
        ).toBeInTheDocument();

        expect(
            within(tabelaAtivas).queryByText(
                'Produto Cancelado',
            ),
        ).not.toBeInTheDocument();

        expect(
            within(tabelaCanceladas).getByText(
                'Produto Cancelado',
            ),
        ).toBeInTheDocument();

        expect(
            within(tabelaCanceladas).getByText(
                /Aplicação incorreta/,
            ),
        ).toBeInTheDocument();
    });

    it('exibe mensagem quando não há aplicações', async () => {

        consultarLote.mockResolvedValue({
            ok: true,
            dados: {
                ...lote,
                aplicacoes: [],
                aplicacoesCanceladas: [],
                mensagem:
                    'Não há aplicações anteriores a esta colheita.',
            },
        });

        renderizar();

        expect(
            await screen.findByText(
                'Não há aplicações anteriores a esta colheita.',
            ),
        ).toBeInTheDocument();

        expect(
            screen.getByText(
                'Nenhuma aplicação cancelada.',
            ),
        ).toBeInTheDocument();
    });

    it('exibe situação e motivo do lote cancelado', async () => {

        consultarLote.mockResolvedValue({
            ok: true,
            dados: {
                ...lote,
                cancelado: true,
                motivoCancelamento:
                    'Colheita registrada por engano',
            },
        });

        renderizar();

        expect(
            await screen.findByText('Cancelado'),
        ).toBeInTheDocument();

        expect(
            screen.getByText(
                'Colheita registrada por engano',
            ),
        ).toBeInTheDocument();

        expect(
            screen.getByText('Produto Ativo'),
        ).toBeInTheDocument();

        expect(
            screen.queryByRole('button', {
                name: /reativar/i,
            }),
        ).not.toBeInTheDocument();

        expect(
            screen.queryByRole('link', {
                name: /reativar/i,
            }),
        ).not.toBeInTheDocument();
    });

    it('permite exportação pelo Gestor', async () => {

        renderizar();

        expect(
            await screen.findByRole('button', {
                name: 'Exportar relatório (PDF)',
            }),
        ).toBeEnabled();
    });

    it('permite exportação de lote cancelado pelo Gestor', async () => {

        consultarLote.mockResolvedValue({
            ok: true,
            dados: {
                ...lote,
                cancelado: true,
                motivoCancelamento: 'Registro incorreto',
            },
        });

        renderizar();

        await screen.findByText('Cancelado');

        expect(botaoExportar()).toBeEnabled();
    });

    it('permite consulta pelo Operador sem opção de exportação', async () => {

        useAuth.mockReturnValue({
            usuario: {
                nome: 'Operador Teste',
                perfil: 'OPERADOR',
            },
            ehGestor: false,
        });

        renderizar();

        expect(
            await screen.findByText('Produto Ativo'),
        ).toBeInTheDocument();

        expect(
            screen.queryByRole('button', {
                name: /exportar relatório/i,
            }),
        ).not.toBeInTheDocument();

        expect(
            exportarRelatorio,
        ).not.toHaveBeenCalled();
    });

    it('inicia o download do PDF retornado pela API', async () => {

        const user = userEvent.setup();

        const arquivo = new Blob(
            ['%PDF-1.7'],
            { type: 'application/pdf' },
        );

        exportarRelatorio.mockResolvedValue({
            ok: true,
            dados: {
                arquivo,
                nomeArquivo: `agrosafe-lote-${CODIGO}.pdf`,
            },
        });

        const criarUrl = vi.fn(
            () => 'blob:agrosafe-teste',
        );

        const revogarUrl = vi.fn();

        const URLOriginal = globalThis.URL;

        class URLTeste extends URLOriginal {

            static createObjectURL(blob) {
                return criarUrl(blob);
            }

            static revokeObjectURL(url) {
                return revogarUrl(url);
            }
        }

        vi.stubGlobal('URL', URLTeste);

        let download;

        const clicarLink = vi.spyOn(
            HTMLAnchorElement.prototype,
            'click',
        ).mockImplementation(function () {

            download = {
                href: this.getAttribute('href'),
                nome: this.download,
            };
        });

        renderizar();

        await screen.findByText('Ativo');

        await user.click(botaoExportar());

        expect(
            await screen.findByText(
                'Download do relatório iniciado.',
            ),
        ).toBeInTheDocument();

        expect(exportarRelatorio).toHaveBeenCalledWith(
            CODIGO,
        );

        expect(criarUrl).toHaveBeenCalledWith(
            arquivo,
        );

        expect(clicarLink).toHaveBeenCalledTimes(1);

        expect(download).toEqual({
            href: 'blob:agrosafe-teste',
            nome: `agrosafe-lote-${CODIGO}.pdf`,
        });

        expect(botaoExportar()).toBeEnabled();

        await waitFor(
            () => {

                expect(revogarUrl).toHaveBeenCalledWith(
                    'blob:agrosafe-teste',
                );
            },
            { timeout: 2000 },
        );
    });

    it('bloqueia novos cliques enquanto gera o relatório', async () => {

        const user = userEvent.setup();

        let concluir;

        exportarRelatorio.mockReturnValue(
            new Promise((resolve) => {
                concluir = resolve;
            }),
        );

        renderizar();

        await screen.findByText('Ativo');

        await user.click(botaoExportar());

        const gerando = screen.getByRole('button', {
            name: 'Gerando relatório...',
        });

        expect(gerando).toBeDisabled();

        await user.click(gerando);

        expect(
            exportarRelatorio,
        ).toHaveBeenCalledTimes(1);

        concluir({
            ok: false,
            mensagem: 'Falha simulada',
        });

        await screen.findByRole('alert');

        expect(botaoExportar()).toBeEnabled();
    });

    it('apresenta falha de exportação e permite tentar novamente', async () => {

        const user = userEvent.setup();

        exportarRelatorio.mockResolvedValue({
            ok: false,
            status: 0,
            mensagem:
                'Não foi possível conectar ao servidor.',
        });

        renderizar();

        await screen.findByText('Ativo');

        await user.click(botaoExportar());

        expect(
            await screen.findByRole('alert'),
        ).toHaveTextContent(
            'Não foi possível conectar ao servidor.',
        );

        expect(botaoExportar()).toBeEnabled();

        expect(
            screen.queryByText(
                'Download do relatório iniciado.',
            ),
        ).not.toBeInTheDocument();

        expect(
            screen.getByText('Produto Ativo'),
        ).toBeInTheDocument();
    });

    it('apresenta erro para lote inexistente sem opção de exportação', async () => {

        consultarLote.mockResolvedValue({
            ok: false,
            status: 404,
            mensagem: 'Lote não encontrado.',
        });

        renderizar('INEXISTENTE');

        expect(
            await screen.findByRole('alert'),
        ).toHaveTextContent('Lote não encontrado.');

        expect(
            screen.queryByRole('button', {
                name: /exportar relatório/i,
            }),
        ).not.toBeInTheDocument();
    });

    it('permite nova tentativa após falha ao consultar lote', async () => {

        const user = userEvent.setup();

        consultarLote.mockResolvedValue({
            ok: false,
            status: 0,
            mensagem:
                'Não foi possível conectar ao servidor.',
        });

        renderizar();

        await screen.findByRole('alert');

        consultarLote.mockResolvedValue({
            ok: true,
            dados: lote,
        });

        await user.click(
            screen.getByRole('button', {
                name: 'Tentar de novo',
            }),
        );

        expect(
            await screen.findByText('Ativo'),
        ).toBeInTheDocument();

        expect(
            screen.queryByRole('alert'),
        ).not.toBeInTheDocument();
    });
});