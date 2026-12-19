import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';

import Aviso from '../../../shared/components/Aviso.jsx';
import UsuarioEditarModal from '../components/UsuarioEditarModal.jsx';
import { atualizarUsuario, listarUsuarios, desativarUsuario } from '../services/usuarioService.js';
import { useAuth } from '../../auth/AuthContext.jsx';
import UsuarioDesativarModal from '../components/UsuarioDesativarModal.jsx';

import '../../../styles/componentes.css';
import '../../../styles/usuarios.css';

const ROTULO_PERFIL = {
    GESTOR: 'Gestor',
    OPERADOR: 'Operador',
};

/** US-32: lista de usuários (somente Gestor), ativos e inativos. US-30: edição. */
export default function UsuariosLista() {
    const navigate = useNavigate();

    const { usuario: usuarioLogado } = useAuth();

    const [usuarios, setUsuarios] = useState(null);
    const [carregando, setCarregando] = useState(true);
    const [erroCarga, setErroCarga] = useState('');

    // US-30: usuário aberto na janela de edição (null = fechada)
    const [editando, setEditando] = useState(null);
    // US-31: usuário selecionado para desativação.
    const [desativando, setDesativando] = useState(null);
    const [aviso, setAviso] = useState(null);

    const mostrarAviso = (texto, erro = false) =>
        setAviso({ id: Date.now(), texto, erro });
    const fecharAviso = useCallback(() => setAviso(null), []);

    const carregar = useCallback(async () => {
        setCarregando(true);

        const resultado = await listarUsuarios();

        if (resultado.ok) {
            setUsuarios(resultado.dados);
            setErroCarga('');
        } else {
            setErroCarga(resultado.mensagem);
        }

        setCarregando(false);
    }, []);

    useEffect(() => {
        carregar();
    }, [carregar]);

    async function salvarEdicao(dados) {
        const resultado = await atualizarUsuario(editando.id, dados);

        if (resultado.ok) {
            setEditando(null);
            mostrarAviso('Usuário atualizado.');
            await carregar();
        }

        return resultado;
    }

    async function confirmarDesativacao() {
        const resultado = await desativarUsuario(desativando.id);

        if (resultado.ok) {
            // Atualiza imediatamente a situação na listagem.
            setUsuarios((atuais) =>
                atuais.map((usuario) =>
                    usuario.id === resultado.dados.id
                        ? resultado.dados
                        : usuario
                )
            );

            setDesativando(null);
            mostrarAviso('Usuário desativado com sucesso.');

            // Sincroniza a listagem com o servidor.
            await carregar();
        }

        return resultado;
    }

    const total = usuarios?.length ?? 0;

    return (
        <section>
            <div className="head">
                <div>
                    <h1>Usuários</h1>

                    {usuarios && (
                        <p>
                            {total} {total === 1
                            ? 'usuário cadastrado'
                            : 'usuários cadastrados'}
                        </p>
                    )}
                </div>

                <button
                    type="button"
                    className="btn"
                    onClick={() => navigate('/usuarios/novo')}
                >
                    Novo usuário
                </button>
            </div>

            {erroCarga && (
                <div className="form-err" role="alert">
                    {erroCarga}{' '}

                    <button
                        type="button"
                        className="link"
                        onClick={carregar}
                    >
                        Tentar novamente
                    </button>
                </div>
            )}

            {carregando && !usuarios && (
                <p className="sub" role="status">
                    Carregando usuários...
                </p>
            )}

            {usuarios && (
                <div className="card">
                    {total === 0 ? (
                        <div className="vazio">
                            Nenhum usuário cadastrado.
                        </div>
                    ) : (
                        <table className="tabela">
                            <thead>
                            <tr>
                                <th>Nome</th>
                                <th>E-mail</th>
                                <th>Perfil</th>
                                <th>Situação</th>
                                <th></th>
                            </tr>
                            </thead>

                            <tbody>
                            {usuarios.map((usuario) => (
                                <tr key={usuario.id}>
                                    <td data-label="Nome">{usuario.nome}</td>
                                    <td data-label="E-mail">{usuario.email}</td>
                                    <td data-label="Perfil">
                                        {ROTULO_PERFIL[usuario.perfil] ?? usuario.perfil}
                                    </td>
                                    <td data-label="Situação">
                                        <span
                                            className={`badge${usuario.ativo ? '' : ' inativo'}`}
                                        >
                                            {usuario.ativo ? 'Ativo' : 'Inativo'}
                                        </span>
                                    </td>
                                    <td className="acoes">
                                        {usuario.ativo && (
                                            <button
                                                type="button"
                                                className="btn ghost sm"
                                                aria-label={`Editar usuário ${usuario.nome}`}
                                                onClick={() => setEditando(usuario)}
                                            >
                                                Editar
                                            </button>
                                        )}

                                        {usuario.ativo
                                            && usuarioLogado?.perfil === 'GESTOR'
                                            && usuarioLogado.id != null
                                            && usuario.id !== usuarioLogado.id && (
                                                <button
                                                    type="button"
                                                    className="btn danger sm"
                                                    aria-label={`Desativar usuário ${usuario.nome}`}
                                                    onClick={() => setDesativando(usuario)}
                                                >
                                                    Desativar
                                                </button>
                                            )}
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    )}
                </div>
            )}

            {editando && (
                <UsuarioEditarModal
                    usuario={editando}
                    aoSalvar={salvarEdicao}
                    aoFechar={() => setEditando(null)}
                />
            )}

            {desativando && (
                <UsuarioDesativarModal
                    usuario={desativando}
                    aoConfirmar={confirmarDesativacao}
                    aoFechar={() => setDesativando(null)}
                />
            )}

            <Aviso aviso={aviso} aoFechar={fecharAviso} />
        </section>
    );
}