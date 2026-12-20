import { useState } from 'react';

import Modal from '../../../shared/components/Modal.jsx';

import '../../../styles/usuarios.css';

/**
 * US-30: edição de nome, e-mail e perfil de um usuário.
 * - usuario: o usuário que está sendo editado
 * - aoSalvar(dados): faz a chamada à API e devolve { ok, status, mensagem, campos }
 */
export default function UsuarioEditarModal({ usuario, aoSalvar, aoFechar }) {
    const [nome, setNome] = useState(usuario.nome ?? '');
    const [email, setEmail] = useState(usuario.email ?? '');
    const [perfil, setPerfil] = useState(usuario.perfil ?? '');

    const [erros, setErros] = useState({});
    const [erroGeral, setErroGeral] = useState('');
    const [salvando, setSalvando] = useState(false);

    // Mesmas regras do UsuarioEdicaoRequest do backend
    function validar() {
        const novosErros = {};

        if (!nome.trim()) {
            novosErros.nome = 'O nome é obrigatório';
        }

        if (!email.trim()) {
            novosErros.email = 'O e-mail é obrigatório';
        } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) {
            novosErros.email = 'Informe um e-mail válido';
        }

        if (!perfil) {
            novosErros.perfil = 'O perfil é obrigatório';
        }

        return novosErros;
    }

    async function enviar(evento) {
        evento.preventDefault();

        const novosErros = validar();
        setErros(novosErros);
        setErroGeral('');

        if (Object.keys(novosErros).length > 0) {
            return;
        }

        setSalvando(true);

        try {
            const resultado = await aoSalvar({
                nome: nome.trim(),
                email: email.trim(),
                perfil,
            });

            if (resultado.ok) {
                return;
            }

            // O conflito de e-mail é exibido no campo correspondente.
            if (resultado.status === 409
                && resultado.mensagem === 'E-mail já está em uso.') {
                setErros({ email: resultado.mensagem });
                return;
            }

            setErros(resultado.campos ?? {});
            setErroGeral(resultado.mensagem);
        } catch {
            setErroGeral('Não foi possível salvar o usuário.');
        } finally {
            setSalvando(false);
        }
    }

    return (
        <Modal titulo="Editar usuário" aoFechar={aoFechar}>
            <form onSubmit={enviar} noValidate>
                <label htmlFor="editar-usuario-nome">Nome</label>

                <input
                    id="editar-usuario-nome"
                    type="text"
                    autoFocus
                    maxLength={150}
                    autoComplete="off"
                    value={nome}
                    className={erros.nome ? 'bad' : ''}
                    onChange={(e) => setNome(e.target.value)}
                />

                <div className="err">{erros.nome}</div>

                <label htmlFor="editar-usuario-email">E-mail</label>

                <input
                    id="editar-usuario-email"
                    type="email"
                    inputMode="email"
                    maxLength={150}
                    autoComplete="off"
                    value={email}
                    className={erros.email ? 'bad' : ''}
                    onChange={(e) => setEmail(e.target.value)}
                />

                <div className="err">{erros.email}</div>

                <label htmlFor="editar-usuario-perfil">Perfil</label>

                <select
                    id="editar-usuario-perfil"
                    value={perfil}
                    className={erros.perfil ? 'bad' : ''}
                    aria-invalid={Boolean(erros.perfil)}
                    onChange={(e) => setPerfil(e.target.value)}
                >
                    <option value="">Selecione o perfil</option>
                    <option value="OPERADOR">Operador</option>
                    <option value="GESTOR">Gestor</option>
                </select>

                <div className="err">{erros.perfil}</div>

                {erroGeral && (
                    <div className="form-err" role="alert">
                        {erroGeral}
                    </div>
                )}

                <div className="modal-acoes">
                    <button
                        type="button"
                        className="btn ghost"
                        onClick={aoFechar}
                        disabled={salvando}
                    >
                        Cancelar
                    </button>

                    <button type="submit" className="btn" disabled={salvando}>
                        {salvando ? 'Salvando...' : 'Salvar'}
                    </button>
                </div>
            </form>
        </Modal>
    );
}