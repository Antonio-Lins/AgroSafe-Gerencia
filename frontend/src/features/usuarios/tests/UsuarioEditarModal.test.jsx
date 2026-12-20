import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, it, expect, vi, beforeEach } from 'vitest';

import UsuarioEditarModal from '../components/UsuarioEditarModal.jsx';

const usuario = {
    id: 2,
    nome: 'Bruno Dias',
    email: 'bruno@fazenda.com',
    perfil: 'OPERADOR',
    ativo: true,
};

function renderizar(aoSalvar = vi.fn(), aoFechar = vi.fn()) {
    render(
        <UsuarioEditarModal
            usuario={usuario}
            aoSalvar={aoSalvar}
            aoFechar={aoFechar}
        />
    );

    return { aoSalvar, aoFechar };
}

const salvar = (user) => user.click(screen.getByRole('button', { name: 'Salvar' }));

describe('UsuarioEditarModal - US-30', () => {
    beforeEach(() => {
        vi.resetAllMocks();
    });

    it('abre com os dados atuais do usuário e sem campo de senha', () => {
        renderizar();

        expect(screen.getByLabelText('Nome')).toHaveValue('Bruno Dias');
        expect(screen.getByLabelText('E-mail')).toHaveValue('bruno@fazenda.com');
        expect(screen.getByLabelText('Perfil')).toHaveValue('OPERADOR');
        expect(screen.queryByLabelText(/senha/i)).not.toBeInTheDocument();
    });

    it('envia nome, e-mail e perfil alterados (sem espaços nas pontas)', async () => {
        const user = userEvent.setup();
        const { aoSalvar } = renderizar(vi.fn().mockResolvedValue({ ok: true }));

        await user.clear(screen.getByLabelText('Nome'));
        await user.type(screen.getByLabelText('Nome'), '  Bruno Souza  ');
        await user.selectOptions(screen.getByLabelText('Perfil'), 'GESTOR');
        await salvar(user);

        expect(aoSalvar).toHaveBeenCalledWith({
            nome: 'Bruno Souza',
            email: 'bruno@fazenda.com',
            perfil: 'GESTOR',
        });
    });

    it('indica os campos obrigatórios vazios e não chama a API', async () => {
        const user = userEvent.setup();
        const { aoSalvar } = renderizar();

        await user.clear(screen.getByLabelText('Nome'));
        await user.clear(screen.getByLabelText('E-mail'));
        await user.selectOptions(screen.getByLabelText('Perfil'), '');
        await salvar(user);

        expect(screen.getByText('O nome é obrigatório')).toBeInTheDocument();
        expect(screen.getByText('O e-mail é obrigatório')).toBeInTheDocument();
        expect(screen.getByText('O perfil é obrigatório')).toBeInTheDocument();
        expect(screen.getByLabelText('Nome')).toHaveClass('bad');
        expect(aoSalvar).not.toHaveBeenCalled();
    });

    it('recusa e-mail com formato inválido', async () => {
        const user = userEvent.setup();
        const { aoSalvar } = renderizar();

        await user.clear(screen.getByLabelText('E-mail'));
        await user.type(screen.getByLabelText('E-mail'), 'bruno');
        await salvar(user);

        expect(screen.getByText('Informe um e-mail válido')).toBeInTheDocument();
        expect(aoSalvar).not.toHaveBeenCalled();
    });

    it('mostra que o e-mail já está em uso embaixo do campo de e-mail', async () => {
        const user = userEvent.setup();
        renderizar(
            vi.fn().mockResolvedValue({
                ok: false,
                status: 409,
                mensagem: 'E-mail já está em uso.',
                campos: {},
            })
        );

        await salvar(user);

        expect(await screen.findByText('E-mail já está em uso.')).toBeInTheDocument();
        expect(screen.getByLabelText('E-mail')).toHaveClass('bad');
        expect(screen.queryByRole('alert')).not.toBeInTheDocument();
    });

    it('mostra o erro geral para as demais falhas (ex.: alterar o próprio perfil)', async () => {
        const user = userEvent.setup();
        renderizar(
            vi.fn().mockResolvedValue({
                ok: false,
                status: 422,
                mensagem: 'Não é possível alterar o próprio perfil.',
                campos: {},
            })
        );

        await salvar(user);

        expect(await screen.findByRole('alert')).toHaveTextContent(
            'Não é possível alterar o próprio perfil.'
        );
    });

    it('mostra os erros por campo devolvidos pela API (400)', async () => {
        const user = userEvent.setup();
        renderizar(
            vi.fn().mockResolvedValue({
                ok: false,
                status: 400,
                mensagem: 'Dados inválidos. Verifique os campos informados.',
                campos: { nome: 'O nome deve ter no máximo 150 caracteres' },
            })
        );

        await salvar(user);

        expect(
            await screen.findByText('O nome deve ter no máximo 150 caracteres')
        ).toBeInTheDocument();
    });

    it('cancelar fecha a janela sem salvar', async () => {
        const user = userEvent.setup();
        const { aoSalvar, aoFechar } = renderizar();

        await user.click(screen.getByRole('button', { name: 'Cancelar' }));

        expect(aoFechar).toHaveBeenCalled();
        expect(aoSalvar).not.toHaveBeenCalled();
    });

    it('exibe conflito de usuário inativo como erro geral', async () => {
        const user = userEvent.setup();

        renderizar(
            vi.fn().mockResolvedValue({
                ok: false,
                status: 409,
                mensagem: 'Não é possível editar um usuário inativo.',
                campos: {},
            })
        );

        await salvar(user);

        expect(await screen.findByRole('alert'))
            .toHaveTextContent(
                'Não é possível editar um usuário inativo.'
            );

        expect(screen.getByLabelText('E-mail'))
            .not.toHaveClass('bad');
    });
});