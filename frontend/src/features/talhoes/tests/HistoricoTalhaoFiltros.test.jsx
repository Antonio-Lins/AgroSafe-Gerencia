import { fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import HistoricoTalhao from '../pages/HistoricoTalhao.jsx';
import { useAuth } from '../../auth/AuthContext.jsx';
import { buscarTalhao, consultarHistorico } from '../services/talhaoService.js';
import { listarDefensivos } from '../../defensivos/services/defensivoService.js';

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

const defensivos = [
    { id: 7, nomeComercial: 'Produto A', principioAtivo: 'Glifosato', diasCarencia: 15 },
    { id: 8, nomeComercial: 'Produto B', principioAtivo: 'Atrazina', diasCarencia: 10 },
];

const colheita = {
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
};

const aplicacao = {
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
};

const MSG_PERIODO_INVALIDO = 'Período inválido: a data inicial não pode ser posterior à data final.';

function renderizar() {
    return render(
        <MemoryRouter initialEntries={['/talhoes/1/historico']}>
            <Routes>
                <Route path="/talhoes/:id/historico" element={<HistoricoTalhao />} />
            </Routes>
        </MemoryRouter>,
    );
}

const campoDataInicial = () => screen.getByLabelText('Data inicial');
const campoDataFinal = () => screen.getByLabelText('Data final');
const campoTipo = () => screen.getByLabelText('Tipo de registro');
const campoDefensivo = () => screen.getByLabelText('Defensivo');
const botaoAplicar = () => screen.getByRole('button', { name: 'Aplicar filtros' });
const botaoLimpar = () => screen.getByRole('button', { name: 'Limpar filtros' });

async function esperarHistorico() {
    await screen.findByRole('table');
}

describe('HistoricoTalhao - filtros (US-24)', () => {
    beforeEach(() => {
        vi.resetAllMocks();
        useAuth.mockReturnValue({ usuario: { nome: 'Fulano', perfil: 'GESTOR' }, ehGestor: true });
        buscarTalhao.mockResolvedValue({ ok: true, dados: talhaoA1 });
        consultarHistorico.mockResolvedValue({ ok: true, dados: [colheita, aplicacao] });
        listarDefensivos.mockResolvedValue({ ok: true, dados: defensivos });
    });

    it('mostra os controles de filtro e carrega os defensivos da API', async () => {
        renderizar();
        await esperarHistorico();

        expect(campoDataInicial()).toBeInTheDocument();
        expect(campoDataFinal()).toBeInTheDocument();
        expect(within(campoTipo()).getAllByRole('option').map((o) => o.textContent)).toEqual([
            'Todos',
            'Aplicação',
            'Colheita',
        ]);
        await waitFor(() => expect(within(campoDefensivo()).getAllByRole('option')).toHaveLength(3));
        expect(within(campoDefensivo()).getByRole('option', { name: 'Produto A' })).toBeInTheDocument();
        expect(botaoAplicar()).toBeInTheDocument();
        expect(botaoLimpar()).toBeInTheDocument();
    });

    it('a primeira consulta continua sem filtros', async () => {
        renderizar();
        await esperarHistorico();

        expect(consultarHistorico).toHaveBeenCalledTimes(1);
        expect(consultarHistorico).toHaveBeenCalledWith('1');
    });

    it('Cenário 1: aplica o período informado', async () => {
        const usuario = userEvent.setup();
        renderizar();
        await esperarHistorico();

        fireEvent.change(campoDataInicial(), { target: { value: '2026-10-01' } });
        fireEvent.change(campoDataFinal(), { target: { value: '2026-10-15' } });
        await usuario.click(botaoAplicar());

        await waitFor(() =>
            expect(consultarHistorico).toHaveBeenLastCalledWith('1', {
                dataInicio: '2026-10-01',
                dataFim: '2026-10-15',
                tipo: '',
                defensivoId: '',
            }),
        );
    });

    it('Cenário 1: aceita período de um único dia (data inicial igual à final)', async () => {
        const usuario = userEvent.setup();
        renderizar();
        await esperarHistorico();

        fireEvent.change(campoDataInicial(), { target: { value: '2026-10-10' } });
        fireEvent.change(campoDataFinal(), { target: { value: '2026-10-10' } });
        await usuario.click(botaoAplicar());

        await waitFor(() => expect(consultarHistorico).toHaveBeenCalledTimes(2));
        expect(screen.queryByText(MSG_PERIODO_INVALIDO)).not.toBeInTheDocument();
    });

    it('Cenário 2: filtra por tipo Aplicação e Colheita', async () => {
        const usuario = userEvent.setup();
        renderizar();
        await esperarHistorico();

        await usuario.selectOptions(campoTipo(), 'Aplicação');
        await usuario.click(botaoAplicar());
        await waitFor(() =>
            expect(consultarHistorico).toHaveBeenLastCalledWith('1', expect.objectContaining({ tipo: 'APLICACAO' })),
        );

        await usuario.selectOptions(campoTipo(), 'Colheita');
        await usuario.click(botaoAplicar());
        await waitFor(() =>
            expect(consultarHistorico).toHaveBeenLastCalledWith('1', expect.objectContaining({ tipo: 'COLHEITA' })),
        );
    });

    it('Cenário 3: filtra por defensivo', async () => {
        const usuario = userEvent.setup();
        renderizar();
        await esperarHistorico();
        await waitFor(() => expect(within(campoDefensivo()).getAllByRole('option')).toHaveLength(3));

        await usuario.selectOptions(campoDefensivo(), 'Produto A');
        await usuario.click(botaoAplicar());

        await waitFor(() =>
            expect(consultarHistorico).toHaveBeenLastCalledWith('1', expect.objectContaining({ defensivoId: '7' })),
        );
    });

    it('escolher o tipo Colheita desabilita e limpa o defensivo', async () => {
        const usuario = userEvent.setup();
        renderizar();
        await esperarHistorico();
        await waitFor(() => expect(within(campoDefensivo()).getAllByRole('option')).toHaveLength(3));

        await usuario.selectOptions(campoDefensivo(), 'Produto B');
        expect(campoDefensivo()).toHaveValue('8');

        await usuario.selectOptions(campoTipo(), 'Colheita');

        expect(campoDefensivo()).toBeDisabled();
        expect(campoDefensivo()).toHaveValue('');

        await usuario.selectOptions(campoTipo(), 'Todos');
        expect(campoDefensivo()).toBeEnabled();
    });

    it('Cenário 4: sem resultados mostra a mensagem específica do filtro', async () => {
        const usuario = userEvent.setup();
        renderizar();
        await esperarHistorico();

        consultarHistorico.mockResolvedValue({ ok: true, dados: [] });
        fireEvent.change(campoDataInicial(), { target: { value: '2027-01-01' } });
        await usuario.click(botaoAplicar());

        expect(await screen.findByText('Nenhum registro encontrado para os filtros aplicados.')).toBeInTheDocument();
        expect(screen.queryByText('Não há registros de aplicações ou colheitas neste talhão.')).not.toBeInTheDocument();
        expect(screen.queryByRole('table')).not.toBeInTheDocument();
    });

    it('talhão sem nenhum registro e sem filtros mantém a mensagem original', async () => {
        consultarHistorico.mockResolvedValue({ ok: true, dados: [] });
        renderizar();

        expect(await screen.findByText('Não há registros de aplicações ou colheitas neste talhão.')).toBeInTheDocument();
    });

    it('Cenário 5: data inicial posterior à final bloqueia a requisição e mostra o período inválido', async () => {
        const usuario = userEvent.setup();
        renderizar();
        await esperarHistorico();

        fireEvent.change(campoDataInicial(), { target: { value: '2026-10-31' } });
        fireEvent.change(campoDataFinal(), { target: { value: '2026-10-01' } });
        await usuario.click(botaoAplicar());

        expect(await screen.findByRole('alert')).toHaveTextContent(MSG_PERIODO_INVALIDO);
        // Só a consulta inicial: o filtro inválido não foi enviado e a lista segue na tela.
        expect(consultarHistorico).toHaveBeenCalledTimes(1);
        expect(screen.getByRole('table')).toBeInTheDocument();
    });

    it('Cenário 5: a mensagem de período inválido some ao corrigir a data', async () => {
        const usuario = userEvent.setup();
        renderizar();
        await esperarHistorico();

        fireEvent.change(campoDataInicial(), { target: { value: '2026-10-31' } });
        fireEvent.change(campoDataFinal(), { target: { value: '2026-10-01' } });
        await usuario.click(botaoAplicar());
        expect(await screen.findByRole('alert')).toBeInTheDocument();

        fireEvent.change(campoDataFinal(), { target: { value: '2026-11-30' } });
        expect(screen.queryByRole('alert')).not.toBeInTheDocument();

        await usuario.click(botaoAplicar());
        await waitFor(() =>
            expect(consultarHistorico).toHaveBeenLastCalledWith('1', {
                dataInicio: '2026-10-31',
                dataFim: '2026-11-30',
                tipo: '',
                defensivoId: '',
            }),
        );
    });

    it('Limpar filtros esvazia os campos e volta à consulta sem filtros', async () => {
        const usuario = userEvent.setup();
        renderizar();
        await esperarHistorico();

        fireEvent.change(campoDataInicial(), { target: { value: '2026-10-01' } });
        await usuario.selectOptions(campoTipo(), 'Aplicação');
        await usuario.click(botaoAplicar());
        await waitFor(() => expect(consultarHistorico).toHaveBeenCalledTimes(2));

        await usuario.click(botaoLimpar());

        expect(campoDataInicial()).toHaveValue('');
        expect(campoTipo()).toHaveValue('');
        await waitFor(() => expect(consultarHistorico).toHaveBeenCalledTimes(3));
        expect(consultarHistorico).toHaveBeenLastCalledWith('1');
    });

    it('se a lista de defensivos falhar, o filtro continua com "Todos os defensivos"', async () => {
        listarDefensivos.mockResolvedValue({ ok: false, status: 500, mensagem: 'Erro', campos: {} });
        renderizar();
        await esperarHistorico();

        expect(within(campoDefensivo()).getAllByRole('option')).toHaveLength(1);
        expect(within(campoDefensivo()).getByRole('option', { name: 'Todos os defensivos' })).toBeInTheDocument();
    });
});