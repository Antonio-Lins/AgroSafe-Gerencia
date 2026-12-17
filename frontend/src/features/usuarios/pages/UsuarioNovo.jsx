import { useState } from 'react';
import { useNavigate } from 'react-router-dom';

import { criarUsuario } from '../services/usuarioService.js';

import '../../../styles/componentes.css';
import '../../../styles/usuarios.css';

export default function UsuarioNovo() {
    const navigate = useNavigate();

    const [nome, setNome] = useState('');
    const [email, setEmail] = useState('');
    const [senha, setSenha] = useState('');
    const [perfil, setPerfil] = useState('');

    const [erros, setErros] = useState({});
    const [erroGeral, setErroGeral] = useState('');
    const [salvando, setSalvando] = useState(false);

    const [sucesso, setSucesso] = useState('');

    function limparFormulario() {
        setNome('');
        setEmail('');
        setSenha('');
        setPerfil('');
    }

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

        if (!senha.trim()) {
            novosErros.senha = 'A senha é obrigatória';
        } else {
            // O limite é em bytes (UTF-8), igual ao do servidor: acentos ocupam mais de 1 byte.
            const bytes = new TextEncoder().encode(senha).length;

            if (bytes < 8 || bytes > 72) {
                novosErros.senha = 'A senha deve ter de 8 a 72 caracteres';
            }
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
        setSucesso('');

        if (Object.keys(novosErros).length > 0) {
            return;
        }

        const dados = {
            nome: nome.trim(),
            email: email.trim(),
            senha,
            perfil: perfil || null,
        };

        setSalvando(true);

        try {
            const resultado = await criarUsuario(dados);

            if (resultado.ok) {
                limparFormulario();
                setSucesso(`Usuário ${dados.nome} cadastrado com sucesso.`);
                return;
            }

            // 409: o único conflito possível no cadastro é o e-mail já em uso
            if (resultado.status === 409) {
                setErros({ email: resultado.mensagem });
                return;
            }

            setErros(resultado.campos ?? {});
            setErroGeral(resultado.mensagem);
        } catch {
            setErroGeral('Não foi possível cadastrar o usuário.');
        } finally {
            setSalvando(false);
        }
    }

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
                <form onSubmit={enviar} noValidate>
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

                    {erroGeral && (
                        <div className="form-err" role="alert">
                            {erroGeral}
                        </div>
                    )}
                    
                    {sucesso && (
                        <div className="form-ok" role="status">
                            {sucesso}
                        </div>
                    )}

                    <div className="usuario-acoes">
                        <button
                            type="button"
                            className="btn ghost"
                            onClick={() => navigate('/')}
                            disabled={salvando}
                        >
                            Cancelar
                        </button>

                        <button type="submit" className="btn" disabled={salvando}>
                            {salvando ? 'Cadastrando...' : 'Cadastrar'}
                        </button>
                    </div>
                </form>
            </div>
        </>
    );
}