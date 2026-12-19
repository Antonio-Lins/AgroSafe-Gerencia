import { useCallback, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';

import { listarUsuarios } from '../services/usuarioService.js';

import '../../../styles/componentes.css';
import '../../../styles/usuarios.css';

const ROTULO_PERFIL = {
    GESTOR: 'Gestor',
    OPERADOR: 'Operador',
};

/** US-32: lista de usuários (somente Gestor), ativos e inativos. */
export default function UsuariosLista() {
    const navigate = useNavigate();

    const [usuarios, setUsuarios] = useState(null);
    const [carregando, setCarregando] = useState(true);
    const [erroCarga, setErroCarga] = useState('');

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

            {carregando && (
                <p className="sub" role="status">
                    Carregando usuários...
                </p>
            )}

            {!carregando && usuarios && (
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
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    )}
                </div>
            )}
        </section>
    );
}