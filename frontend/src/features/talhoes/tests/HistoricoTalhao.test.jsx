import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeAll, beforeEach, describe, expect, it, vi } from 'vitest';
import { listarDefensivos } from '../../defensivos/services/defensivoService.js';

import HistoricoTalhao from '../pages/HistoricoTalhao.jsx';
import { useAuth } from '../../auth/AuthContext.jsx';
import { buscarTalhao, consultarHistorico } from '../services/talhaoService.js';
import { cancelarAplicacao } from '../../aplicacoes/services/aplicacaoService.js';
import { cancelarColheita } from '../../colheitas/services/colheitaService.js';

vi.mock('../../auth/AuthContext.jsx', () => ({
    useAuth: vi.fn(),
}));

vi.mock('../services/talhaoService.js', () => ({
    buscarTalhao: vi.fn(),
    consultarHistorico: vi.fn(),
}));

vi.mock('../../aplicacoes/services/aplicacaoService.js', () => ({
    cancelarAplicacao: vi.fn(),
}));

vi.mock('../../colheitas/services/colheitaService.js', () => ({
    cancelarColheita: vi.fn(),
}));

vi.mock('../../defensivos/services/defensivoService.js', () => ({
    listarDefensivos: vi.fn(),
}));

const talhaoA1 = { id: 1, codigo: 'A1', cultura: 'Soja', hectares: 12.5, estado: 'LIVRE', dataLiberacao: null };

// Do mais recente ao mais antigo, como o backend devolve.
const historicoMock = [
    {
        tipo: 'COLHEITA',
        id: 10,
        dataReferencia: '2026-10-20',
        defensivoId: null,
        defensivoNome: null,
        dataLiberacaoCalculada: null,
        quantidade: 500.5,
        autorRegistro: 'Operador AgroSafe',
        dataHoraRegistro: '2026-10-20T17:45:00',
        cancelado: false,
        motivoCancelamento: null,
        autorCancelamento: null,
        dataHoraCancelamento: null,
    },
    {
        tipo: 'APLICACAO',
        id: 2,
        dataReferencia: '2026-10-10',
        defensivoId: 7,
        defensivoNome: 'Produto A',
        dataLiberacaoCalculada: '2026-10-25',
        quantidade: null,
        autorRegistro: 'Gestor AgroSafe',
        dataHoraRegistro: '2026-10-10T08:15:00',
        cancelado: false,
        motivoCancelamento: null,
        autorCancelamento: null,
        dataHoraCancelamento: null,
    },
    {
        tipo: 'APLICACAO',
        id: 1,
        dataReferencia: '2026-10-01',
        defensivoId: 7,
        defensivoNome: 'Produto B',
        dataLiberacaoCalculada: '2026-10-16',
        quantidade: null,
        autorRegistro: 'Operador AgroSafe',
        dataHoraRegistro: '2026-10-01T07:05:00',
        cancelado: true,
        motivoCancelamento: 'Aplicação lançada no talhão errado',
        autorCancelamento: 'Gestor AgroSafe',
        dataHoraCancelamento: '2026-10-02T09:30:00',
    },
];

const defensivosMock = [
    { id: 7, nomeComercial: 'Produto A', principioAtivo: 'Glifosato', diasCarencia: 15 },
    { id: 8, nomeComercial: 'Produto B', principioAtivo: 'Atrazina', diasCarencia: 10 },
];

function usarPerfil(perfil) {
    useAuth.mockReturnValue({
        usuario: { nome: 'Fulano', perfil },
        ehGestor: perfil === 'GESTOR',
    });
}

function renderizar(rota = '/talhoes/1/historico') {
    return render(
        <MemoryRouter initialEntries={[rota]}>
            <Routes>
                <Route path="/talhoes/:id/historico" element={<HistoricoTalhao />} />
                <Route path="/talhoes" element={<h1>Lista de talhões</h1>} />
            </Routes>
        </MemoryRouter>,
    );
}

function linhasDaTabela() {
    // [0] é o cabeçalho
    return screen.getAllByRole('row').slice(1);
}

describe('HistoricoTalhao - US-23 e US-25', () => {
    beforeAll(() => {
        // O jsdom não implementa <dialog>.showModal(); o Modal compartilhado depende dele.
        HTMLDialogElement.prototype.showModal = function showModal() {
            this.setAttribute('open', '');
        };
        HTMLDialogElement.prototype.close = function close() {
            this.removeAttribute('open');
            this.dispatchEvent(new Event('close'));
        };
    });

    beforeEach(() => {
        vi.resetAllMocks();
        usarPerfil('GESTOR');
        buscarTalhao.mockResolvedValue({ ok: true, dados: talhaoA1 });
        consultarHistorico.mockResolvedValue({ ok: true, dados: historicoMock });
    });

    listarDefensivos.mockResolvedValue({ ok: true, dados: defensivosMock });

    describe('Cenário 1 — ver o histórico do talhão', () => {
        it('consulta o histórico do talhão da rota e mostra o código no título', async () => {
            renderizar('/talhoes/1/historico');

            expect(await screen.findByRole('heading', { name: 'Histórico do talhão A1' })).toBeInTheDocument();
            expect(consultarHistorico).toHaveBeenCalledWith('1');
            expect(screen.getByText(/3 registros/)).toBeInTheDocument();
        });

        it('mostra os registros na ordem recebida, do mais recente ao mais antigo', async () => {
            renderizar();

            await screen.findByRole('table');
            const linhas = linhasDaTabela();

            expect(linhas).toHaveLength(3);
            expect(within(linhas[0]).getByText('20/10/2026')).toBeInTheDocument();
            expect(within(linhas[1]).getByText('10/10/2026')).toBeInTheDocument();
            expect(within(linhas[2]).getByText('01/10/2026')).toBeInTheDocument();
        });

        it('aplicação mostra defensivo, data e liberação calculada', async () => {
            renderizar();

            await screen.findByRole('table');
            const aplicacao = linhasDaTabela()[1];

            expect(within(aplicacao).getByText('Aplicação')).toBeInTheDocument();
            expect(within(aplicacao).getByText('Produto A')).toBeInTheDocument();
            expect(within(aplicacao).getByText('10/10/2026')).toBeInTheDocument();
            expect(within(aplicacao).getByText('25/10/2026')).toBeInTheDocument();
        });

        it('colheita mostra data e quantidade', async () => {
            renderizar();

            await screen.findByRole('table');
            const colheita = linhasDaTabela()[0];

            expect(within(colheita).getByText('Colheita')).toBeInTheDocument();
            expect(within(colheita).getByText('20/10/2026')).toBeInTheDocument();
            expect(within(colheita).getByText('Quantidade: 500,5')).toBeInTheDocument();
        });
    });

    describe('Cenário 2 — registros cancelados aparecem marcados', () => {
        it('mostra o selo de cancelada e o motivo só no registro cancelado', async () => {
            renderizar();

            await screen.findByRole('table');
            const linhas = linhasDaTabela();

            expect(within(linhas[2]).getByText('Cancelada')).toBeInTheDocument();
            expect(within(linhas[2]).getByText('Motivo: Aplicação lançada no talhão errado')).toBeInTheDocument();

            expect(within(linhas[1]).queryByText('Cancelada')).not.toBeInTheDocument();
            expect(within(linhas[1]).queryByText(/Motivo:/)).not.toBeInTheDocument();
        });

        it('mostra colheita cancelada com o motivo', async () => {
            consultarHistorico.mockResolvedValue({
                ok: true,
                dados: [{ ...historicoMock[0], cancelado: true, motivoCancelamento: 'Quantidade digitada errada' }],
            });

            renderizar();

            await screen.findByRole('table');
            const linha = linhasDaTabela()[0];

            expect(within(linha).getByText('Cancelada')).toBeInTheDocument();
            expect(within(linha).getByText('Motivo: Quantidade digitada errada')).toBeInTheDocument();
        });
    });

    describe('US-25 — autor e dados de cancelamento no detalhe do registro', () => {
        async function abrirDetalhes(nomeDoBotao) {
            const usuario = userEvent.setup();
            await usuario.click(await screen.findByRole('button', { name: nomeDoBotao }));
            return screen.findByRole('dialog');
        }

        it('Cenário 1 — aplicação mostra quem registrou e a data e hora do registro', async () => {
            renderizar();

            const dialogo = await abrirDetalhes('Ver detalhes da aplicação de 10/10/2026');

            expect(within(dialogo).getByRole('heading', { name: 'Detalhes da aplicação' })).toBeInTheDocument();
            expect(within(dialogo).getByText('Registrado por')).toBeInTheDocument();
            expect(within(dialogo).getByText('Gestor AgroSafe')).toBeInTheDocument();
            expect(within(dialogo).getByText('Data e hora do registro')).toBeInTheDocument();
            expect(within(dialogo).getByText('10/10/2026 às 08:15')).toBeInTheDocument();
        });

        it('Cenário 1 — colheita mostra quem registrou e a data e hora do registro', async () => {
            renderizar();

            const dialogo = await abrirDetalhes('Ver detalhes da colheita de 20/10/2026');

            expect(within(dialogo).getByRole('heading', { name: 'Detalhes da colheita' })).toBeInTheDocument();
            expect(within(dialogo).getByText('Operador AgroSafe')).toBeInTheDocument();
            expect(within(dialogo).getByText('20/10/2026 às 17:45')).toBeInTheDocument();
        });

        it('Cenário 2 — registro cancelado mostra motivo, quem cancelou e quando', async () => {
            renderizar();

            const dialogo = await abrirDetalhes('Ver detalhes da aplicação de 01/10/2026');

            expect(within(dialogo).getByRole('heading', { name: 'Dados do cancelamento' })).toBeInTheDocument();
            expect(within(dialogo).getByText('Aplicação lançada no talhão errado')).toBeInTheDocument();
            expect(within(dialogo).getByText('Cancelado por')).toBeInTheDocument();
            expect(within(dialogo).getByText('Gestor AgroSafe')).toBeInTheDocument();
            expect(within(dialogo).getByText('02/10/2026 às 09:30')).toBeInTheDocument();
            // O autor do registro continua visível, separado de quem cancelou.
            expect(within(dialogo).getByText('Operador AgroSafe')).toBeInTheDocument();
            expect(within(dialogo).getByText('01/10/2026 às 07:05')).toBeInTheDocument();
        });

        it('Cenário 3 — registro ativo não mostra nenhum campo de cancelamento', async () => {
            renderizar();

            const dialogo = await abrirDetalhes('Ver detalhes da aplicação de 10/10/2026');

            expect(within(dialogo).queryByText(/cancelamento/i)).not.toBeInTheDocument();
            expect(within(dialogo).queryByText('Cancelado por')).not.toBeInTheDocument();
            expect(within(dialogo).queryByText('Motivo')).not.toBeInTheDocument();
            expect(within(dialogo).getByText('Ativa')).toBeInTheDocument();
        });

        it('Cenário 3 — colheita ativa também não mostra campos de cancelamento', async () => {
            renderizar();

            const dialogo = await abrirDetalhes('Ver detalhes da colheita de 20/10/2026');

            expect(within(dialogo).queryByText(/cancelamento/i)).not.toBeInTheDocument();
            expect(within(dialogo).queryByText('Cancelado por')).not.toBeInTheDocument();
        });

        it('registro antigo, sem hora gravada, mostra "Não registrada" e mantém o autor', async () => {
            consultarHistorico.mockResolvedValue({
                ok: true,
                dados: [{ ...historicoMock[1], dataHoraRegistro: null }],
            });

            renderizar();

            const dialogo = await abrirDetalhes('Ver detalhes da aplicação de 10/10/2026');

            expect(within(dialogo).getByText('Gestor AgroSafe')).toBeInTheDocument();
            expect(within(dialogo).getByText('Não registrada')).toBeInTheDocument();
        });

        it('o Operador também consegue abrir os detalhes', async () => {
            usarPerfil('OPERADOR');

            renderizar();

            const dialogo = await abrirDetalhes('Ver detalhes da aplicação de 01/10/2026');

            expect(within(dialogo).getByText('Aplicação lançada no talhão errado')).toBeInTheDocument();
        });

        it('o botão Fechar esconde os detalhes', async () => {
            const usuario = userEvent.setup();
            renderizar();

            const dialogo = await abrirDetalhes('Ver detalhes da aplicação de 10/10/2026');
            await usuario.click(within(dialogo).getByRole('button', { name: 'Fechar' }));

            expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
        });

        it('depois de cancelar na tela, os detalhes mostram o motivo, o usuário logado e a hora', async () => {
            const usuario = userEvent.setup();
            cancelarAplicacao.mockResolvedValue({
                ok: true,
                dados: {
                    aplicacaoId: 2,
                    cancelada: true,
                    motivoCancelamento: 'Defensivo errado',
                    canceladaEm: '2026-10-12T09:30:00',
                },
            });

            renderizar();

            await usuario.click(await screen.findByRole('button', { name: 'Cancelar aplicação de 10/10/2026' }));
            const dialogoCancelar = await screen.findByRole('dialog');
            await usuario.type(within(dialogoCancelar).getByLabelText('Motivo do cancelamento'), 'Defensivo errado');
            await usuario.click(within(dialogoCancelar).getByRole('button', { name: 'Cancelar aplicação' }));
            await waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument());

            const dialogo = await abrirDetalhes('Ver detalhes da aplicação de 10/10/2026');

            expect(within(dialogo).getByRole('heading', { name: 'Dados do cancelamento' })).toBeInTheDocument();
            expect(within(dialogo).getByText('Defensivo errado')).toBeInTheDocument();
            expect(within(dialogo).getByText('Fulano')).toBeInTheDocument();
            expect(within(dialogo).getByText('12/10/2026 às 09:30')).toBeInTheDocument();
        });
    });

    describe('Cenário 3 — talhão sem registros', () => {
        it('mostra a mensagem de que não há registros', async () => {
            consultarHistorico.mockResolvedValue({ ok: true, dados: [] });

            renderizar();

            expect(
                await screen.findByText('Não há registros de aplicações ou colheitas neste talhão.'),
            ).toBeInTheDocument();
            expect(screen.queryByRole('table')).not.toBeInTheDocument();
            expect(screen.queryByRole('alert')).not.toBeInTheDocument();
        });
    });

    describe('Cenário 4 — Operador consulta em modo leitura', () => {
        it('Operador vê os registros, mas nenhum botão de cancelar', async () => {
            usarPerfil('OPERADOR');

            renderizar();

            await screen.findByRole('table');
            expect(linhasDaTabela()).toHaveLength(3);
            expect(screen.queryByRole('button', { name: /^Cancelar/ })).not.toBeInTheDocument();
            expect(screen.getByText(/só o Gestor cancela registros/)).toBeInTheDocument();
        });

        it('Gestor vê o botão de cancelar apenas nos registros ativos', async () => {
            renderizar();

            await screen.findByRole('table');

            expect(screen.getByRole('button', { name: 'Cancelar colheita de 20/10/2026' })).toBeInTheDocument();
            expect(screen.getByRole('button', { name: 'Cancelar aplicação de 10/10/2026' })).toBeInTheDocument();
            // O registro já cancelado não pode ser cancelado de novo.
            expect(screen.queryByRole('button', { name: 'Cancelar aplicação de 01/10/2026' })).not.toBeInTheDocument();
            expect(screen.queryByText(/só o Gestor cancela registros/)).not.toBeInTheDocument();
        });
    });

    describe('Cenário 5 — talhão inexistente', () => {
        it('mostra que o talhão não foi encontrado e não oferece tentar de novo', async () => {
            buscarTalhao.mockResolvedValue({ ok: false, status: 404, mensagem: 'Talhão não encontrado.', campos: {} });
            consultarHistorico.mockResolvedValue({ ok: false, status: 404, mensagem: 'Talhão não encontrado.', campos: {} });

            renderizar('/talhoes/999/historico');

            const alerta = await screen.findByRole('alert');
            expect(alerta).toHaveTextContent('Talhão não encontrado.');
            expect(screen.queryByRole('button', { name: 'Tentar de novo' })).not.toBeInTheDocument();
            expect(screen.queryByRole('table')).not.toBeInTheDocument();
        });

        it('permite voltar para a lista de talhões', async () => {
            const usuario = userEvent.setup();
            buscarTalhao.mockResolvedValue({ ok: false, status: 404, mensagem: 'Talhão não encontrado.', campos: {} });
            consultarHistorico.mockResolvedValue({ ok: false, status: 404, mensagem: 'Talhão não encontrado.', campos: {} });

            renderizar('/talhoes/999/historico');

            await screen.findByRole('alert');
            await usuario.click(screen.getByRole('link', { name: 'Voltar para talhões' }));

            expect(await screen.findByRole('heading', { name: 'Lista de talhões' })).toBeInTheDocument();
        });
    });

    describe('Carregamento e erros', () => {
        it('mostra "Carregando histórico..." enquanto espera a API', async () => {
            consultarHistorico.mockReturnValue(new Promise(() => {}));

            renderizar();

            expect(screen.getByRole('status')).toHaveTextContent('Carregando histórico...');
        });

        it('em erro de rede, mostra a mensagem e deixa tentar de novo', async () => {
            const usuario = userEvent.setup();
            consultarHistorico.mockResolvedValueOnce({
                ok: false,
                status: 0,
                mensagem: 'Não foi possível conectar ao servidor. Tente novamente.',
                campos: {},
            });

            renderizar();

            expect(await screen.findByRole('alert')).toHaveTextContent('Não foi possível conectar ao servidor.');

            await usuario.click(screen.getByRole('button', { name: 'Tentar de novo' }));

            expect(await screen.findByRole('table')).toBeInTheDocument();
            expect(consultarHistorico).toHaveBeenCalledTimes(2);
        });
    });

    describe('Cancelamento pelo Gestor', () => {
        it('exige o motivo antes de cancelar', async () => {
            const usuario = userEvent.setup();

            renderizar();

            await usuario.click(await screen.findByRole('button', { name: 'Cancelar aplicação de 10/10/2026' }));
            const dialogo = await screen.findByRole('dialog');
            await usuario.click(within(dialogo).getByRole('button', { name: 'Cancelar aplicação' }));

            expect(within(dialogo).getByText('O motivo do cancelamento é obrigatório')).toBeInTheDocument();
            expect(cancelarAplicacao).not.toHaveBeenCalled();
        });

        it('cancela a aplicação com o motivo e a mantém na lista marcada como cancelada', async () => {
            const usuario = userEvent.setup();
            cancelarAplicacao.mockResolvedValue({
                ok: true,
                dados: {
                    aplicacaoId: 2,
                    cancelada: true,
                    motivoCancelamento: 'Defensivo errado',
                    canceladaEm: '2026-10-12T09:30:00',
                },
            });

            renderizar();

            await usuario.click(await screen.findByRole('button', { name: 'Cancelar aplicação de 10/10/2026' }));
            const dialogo = await screen.findByRole('dialog');
            await usuario.type(within(dialogo).getByLabelText('Motivo do cancelamento'), '  Defensivo errado  ');
            await usuario.click(within(dialogo).getByRole('button', { name: 'Cancelar aplicação' }));

            await waitFor(() => expect(cancelarAplicacao).toHaveBeenCalledWith(2, 'Defensivo errado'));

            const linha = linhasDaTabela()[1];
            expect(await within(linha).findByText('Cancelada')).toBeInTheDocument();
            expect(within(linha).getByText('Motivo: Defensivo errado')).toBeInTheDocument();
            // O registro não some e o botão de cancelar dele desaparece.
            expect(linhasDaTabela()).toHaveLength(3);
            expect(screen.queryByRole('button', { name: 'Cancelar aplicação de 10/10/2026' })).not.toBeInTheDocument();
        });

        it('cancela uma colheita pelo serviço de colheitas', async () => {
            const usuario = userEvent.setup();
            cancelarColheita.mockResolvedValue({
                ok: true,
                dados: {
                    colheitaId: 10,
                    cancelada: true,
                    motivoCancelamento: 'Quantidade errada',
                    canceladaEm: '2026-10-21T14:00:00',
                },
            });

            renderizar();

            await usuario.click(await screen.findByRole('button', { name: 'Cancelar colheita de 20/10/2026' }));
            const dialogo = await screen.findByRole('dialog');
            await usuario.type(within(dialogo).getByLabelText('Motivo do cancelamento'), 'Quantidade errada');
            await usuario.click(within(dialogo).getByRole('button', { name: 'Cancelar colheita' }));

            await waitFor(() => expect(cancelarColheita).toHaveBeenCalledWith(10, 'Quantidade errada'));
            expect(cancelarAplicacao).not.toHaveBeenCalled();
            expect(await within(linhasDaTabela()[0]).findByText('Cancelada')).toBeInTheDocument();
        });

        it('mostra o erro da API no modal e não marca o registro como cancelado', async () => {
            const usuario = userEvent.setup();
            cancelarAplicacao.mockResolvedValue({
                ok: false,
                status: 409,
                mensagem: 'Esta aplicação já está cancelada.',
                campos: {},
            });

            renderizar();

            await usuario.click(await screen.findByRole('button', { name: 'Cancelar aplicação de 10/10/2026' }));
            const dialogo = await screen.findByRole('dialog');
            await usuario.type(within(dialogo).getByLabelText('Motivo do cancelamento'), 'Teste');
            await usuario.click(within(dialogo).getByRole('button', { name: 'Cancelar aplicação' }));

            expect(await within(dialogo).findByRole('alert')).toHaveTextContent('Esta aplicação já está cancelada.');
            expect(within(linhasDaTabela()[1]).queryByText('Cancelada')).not.toBeInTheDocument();
        });
    });
});