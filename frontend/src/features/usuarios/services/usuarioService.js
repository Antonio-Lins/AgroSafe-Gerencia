import { apiFetch } from '../../../shared/services/api.js';
import { ERRO_DE_REDE, extrairErro } from '../../../shared/services/erros.js';

/**
 * Resultado: { ok: true, dados } ou { ok: false, status, mensagem, campos }.
 * Erros esperados do cadastro:
 *  - 400: campos obrigatórios vazios (detalhe em "campos")
 *  - 403: sem permissão (perfil Operador)
 *  - 409: e-mail já em uso
 */
export async function criarUsuario(usuario) {
    let resposta;

    try {
        resposta = await apiFetch('/usuarios', {
            method: 'POST',
            body: JSON.stringify(usuario),
        });
    } catch {
        return { ok: false, ...ERRO_DE_REDE };
    }

    if (!resposta.ok) {
        return { ok: false, ...(await extrairErro(resposta)) };
    }

    try {
        return { ok: true, dados: await resposta.json() };
    } catch {
        return {
            ok: false,
            status: resposta.status,
            mensagem: 'A resposta do servidor é inválida.',
            campos: {},
        };
    }
}

/**
 * lista os usuários (ativos e inativos), já ordenados pelo servidor.
 * Resultado: { ok: true, dados: [...] } ou { ok: false, status, mensagem, campos }.
 * Erros esperados: 401 (sem login) e 403 (perfil Operador).
 */
export async function listarUsuarios() {
    let resposta;

    try {
        resposta = await apiFetch('/usuarios');
    } catch {
        return { ok: false, ...ERRO_DE_REDE };
    }

    if (!resposta.ok) {
        return { ok: false, ...(await extrairErro(resposta)) };
    }

    try {
        return { ok: true, dados: await resposta.json() };
    } catch {
        return {
            ok: false,
            status: resposta.status,
            mensagem: 'A resposta do servidor é inválida.',
            campos: {},
        };
    }
}


/**
 * US-30: edita nome, e-mail e perfil de um usuário (somente Gestor)
 * Resultado: { ok: true, dados } ou { ok: false, status, mensagem, campos }.
 * Erros esperados:
 *  - 400: campo obrigatório vazio ou inválido (detalhe em "campos")
 *  - 403: sem permissão (perfil Operador)
 *  - 404: usuário não encontrado
 *  - 409: e-mail já em uso
 *  - 422: regra de negócio (ex.: Gestor alterando o próprio perfil)
 */
export async function atualizarUsuario(id, usuario) {
    let resposta;

    try {
        resposta = await apiFetch(`/usuarios/${id}`, {
            method: 'PUT',
            body: JSON.stringify(usuario),
        });
    } catch {
        return { ok: false, ...ERRO_DE_REDE };
    }

    if (!resposta.ok) {
        return { ok: false, ...(await extrairErro(resposta)) };
    }

    try {
        return { ok: true, dados: await resposta.json() };
    } catch {
        return {
            ok: false,
            status: resposta.status,
            mensagem: 'A resposta do servidor é inválida.',
            campos: {},
        };
    }
}

/**
 * US-31: desativa um usuário sem excluir seu cadastro.
 * Resultado: { ok: true, dados } ou
 * { ok: false, status, mensagem, campos }.
 */
export async function desativarUsuario(id) {
    let resposta;

    try {
        resposta = await apiFetch(`/usuarios/${id}/desativacao`, {
            method: 'PATCH',
        });
    } catch {
        return { ok: false, ...ERRO_DE_REDE };
    }

    if (!resposta.ok) {
        return { ok: false, ...(await extrairErro(resposta)) };
    }

    try {
        const dados = await resposta.json();

        if (dados?.id !== id || dados.ativo !== false) {
            throw new Error('Resposta inválida');
        }

        return { ok: true, dados };
    } catch {
        return {
            ok: false,
            status: resposta.status,
            mensagem: 'A resposta do servidor é inválida.',
            campos: {},
        };
    }
}