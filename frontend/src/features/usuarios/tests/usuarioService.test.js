import { describe, it, expect, vi, beforeEach } from 'vitest';

import { apiFetch } from '../../../shared/services/api.js';
import { atualizarUsuario, criarUsuario, listarUsuarios } from '../services/usuarioService.js';

vi.mock('../../../shared/services/api.js', () => ({
    apiFetch: vi.fn(),
}));

const usuario = {
    nome: 'João Silva',
    email: 'joao@fazenda.com',
    senha: 'Senha@123',
    perfil: 'OPERADOR',
};

describe('usuarioService - US-29', () => {
    beforeEach(() => {
        vi.resetAllMocks();
    });

    it('envia os dados ao endpoint de usuários', async () => {
        apiFetch.mockResolvedValue({
            ok: true,
            status: 201,
            json: async () => ({ id: 7, nome: 'João Silva', email: 'joao@fazenda.com', perfil: 'OPERADOR' }),
        });

        const resultado = await criarUsuario(usuario);

        expect(apiFetch).toHaveBeenCalledWith('/usuarios', {
            method: 'POST',
            body: JSON.stringify(usuario),
        });
        expect(resultado.ok).toBe(true);
        expect(resultado.dados.id).toBe(7);
    });

    it('retorna a mensagem de e-mail já em uso (409)', async () => {
        apiFetch.mockResolvedValue({
            ok: false,
            status: 409,
            json: async () => ({ detail: 'E-mail já está em uso.' }),
        });

        const resultado = await criarUsuario(usuario);

        expect(resultado.ok).toBe(false);
        expect(resultado.status).toBe(409);
        expect(resultado.mensagem).toBe('E-mail já está em uso.');
    });

    it('retorna os erros de campos obrigatórios (400)', async () => {
        apiFetch.mockResolvedValue({
            ok: false,
            status: 400,
            json: async () => ({
                detail: 'Dados inválidos.',
                campos: { nome: 'O nome é obrigatório', perfil: 'O perfil é obrigatório' },
            }),
        });

        const resultado = await criarUsuario({});

        expect(resultado.ok).toBe(false);
        expect(resultado.status).toBe(400);
        expect(resultado.campos.nome).toBe('O nome é obrigatório');
        expect(resultado.campos.perfil).toBe('O perfil é obrigatório');
    });

    it('usa mensagem padrão quando o Operador não tem permissão (403)', async () => {
        apiFetch.mockResolvedValue({
            ok: false,
            status: 403,
            json: async () => ({}),
        });

        const resultado = await criarUsuario(usuario);

        expect(resultado.ok).toBe(false);
        expect(resultado.status).toBe(403);
        expect(resultado.mensagem).toBe('Você não tem permissão para fazer isso.');
    });

    it('trata falha de conexão com o servidor', async () => {
        apiFetch.mockRejectedValue(new Error('Falha de conexão'));

        const resultado = await criarUsuario(usuario);

        expect(resultado.ok).toBe(false);
        expect(resultado.status).toBe(0);
        expect(resultado.mensagem).toContain('Não foi possível conectar');
    });
});


describe('usuarioService - US-32 (listar)', () => {
    beforeEach(() => {
        vi.resetAllMocks();
    });

    it('busca a lista no endpoint de usuários', async () => {
        const lista = [
            { id: 1, nome: 'Ana', email: 'ana@fazenda.com', perfil: 'GESTOR', ativo: true },
        ];
        apiFetch.mockResolvedValue({ ok: true, status: 200, json: async () => lista });

        const resultado = await listarUsuarios();

        expect(apiFetch).toHaveBeenCalledWith('/usuarios');
        expect(resultado).toEqual({ ok: true, dados: lista });
    });

    it('retorna a mensagem de acesso negado (403)', async () => {
        apiFetch.mockResolvedValue({ ok: false, status: 403, json: async () => ({}) });

        const resultado = await listarUsuarios();

        expect(resultado.ok).toBe(false);
        expect(resultado.status).toBe(403);
        expect(resultado.mensagem).toBe('Você não tem permissão para fazer isso.');
    });

    it('retorna erro de rede quando a API não responde', async () => {
        apiFetch.mockRejectedValue(new Error('falha'));

        const resultado = await listarUsuarios();

        expect(resultado.ok).toBe(false);
        expect(resultado.status).toBe(0);
        expect(resultado.mensagem).toBe('Não foi possível conectar ao servidor. Tente novamente.');
    });

    it('retorna erro quando o corpo da resposta é inválido', async () => {
        apiFetch.mockResolvedValue({
            ok: true,
            status: 200,
            json: async () => {
                throw new Error('json inválido');
            },
        });

        const resultado = await listarUsuarios();

        expect(resultado.ok).toBe(false);
        expect(resultado.mensagem).toBe('A resposta do servidor é inválida.');
    });
});


describe('usuarioService - US-30 (editar)', () => {
    const edicao = { nome: 'João Souza', email: 'joao@fazenda.com', perfil: 'GESTOR' };

    beforeEach(() => {
        vi.resetAllMocks();
    });

    it('envia os dados por PUT ao endpoint do usuário', async () => {
        apiFetch.mockResolvedValue({
            ok: true,
            status: 200,
            json: async () => ({ id: 7, ...edicao, ativo: true }),
        });

        const resultado = await atualizarUsuario(7, edicao);

        expect(apiFetch).toHaveBeenCalledWith('/usuarios/7', {
            method: 'PUT',
            body: JSON.stringify(edicao),
        });
        expect(resultado.ok).toBe(true);
        expect(resultado.dados.nome).toBe('João Souza');
    });

    it('retorna a mensagem de e-mail já em uso (409)', async () => {
        apiFetch.mockResolvedValue({
            ok: false,
            status: 409,
            json: async () => ({ detail: 'E-mail já está em uso.' }),
        });

        const resultado = await atualizarUsuario(7, edicao);

        expect(resultado.ok).toBe(false);
        expect(resultado.status).toBe(409);
        expect(resultado.mensagem).toBe('E-mail já está em uso.');
    });

    it('retorna os erros de campos obrigatórios (400)', async () => {
        apiFetch.mockResolvedValue({
            ok: false,
            status: 400,
            json: async () => ({
                detail: 'Dados inválidos.',
                campos: { nome: 'O nome é obrigatório' },
            }),
        });

        const resultado = await atualizarUsuario(7, { ...edicao, nome: '' });

        expect(resultado.ok).toBe(false);
        expect(resultado.campos.nome).toBe('O nome é obrigatório');
    });

    it('usa mensagem padrão quando o Operador não tem permissão (403)', async () => {
        apiFetch.mockResolvedValue({ ok: false, status: 403, json: async () => ({}) });

        const resultado = await atualizarUsuario(7, edicao);

        expect(resultado.ok).toBe(false);
        expect(resultado.status).toBe(403);
        expect(resultado.mensagem).toBe('Você não tem permissão para fazer isso.');
    });

    it('trata falha de conexão com o servidor', async () => {
        apiFetch.mockRejectedValue(new Error('falha'));

        const resultado = await atualizarUsuario(7, edicao);

        expect(resultado.ok).toBe(false);
        expect(resultado.status).toBe(0);
        expect(resultado.mensagem).toBe('Não foi possível conectar ao servidor. Tente novamente.');
    });

    it('retorna erro quando o corpo da resposta é inválido', async () => {
        apiFetch.mockResolvedValue({
            ok: true,
            status: 200,
            json: async () => {
                throw new Error('json inválido');
            },
        });

        const resultado = await atualizarUsuario(7, edicao);

        expect(resultado.ok).toBe(false);
        expect(resultado.mensagem).toBe('A resposta do servidor é inválida.');
    });
});
