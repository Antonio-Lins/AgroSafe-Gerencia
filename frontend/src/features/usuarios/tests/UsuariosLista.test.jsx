import { render, screen, within, waitFor, act } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Routes, Route } from 'react-router-dom';
import { describe, it, expect, vi, beforeEach } from 'vitest';

import UsuariosLista from '../pages/UsuariosLista.jsx';
import { atualizarUsuario, listarUsuarios, desativarUsuario } from '../services/usuarioService.js';

vi.mock('../services/usuarioService.js', () => ({
    listarUsuarios: vi.fn(),
    atualizarUsuario: vi.fn(),
    desativarUsuario: vi.fn(),
}));

vi.mock('../../auth/AuthContext.jsx', () => ({
    useAuth: () => ({
        usuario: {
            id: 1,
            nome: 'Ana Souza',
            perfil: 'GESTOR',
            ativo: true,
        },
    }),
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


describe('UsuariosLista - US-30 (editar)', () => {
    beforeEach(() => {
        vi.resetAllMocks();
    });

    async function abrirEdicao(user, nome) {
        await screen.findByText(nome);
        await user.click(screen.getByRole('button', { name: `Editar usuário ${nome}` }));
    }

    it('oferece Editar só para usuários ativos', async () => {
        listarUsuarios.mockResolvedValue({ ok: true, dados: usuarios });

        renderizarTela();

        await screen.findByText('Ana Souza');

        expect(screen.getByRole('button', { name: 'Editar usuário Ana Souza' })).toBeInTheDocument();
        expect(screen.getByRole('button', { name: 'Editar usuário Bruno Dias' })).toBeInTheDocument();
        expect(
            screen.queryByRole('button', { name: 'Editar usuário Carla Reis' })
        ).not.toBeInTheDocument();
    });

    it('abre a janela com os dados do usuário escolhido', async () => {
        const user = userEvent.setup();
        listarUsuarios.mockResolvedValue({ ok: true, dados: usuarios });

        renderizarTela();
        await abrirEdicao(user, 'Bruno Dias');

        expect(screen.getByRole('heading', { name: 'Editar usuário' })).toBeInTheDocument();
        expect(screen.getByLabelText('Nome')).toHaveValue('Bruno Dias');
        expect(screen.getByLabelText('E-mail')).toHaveValue('bruno@fazenda.com');
        expect(screen.getByLabelText('Perfil')).toHaveValue('OPERADOR');
    });

    it('salva a alteração, fecha a janela e a listagem exibe os novos dados', async () => {
        const user = userEvent.setup();
        listarUsuarios
            .mockResolvedValueOnce({ ok: true, dados: usuarios })
            .mockResolvedValueOnce({
                ok: true,
                dados: [
                    usuarios[0],
                    { ...usuarios[1], nome: 'Bruno Souza', perfil: 'GESTOR' },
                    usuarios[2],
                ],
            });
        atualizarUsuario.mockResolvedValue({ ok: true, dados: {} });

        renderizarTela();
        await abrirEdicao(user, 'Bruno Dias');

        await user.clear(screen.getByLabelText('Nome'));
        await user.type(screen.getByLabelText('Nome'), 'Bruno Souza');
        await user.selectOptions(screen.getByLabelText('Perfil'), 'GESTOR');
        await user.click(screen.getByRole('button', { name: 'Salvar' }));

        expect(atualizarUsuario).toHaveBeenCalledWith(2, {
            nome: 'Bruno Souza',
            email: 'bruno@fazenda.com',
            perfil: 'GESTOR',
        });

        const linha = (await screen.findByText('Bruno Souza')).closest('tr');
        expect(within(linha).getByText('Gestor')).toBeInTheDocument();
        expect(screen.queryByText('Bruno Dias')).not.toBeInTheDocument();
        expect(screen.queryByRole('heading', { name: 'Editar usuário' })).not.toBeInTheDocument();
        expect(screen.getByText('Usuário atualizado.')).toBeInTheDocument();
        expect(listarUsuarios).toHaveBeenCalledTimes(2);
    });

    it('com e-mail em uso, mantém a janela aberta e não altera a listagem', async () => {
        const user = userEvent.setup();
        listarUsuarios.mockResolvedValue({ ok: true, dados: usuarios });
        atualizarUsuario.mockResolvedValue({
            ok: false,
            status: 409,
            mensagem: 'E-mail já está em uso.',
            campos: {},
        });

        renderizarTela();
        await abrirEdicao(user, 'Bruno Dias');

        await user.clear(screen.getByLabelText('E-mail'));
        await user.type(screen.getByLabelText('E-mail'), 'ana@fazenda.com');
        await user.click(screen.getByRole('button', { name: 'Salvar' }));

        expect(await screen.findByText('E-mail já está em uso.')).toBeInTheDocument();
        expect(screen.getByRole('heading', { name: 'Editar usuário' })).toBeInTheDocument();
        expect(listarUsuarios).toHaveBeenCalledTimes(1);
    });

    it('com campo obrigatório vazio, indica o campo e não chama a API', async () => {
        const user = userEvent.setup();
        listarUsuarios.mockResolvedValue({ ok: true, dados: usuarios });

        renderizarTela();
        await abrirEdicao(user, 'Bruno Dias');

        await user.clear(screen.getByLabelText('Nome'));
        await user.click(screen.getByRole('button', { name: 'Salvar' }));

        expect(screen.getByText('O nome é obrigatório')).toBeInTheDocument();
        expect(atualizarUsuario).not.toHaveBeenCalled();
    });

    it('cancelar fecha a janela e mantém os dados', async () => {
        const user = userEvent.setup();
        listarUsuarios.mockResolvedValue({ ok: true, dados: usuarios });

        renderizarTela();
        await abrirEdicao(user, 'Bruno Dias');

        await user.click(screen.getByRole('button', { name: 'Cancelar' }));

        expect(screen.queryByRole('heading', { name: 'Editar usuário' })).not.toBeInTheDocument();
        expect(screen.getByText('Bruno Dias')).toBeInTheDocument();
        expect(atualizarUsuario).not.toHaveBeenCalled();
    });
});

describe('UsuariosLista - US-31 (desativar)', () => {
    beforeEach(() => {
        vi.resetAllMocks();
    });

    async function abrirDesativacao(user, nome = 'Bruno Dias') {
        await screen.findByText(nome);

        await user.click(
            screen.getByRole('button', {
                name: `Desativar usuário ${nome}`,
            })
        );

        return screen.findByRole('dialog');
    }

    it('oferece desativação apenas para outros usuários ativos', async () => {
        listarUsuarios.mockResolvedValue({
            ok: true,
            dados: [
                ...usuarios,
                {
                    id: 4,
                    nome: 'Daniel Costa',
                    email: 'daniel@fazenda.com',
                    perfil: 'GESTOR',
                    ativo: true,
                },
            ],
        });

        renderizarTela();

        await screen.findByText('Ana Souza');

        // Próprio Gestor.
        expect(screen.queryByRole('button', {
            name: 'Desativar usuário Ana Souza',
        })).not.toBeInTheDocument();

        // Operador ativo.
        expect(screen.getByRole('button', {
            name: 'Desativar usuário Bruno Dias',
        })).toBeInTheDocument();

        // Usuário inativo.
        expect(screen.queryByRole('button', {
            name: 'Desativar usuário Carla Reis',
        })).not.toBeInTheDocument();

        // Outro Gestor ativo.
        expect(screen.getByRole('button', {
            name: 'Desativar usuário Daniel Costa',
        })).toBeInTheDocument();
    });

    it('cancelar a confirmação não desativa o usuário', async () => {
        const user = userEvent.setup();

        listarUsuarios.mockResolvedValue({
            ok: true,
            dados: usuarios,
        });

        renderizarTela();

        const modal = await abrirDesativacao(user);

        expect(within(modal).getByRole('heading', {
            name: 'Desativar usuário?',
        })).toBeInTheDocument();

        expect(within(modal).getByText('Bruno Dias'))
            .toBeInTheDocument();

        expect(within(modal).getByText(
            /registros históricos serão preservados/i
        )).toBeInTheDocument();

        await user.click(
            within(modal).getByRole('button', {
                name: 'Cancelar',
            })
        );

        expect(screen.queryByRole('dialog'))
            .not.toBeInTheDocument();

        expect(desativarUsuario).not.toHaveBeenCalled();

        const linha = screen.getByText('Bruno Dias').closest('tr');

        expect(within(linha).getByText('Ativo'))
            .toBeInTheDocument();
    });

    it('confirma a desativação e atualiza a listagem', async () => {
        const user = userEvent.setup();

        const usuarioInativo = {
            ...usuarios[1],
            ativo: false,
        };

        listarUsuarios
            .mockResolvedValueOnce({
                ok: true,
                dados: usuarios,
            })
            .mockResolvedValueOnce({
                ok: true,
                dados: [
                    usuarios[0],
                    usuarioInativo,
                    usuarios[2],
                ],
            });

        desativarUsuario.mockResolvedValue({
            ok: true,
            dados: usuarioInativo,
        });

        renderizarTela();

        const modal = await abrirDesativacao(user);

        await user.click(
            within(modal).getByRole('button', {
                name: 'Desativar',
            })
        );

        expect(desativarUsuario).toHaveBeenCalledWith(2);
        expect(desativarUsuario).toHaveBeenCalledTimes(1);

        expect(await screen.findByText(
            'Usuário desativado com sucesso.'
        )).toBeInTheDocument();

        const linha = screen.getByText('Bruno Dias').closest('tr');

        expect(within(linha).getByText('Inativo'))
            .toBeInTheDocument();

        expect(within(linha).queryByRole('button'))
            .not.toBeInTheDocument();

        expect(screen.queryByRole('dialog'))
            .not.toBeInTheDocument();

        expect(screen.getByText('3 usuários cadastrados'))
            .toBeInTheDocument();

        expect(listarUsuarios).toHaveBeenCalledTimes(2);
    });

    it('mantém a situação inativa mesmo se a recarga falhar', async () => {
        const user = userEvent.setup();

        listarUsuarios
            .mockResolvedValueOnce({
                ok: true,
                dados: usuarios,
            })
            .mockResolvedValueOnce({
                ok: false,
                status: 0,
                mensagem: 'Falha ao atualizar a listagem.',
                campos: {},
            });

        desativarUsuario.mockResolvedValue({
            ok: true,
            dados: {
                ...usuarios[1],
                ativo: false,
            },
        });

        renderizarTela();

        const modal = await abrirDesativacao(user);

        await user.click(
            within(modal).getByRole('button', {
                name: 'Desativar',
            })
        );

        expect(await screen.findByRole('alert'))
            .toHaveTextContent('Falha ao atualizar a listagem.');

        const linha = screen.getByText('Bruno Dias').closest('tr');

        expect(within(linha).getByText('Inativo'))
            .toBeInTheDocument();

        expect(within(linha).queryByRole('button'))
            .not.toBeInTheDocument();

        expect(screen.getByRole('button', {
            name: 'Tentar novamente',
        })).toBeInTheDocument();
    });

    it.each([
        [
            409,
            'Não é possível desativar o último Gestor ativo.',
        ],
        [
            0,
            'Não foi possível conectar ao servidor. Tente novamente.',
        ],
    ])('mantém o modal aberto após uma falha de status %i', async (
        status,
        mensagem
    ) => {
        const user = userEvent.setup();

        listarUsuarios.mockResolvedValue({
            ok: true,
            dados: usuarios,
        });

        desativarUsuario.mockResolvedValue({
            ok: false,
            status,
            mensagem,
            campos: {},
        });

        renderizarTela();

        const modal = await abrirDesativacao(user);

        await user.click(
            within(modal).getByRole('button', {
                name: 'Desativar',
            })
        );

        expect(await within(modal).findByRole('alert'))
            .toHaveTextContent(mensagem);

        expect(modal).toBeInTheDocument();

        expect(within(modal).getByRole('button', {
            name: 'Desativar',
        })).toBeEnabled();

        expect(listarUsuarios).toHaveBeenCalledTimes(1);

        const linha = screen.getByText('Bruno Dias', {
            selector: 'td',
        }).closest('tr');

        expect(within(linha).getByText('Ativo'))
            .toBeInTheDocument();
    });

    it('impede confirmações repetidas enquanto a requisição está pendente', async () => {
        const user = userEvent.setup();

        listarUsuarios.mockResolvedValue({
            ok: true,
            dados: usuarios,
        });

        let resolver;

        desativarUsuario.mockReturnValue(
            new Promise((resolve) => {
                resolver = resolve;
            })
        );

        renderizarTela();

        const modal = await abrirDesativacao(user);

        await user.click(
            within(modal).getByRole('button', {
                name: 'Desativar',
            })
        );

        const botao = within(modal).getByRole('button', {
            name: 'Desativando...',
        });

        expect(botao).toBeDisabled();

        expect(within(modal).getByRole('button', {
            name: 'Cancelar',
        })).toBeDisabled();

        await user.click(botao);

        expect(desativarUsuario).toHaveBeenCalledTimes(1);

        await act(async () => {
            resolver({
                ok: false,
                status: 500,
                mensagem: 'Falha no servidor.',
                campos: {},
            });
        });

        await waitFor(() => {
            expect(within(modal).getByRole('button', {
                name: 'Desativar',
            })).toBeEnabled();
        });
    });
});