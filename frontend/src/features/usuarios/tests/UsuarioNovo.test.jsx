import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Routes, Route } from 'react-router-dom';
import { describe, it, expect, vi, beforeEach } from 'vitest';

import UsuarioNovo from '../pages/UsuarioNovo.jsx';
import { criarUsuario } from '../services/usuarioService.js';

vi.mock('../services/usuarioService.js', () => ({
    criarUsuario: vi.fn(),
}));

function renderizarTela() {
    return render(
        <MemoryRouter initialEntries={['/usuarios/novo']}>
            <Routes>
                <Route path="/usuarios/novo" element={<UsuarioNovo />} />
                <Route path="/" element={<h1>Painel de talhões</h1>} />
            </Routes>
        </MemoryRouter>
    );
}

async function preencherFormulario(user) {
    await user.type(screen.getByLabelText('Nome'), 'João Silva');
    await user.type(screen.getByLabelText('E-mail'), 'joao@fazenda.com');
    await user.type(screen.getByLabelText('Senha'), 'Senha@123');
    await user.selectOptions(screen.getByLabelText('Perfil'), 'OPERADOR');
}

async function cadastrar(user) {
    await user.click(screen.getByRole('button', { name: 'Cadastrar' }));
}

describe('UsuarioNovo - US-29', () => {
    beforeEach(() => {
        vi.resetAllMocks();
    });

    it('indica os campos obrigatórios vazios e não chama a API', async () => {
        const user = userEvent.setup();
        renderizarTela();

        await cadastrar(user);

        expect(screen.getByText('O nome é obrigatório')).toBeInTheDocument();
        expect(screen.getByText('O e-mail é obrigatório')).toBeInTheDocument();
        expect(screen.getByText('A senha é obrigatória')).toBeInTheDocument();
        expect(screen.getByText('O perfil é obrigatório')).toBeInTheDocument();
        expect(criarUsuario).not.toHaveBeenCalled();
    });

    it('recusa e-mail com formato inválido', async () => {
        const user = userEvent.setup();
        renderizarTela();

        await preencherFormulario(user);
        await user.clear(screen.getByLabelText('E-mail'));
        await user.type(screen.getByLabelText('E-mail'), 'joao');
        await cadastrar(user);

        expect(screen.getByText('Informe um e-mail válido')).toBeInTheDocument();
        expect(criarUsuario).not.toHaveBeenCalled();
    });

    it('recusa senha com menos de 8 caracteres', async () => {
        const user = userEvent.setup();
        renderizarTela();

        await preencherFormulario(user);
        await user.clear(screen.getByLabelText('Senha'));
        await user.type(screen.getByLabelText('Senha'), 'Ab@1234');
        await cadastrar(user);

        expect(
            screen.getByText('A senha deve ter de 8 a 72 caracteres')
        ).toBeInTheDocument();
        expect(criarUsuario).not.toHaveBeenCalled();
    });

    it('conta a senha em bytes: 40 letras com acento passam de 72 bytes', async () => {
        const user = userEvent.setup();
        renderizarTela();

        await preencherFormulario(user);
        await user.clear(screen.getByLabelText('Senha'));
        await user.type(screen.getByLabelText('Senha'), 'ã'.repeat(40));
        await cadastrar(user);

        expect(
            screen.getByText('A senha deve ter de 8 a 72 caracteres')
        ).toBeInTheDocument();
        expect(criarUsuario).not.toHaveBeenCalled();
    });

    it('cadastra o usuário, mostra o sucesso e limpa o formulário', async () => {
        criarUsuario.mockResolvedValue({
            ok: true,
            dados: { id: 7, nome: 'João Silva', email: 'joao@fazenda.com', perfil: 'OPERADOR' },
        });

        const user = userEvent.setup();
        renderizarTela();

        await preencherFormulario(user);
        await cadastrar(user);

        expect(criarUsuario).toHaveBeenCalledWith({
            nome: 'João Silva',
            email: 'joao@fazenda.com',
            senha: 'Senha@123',
            perfil: 'OPERADOR',
        });

        expect(
            await screen.findByText('Usuário João Silva cadastrado com sucesso.')
        ).toBeInTheDocument();

        expect(screen.getByLabelText('Nome')).toHaveValue('');
        expect(screen.getByLabelText('E-mail')).toHaveValue('');
        expect(screen.getByLabelText('Senha')).toHaveValue('');
        expect(screen.getByLabelText('Perfil')).toHaveValue('');
    });

    it('mostra que o e-mail já está em uso embaixo do campo de e-mail', async () => {
        criarUsuario.mockResolvedValue({
            ok: false,
            status: 409,
            mensagem: 'E-mail já está em uso.',
            campos: {},
        });

        const user = userEvent.setup();
        renderizarTela();

        await preencherFormulario(user);
        await cadastrar(user);

        expect(await screen.findByText('E-mail já está em uso.')).toBeInTheDocument();
        expect(screen.getByLabelText('E-mail')).toHaveClass('bad');
        expect(screen.queryByRole('alert')).not.toBeInTheDocument();
        expect(screen.queryByText(/cadastrado com sucesso/)).not.toBeInTheDocument();
    });

    it('mostra o erro geral quando a API recusa o acesso (403)', async () => {
        criarUsuario.mockResolvedValue({
            ok: false,
            status: 403,
            mensagem: 'Você não tem permissão para fazer isso.',
            campos: {},
        });

        const user = userEvent.setup();
        renderizarTela();

        await preencherFormulario(user);
        await cadastrar(user);

        expect(await screen.findByRole('alert')).toHaveTextContent(
            'Você não tem permissão para fazer isso.'
        );
    });

    it('volta ao início ao cancelar', async () => {
        const user = userEvent.setup();
        renderizarTela();

        await user.click(screen.getByRole('button', { name: 'Cancelar' }));

        expect(
            await screen.findByRole('heading', { name: 'Painel de talhões' })
        ).toBeInTheDocument();
        expect(criarUsuario).not.toHaveBeenCalled();
    });
});