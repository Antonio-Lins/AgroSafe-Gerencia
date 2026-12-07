
import {
    render,
    screen,
    fireEvent,
} from '@testing-library/react';

import userEvent from '@testing-library/user-event';

import { MemoryRouter } from 'react-router-dom';

import {
    describe,
    it,
    expect,
    vi,
    beforeEach,
} from 'vitest';

import AplicacaoNova from '../pages/AplicacaoNova.jsx';

import {
    listarTalhoes,
} from '../../talhoes/services/talhaoService.js';

import {
    listarDefensivos,
} from '../../defensivos/services/defensivoService.js';

import {
    registrarAplicacao,
} from '../services/aplicacaoService.js';

import {
    ERRO_DE_REDE,
} from '../../../shared/services/erros.js';

vi.mock(
    '../../talhoes/services/talhaoService.js',
    () => ({
        listarTalhoes: vi.fn(),
    })
);

vi.mock(
    '../../defensivos/services/defensivoService.js',
    () => ({
        listarDefensivos: vi.fn(),
    })
);

vi.mock(
    '../services/aplicacaoService.js',
    () => ({
        registrarAplicacao: vi.fn(),
    })
);

const talhoesMock = [
    {
        id: 1,
        codigo: 'A1',
        cultura: 'Soja',
        estado: 'LIVRE',
        dataLiberacao: null,
    },
];

const defensivosMock = [
    {
        id: 2,
        nomeComercial: 'Produto A',
        principioAtivo: 'Principio A',
        diasCarencia: 15,
    },
];

const dadosAplicacao = {
    talhaoId: 1,
    defensivoId: 2,
    dataAplicacao: '2026-11-26',
};

function renderizarTela() {
    return render(
        <MemoryRouter initialEntries={['/aplicacoes/nova']}>
            <AplicacaoNova />
        </MemoryRouter>
    );
}

async function preencherFormulario() {

    const user = userEvent.setup();

    await screen.findByRole('option', {
        name: 'A1 — Soja',
    });

    await user.selectOptions(
        screen.getByLabelText('Talhão'),
        '1'
    );

    await user.selectOptions(
        screen.getByLabelText('Defensivo'),
        '2'
    );

    fireEvent.change(
        screen.getByLabelText('Data da aplicação'),
        {
            target: {
                value: dadosAplicacao.dataAplicacao,
            },
        }
    );

    return user;
}

function verificarCamposPreservados() {

    expect(
        screen.getByLabelText('Talhão')
    ).toHaveValue('1');

    expect(
        screen.getByLabelText('Defensivo')
    ).toHaveValue('2');

    expect(
        screen.getByLabelText('Data da aplicação')
    ).toHaveValue(dadosAplicacao.dataAplicacao);
}

describe('AplicacaoNova - RD-08', () => {

    beforeEach(() => {
        vi.resetAllMocks();

        listarTalhoes.mockResolvedValue({
            ok: true,
            dados: talhoesMock,
        });

        listarDefensivos.mockResolvedValue({
            ok: true,
            dados: defensivosMock,
        });
    });

    it('preserva os campos após falha de conexão', async () => {

        registrarAplicacao.mockResolvedValue({
            ok: false,
            ...ERRO_DE_REDE,
        });

        renderizarTela();

        const user = await preencherFormulario();

        await user.click(
            screen.getByRole('button', {
                name: 'Registrar aplicação',
            })
        );

        expect(
            await screen.findByRole('alert')
        ).toHaveTextContent(ERRO_DE_REDE.mensagem);

        verificarCamposPreservados();

        expect(
            screen.queryByText(
                'Aplicação registrada com sucesso!'
            )
        ).not.toBeInTheDocument();

        expect(
            screen.getByRole('button', {
                name: 'Registrar aplicação',
            })
        ).toBeEnabled();

        expect(registrarAplicacao)
            .toHaveBeenCalledTimes(1);
    });

    it('permite registrar novamente sem redigitar os dados', async () => {

        registrarAplicacao
            .mockResolvedValueOnce({
                ok: false,
                ...ERRO_DE_REDE,
            })
            .mockResolvedValueOnce({
                ok: true,
                dados: {
                    id: 10,
                    talhaoCodigo: 'A1',
                    defensivoNome: 'Produto A',
                    dataAplicacao: dadosAplicacao.dataAplicacao,
                    dataLiberacaoCalculada: '2026-12-11',
                    dataLiberacaoTalhao: '2026-12-11',
                },
            });

        renderizarTela();

        const user = await preencherFormulario();

        await user.click(
            screen.getByRole('button', {
                name: 'Registrar aplicação',
            })
        );

        expect(
            await screen.findByRole('alert')
        ).toHaveTextContent(ERRO_DE_REDE.mensagem);

        verificarCamposPreservados();

        // Nova tentativa, sem preencher os campos novamente.
        await user.click(
            screen.getByRole('button', {
                name: 'Registrar aplicação',
            })
        );

        expect(
            await screen.findByText(
                'Aplicação registrada com sucesso!'
            )
        ).toBeInTheDocument();

        expect(
            screen.queryByRole('alert')
        ).not.toBeInTheDocument();

        expect(registrarAplicacao)
            .toHaveBeenCalledTimes(2);

        expect(registrarAplicacao)
            .toHaveBeenNthCalledWith(1, dadosAplicacao);

        expect(registrarAplicacao)
            .toHaveBeenNthCalledWith(2, dadosAplicacao);
    });
});
