import { render, screen } from '@testing-library/react';
import { MemoryRouter, Routes, Route } from 'react-router-dom';
import { describe, it, expect, vi, beforeEach } from 'vitest';

import RotaProtegida from '../../auth/components/RotaProtegida.jsx';
import { useAuth } from '../../auth/AuthContext.jsx';

vi.mock('../../auth/AuthContext.jsx', () => ({
    useAuth: vi.fn(),
}));

function renderizar() {
    return render(
        <MemoryRouter initialEntries={['/gestao/usuarios']}>
            <Routes>
                <Route path="/login" element={<h1>Login</h1>} />
                <Route path="/" element={<h1>Painel de talhões</h1>} />
                <Route element={<RotaProtegida perfis={['GESTOR']} />}>
                    <Route path="/gestao/usuarios" element={<h1>Usuários</h1>} />
                </Route>
            </Routes>
        </MemoryRouter>
    );
}

describe('Acesso à listagem de usuários - US-32', () => {
    beforeEach(() => {
        vi.resetAllMocks();
    });

    it('Gestor acessa a listagem', () => {
        useAuth.mockReturnValue({ usuario: { perfil: 'GESTOR' }, carregando: false });

        renderizar();

        expect(screen.getByRole('heading', { name: 'Usuários' })).toBeInTheDocument();
    });

    it('sem login, redireciona para o login', () => {
        useAuth.mockReturnValue({ usuario: null, carregando: false });

        renderizar();

        expect(screen.getByRole('heading', { name: 'Login' })).toBeInTheDocument();
    });

    it('Operador é levado de volta ao início', () => {
        useAuth.mockReturnValue({ usuario: { perfil: 'OPERADOR' }, carregando: false });

        renderizar();

        expect(screen.getByRole('heading', { name: 'Painel de talhões' })).toBeInTheDocument();
        expect(screen.queryByRole('heading', { name: 'Usuários' })).not.toBeInTheDocument();
    });
});