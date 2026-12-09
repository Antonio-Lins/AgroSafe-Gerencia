import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';

import EstadoLote from '../components/EstadoLote.jsx';

describe('EstadoLote — US-35, US-36 e RD09', () => {

    it('exibe a situação ativa com texto e ícone', () => {

        const { container } = render(
            <EstadoLote cancelado={false} />,
        );

        const estado = screen.getByText('Ativo');

        expect(estado).toBeVisible();

        expect(estado).toHaveClass(
            'estado-lote--ativo',
        );

        expect(
            container.querySelector('svg'),
        ).toBeInTheDocument();

        expect(
            container.querySelector('svg'),
        ).toHaveAttribute('aria-hidden', 'true');
    });

    it('exibe a situação cancelada com texto e ícone', () => {

        const { container } = render(
            <EstadoLote cancelado={true} />,
        );

        const estado = screen.getByText('Cancelado');

        expect(estado).toBeVisible();

        expect(estado).toHaveClass(
            'estado-lote--cancelado',
        );

        expect(
            container.querySelector('svg'),
        ).toBeInTheDocument();

        expect(
            screen.queryByText('Ativo'),
        ).not.toBeInTheDocument();
    });

    it('atualiza a indicação quando a situação muda', () => {

        const { rerender } = render(
            <EstadoLote cancelado={false} />,
        );

        expect(
            screen.getByText('Ativo'),
        ).toBeInTheDocument();

        rerender(
            <EstadoLote cancelado={true} />,
        );

        expect(
            screen.getByText('Cancelado'),
        ).toBeInTheDocument();

        expect(
            screen.queryByText('Ativo'),
        ).not.toBeInTheDocument();
    });
});