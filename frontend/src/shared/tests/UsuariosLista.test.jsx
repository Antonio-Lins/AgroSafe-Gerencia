import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Routes, Route } from 'react-router-dom';
import { describe, it, expect, vi, beforeEach } from 'vitest';

import UsuariosLista from '../pages/UsuariosLista.jsx';
import { listarUsuarios } from '../services/usuarioService.js';

vi.mock('../services/usuarioService.js', () => ({
    listarUsuarios: vi.fn(),
}));

const usuarios = [
    { id: 1, nome: 'Ana Souza', email: 'ana@fazenda.com', perfil: 'GESTOR', ativo: true },
    { id: 2, nome: 'Bruno Dias', email: 'bruno@fazenda.com', perfil: 'OPERADOR', ativo: true },
    { id: 3, nome: 'Carla Reis', email: 'carla@fazenda.com', perfil: 'OPERADOR', ativo: false },
];

function renderizarTela() {
    return render(
        <MemoryRouter initialEntries={['/gestao/usuarios']}>
            <Routes>
                <Route path="/gestao/usuarios" element={<UsuariosLista />} />
                <Route path="/usuarios/novo" element={<h1>Cadastro de usuário</h1>} />
            </Routes>
        </MemoryRouter>
    );
}

describe('UsuariosLista - US-32', () => {
    beforeEach(() => {
        vi.resetAllMocks();
    });

    it('mostra o carregamento enquanto consulta a API', () => {
        listarUsuarios.mockReturnValue(new Promise(() => {}));

        renderizarTela();

        expect(screen.getByRole('status')).toHaveTextContent('Carregando usuários...');
    });

    it('lista nome, e-mail, perfil e situação de cada usuário', async () => {
        listarUsuarios.mockResolvedValue({ ok: true, dados: usuarios });

        renderizarTela();

        const linhaAna = (await screen.findByText('Ana Souza')).closest('tr');
        expect(within(linhaAna).getByText('ana@fazenda.com')).toBeInTheDocument();
        expect(within(linhaAna).getByText('Gestor')).toBeInTheDocument();
        expect(within(linhaAna).getByText('Ativo')).toBeInTheDocument();

        const linhaBruno = screen.getByText('Bruno Dias').closest('tr');
        expect(within(linhaBruno).getByText('Operador')).toBeInTheDocument();

        expect(screen.getByText('3 usuários cadastrados')).toBeInTheDocument();
    });

    it('não exibe nenhuma coluna ou valor de senha', async () => {
        listarUsuarios.mockResolvedValue({ ok: true, dados: usuarios });

        renderizarTela();

        await screen.findByText('Ana Souza');

        expect(screen.queryByText(/senha/i)).not.toBeInTheDocument();
        expect(screen.queryByText(/hash/i)).not.toBeInTheDocument();
    });

    it('identifica usuários inativos e não oferece reativar ou excluir', async () => {
        listarUsuarios.mockResolvedValue({ ok: true, dados: usuarios });

        renderizarTela();

        const linhaCarla = (await screen.findByText('Carla Reis')).closest('tr');

        expect(within(linhaCarla).getByText('Inativo')).toBeInTheDocument();
        expect(within(linhaCarla).queryByRole('button')).not.toBeInTheDocument();
        expect(screen.queryByRole('button', { name: /reativar|excluir/i })).not.toBeInTheDocument();
    });

    it('com apenas o meu usuário, mostra a linha e a opção de cadastrar um novo', async () => {
        listarUsuarios.mockResolvedValue({ ok: true, dados: [usuarios[0]] });

        renderizarTela();

        expect(await screen.findByText('Ana Souza')).toBeInTheDocument();
        expect(screen.getByText('1 usuário cadastrado')).toBeInTheDocument();
        expect(screen.getAllByRole('row')).toHaveLength(2); // cabeçalho + 1 usuário
        expect(screen.getByRole('button', { name: 'Novo usuário' })).toBeInTheDocument();
    });

    it('o botão Novo usuário leva ao cadastro', async () => {
        const user = userEvent.setup();
        listarUsuarios.mockResolvedValue({ ok: true, dados: usuarios });

        renderizarTela();

        await screen.findByText('Ana Souza');
        await user.click(screen.getByRole('button', { name: 'Novo usuário' }));

        expect(screen.getByRole('heading', { name: 'Cadastro de usuário' })).toBeInTheDocument();
    });

    it('em caso de falha, mostra o erro e permite tentar novamente', async () => {
        const user = userEvent.setup();
        listarUsuarios
            .mockResolvedValueOnce({
                ok: false,
                status: 0,
                mensagem: 'Não foi possível conectar ao servidor. Tente novamente.',
                campos: {},
            })
            .mockResolvedValueOnce({ ok: true, dados: usuarios });

        renderizarTela();

        expect(await screen.findByRole('alert')).toHaveTextContent(
            'Não foi possível conectar ao servidor. Tente novamente.'
        );

        await user.click(screen.getByRole('button', { name: 'Tentar novamente' }));

        expect(await screen.findByText('Ana Souza')).toBeInTheDocument();
        expect(screen.queryByRole('alert')).not.toBeInTheDocument();
        expect(listarUsuarios).toHaveBeenCalledTimes(2);
    });
});