
import { useState } from 'react';
import { NavLink, Outlet } from 'react-router-dom';
import Logo from './Logo.jsx';
import { useAuth } from '../../features/auth/AuthContext.jsx';
import '../../styles/layout.css';

const ITENS_MENU = [
  { to: '/', rotulo: 'Início', fim: true },
  { to: '/talhoes', rotulo: 'Talhões' },
  { to: '/defensivos', rotulo: 'Defensivos' },
  { to: '/aplicacoes/nova', rotulo: 'Registrar aplicação' },
  { to: '/usuarios/novo', rotulo: 'Novo usuário', somenteGestor: true },
];

export default function Layout() {
  const { usuario, sair, ehGestor } = useAuth();

  const [menuAberto, setMenuAberto] = useState(false);

  return (
      <div className="app">
        <header className="app-topo">
          <Logo />

          <button
              type="button"
              className="btn-menu"
              aria-label={menuAberto ? 'Fechar menu' : 'Abrir menu'}
              aria-expanded={menuAberto}
              aria-controls="app-menu"
              onClick={() => setMenuAberto((aberto) => !aberto)}
          >
            <svg
                width="24"
                height="24"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                aria-hidden="true"
            >
              {menuAberto ? (
                  <>
                    <path d="M6 6L18 18" />
                    <path d="M18 6L6 18" />
                  </>
              ) : (
                  <>
                    <path d="M3 6H21" />
                    <path d="M3 12H21" />
                    <path d="M3 18H21" />
                  </>
              )}
            </svg>
          </button>

          <nav
              id="app-menu"
              className={`app-menu${menuAberto ? ' aberto' : ''}`}
              aria-label="Principal"
          >
            {ITENS_MENU.filter((item) => !item.somenteGestor || ehGestor).map((item) => (                <NavLink
                    key={item.to}
                    to={item.to}
                    end={item.fim}
                    onClick={() => setMenuAberto(false)}
                >
                  {item.rotulo}
                </NavLink>
            ))}
          </nav>

          <div className="app-usuario">
            <div className="app-usuario-info">
            <span className="app-usuario-nome">
              {usuario.nome}
            </span>
              <span className="app-usuario-perfil">
              {ehGestor ? 'Gestor' : 'Operador'}
            </span>
            </div>
            <button
                type="button"
                className="btn-sair"
                onClick={sair}
            >
              Sair
            </button>
          </div>
        </header>

        <main className="app-conteudo">
          <Outlet />
        </main>
      </div>
  );
}
