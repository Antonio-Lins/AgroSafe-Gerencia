import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';

import { AuthProvider } from './features/auth/AuthContext.jsx';
import RotaProtegida from './features/auth/components/RotaProtegida.jsx';
import Login from './features/auth/pages/Login.jsx';

import Layout from './shared/components/Layout.jsx';
import Inicio from './features/home/pages/Inicio.jsx';

import TalhoesLista from './features/talhoes/pages/TalhoesLista.jsx';
import HistoricoTalhao from './features/talhoes/pages/HistoricoTalhao.jsx';
import DefensivosLista from './features/defensivos/pages/DefensivosLista.jsx';
import AplicacaoNova from './features/aplicacoes/pages/AplicacaoNova.jsx';
import RegistrarColheita from './features/colheitas/pages/RegistrarColheita.jsx';
import LotesLista from './features/lotes/pages/LotesLista.jsx';
import LoteDetalhe from './features/lotes/pages/LoteDetalhe.jsx';
import UsuarioNovo from './features/usuarios/pages/UsuarioNovo.jsx';
import UsuariosLista from './features/usuarios/pages/UsuariosLista.jsx';

export default function App() {
  return (
      <BrowserRouter>
        <AuthProvider>
          <Routes>
            {/* Rota pública */}
            <Route path="/login" element={<Login />} />

            {/* Rotas protegidas por autenticação */}
            <Route element={<RotaProtegida />}>
              <Route element={<Layout />}>
                <Route index element={<Inicio />} />

                <Route
                    path="talhoes"
                    element={<TalhoesLista />}
                />

                {/* SCRUM-65 (US-23): histórico do talhão (Gestor e Operador) */}
                <Route
                    path="talhoes/:id/historico"
                    element={<HistoricoTalhao />}
                />

                {/* US-35: listagem de lotes por talhão e período */}
                <Route
                    path="rastreabilidade/talhao/:id"
                    element={<LotesLista />}
                />

                {/* US-34, US-36 e US-37: detalhes e exportação */}
                <Route
                    path="rastreabilidade/lote/:codigo"
                    element={<LoteDetalhe />}
                />

                {/* SCRUM-72: CRUD de defensivos */}
                <Route
                    path="defensivos"
                    element={<DefensivosLista />}
                />

                {/* SCRUM-69: Registro de aplicação */}
                <Route
                    path="aplicacoes/nova"
                    element={<AplicacaoNova />}
                />

                {/* SCRUM-70: Registro de colheita */}
                <Route
                    path="colheitas/nova"
                    element={<RegistrarColheita />}
                />

                {/* SCRUM-14 (US-29): cadastro de usuário (somente Gestor) */}
                <Route element={<RotaProtegida perfis={['GESTOR']} />}>
                  {/* SCRUM-17 (US-32): listagem de usuários (somente Gestor) */}
                  <Route
                      path="gestao/usuarios"
                      element={<UsuariosLista />}
                  />

                  <Route
                      path="usuarios/novo"
                      element={<UsuarioNovo />}
                  />
                </Route>
              </Route>
            </Route>

            {/* Endereços desconhecidos voltam para o início */}
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </AuthProvider>
      </BrowserRouter>
  );
}