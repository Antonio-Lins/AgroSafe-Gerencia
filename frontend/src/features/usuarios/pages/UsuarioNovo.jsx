import { useState } from 'react';

import '../../../styles/componentes.css';
import '../../../styles/usuarios.css';

export default function UsuarioNovo() {
    const [nome, setNome] = useState('');
    const [email, setEmail] = useState('');
    const [senha, setSenha] = useState('');
    const [perfil, setPerfil] = useState('');

    // Preenchido nos próximos commits (validação e retorno da API)
    const erros = {};

    return (
        <>
            <div className="head">
                <div>
                    <h1>Novo usuário</h1>
                    <p>
                        Cadastre quem vai acessar o sistema e defina o perfil de acesso.
                    </p>
                </div>
            </div>

            <div className="card usuario-card">
                <form noValidate>
                    <label htmlFor="usuario-nome">Nome</label>

                    <input
                        id="usuario-nome"
                        type="text"
                        autoFocus
                        maxLength={150}
                        autoComplete="off"
                        value={nome}
                        className={erros.nome ? 'bad' : ''}
                        onChange={(e) => setNome(e.target.value)}
                    />

                    <div className="err">{erros.nome}</div>

                    <label htmlFor="usuario-email">E-mail</label>

                    <input
                        id="usuario-email"
                        type="email"
                        inputMode="email"
                        maxLength={150}
                        autoComplete="off"
                        value={email}
                        className={erros.email ? 'bad' : ''}
                        onChange={(e) => setEmail(e.target.value)}
                    />

                    <div className="err">{erros.email}</div>

                    <label htmlFor="usuario-senha">Senha</label>

                    <input
                        id="usuario-senha"
                        type="password"
                        maxLength={72}
                        autoComplete="new-password"
                        value={senha}
                        className={erros.senha ? 'bad' : ''}
                        onChange={(e) => setSenha(e.target.value)}
                    />

                    <div className="err">{erros.senha}</div>

                    <label htmlFor="usuario-perfil">Perfil</label>

                    <select
                        id="usuario-perfil"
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

                    {/* Botões e envio entram nos próximos commits */}
                </form>
            </div>
        </>
    );
}