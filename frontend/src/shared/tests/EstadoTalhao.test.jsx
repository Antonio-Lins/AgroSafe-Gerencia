
import { render, screen } from '@testing-library/react';
import { describe, it, expect } from 'vitest';

import EstadoTalhao from '../components/EstadoTalhao.jsx';

describe('EstadoTalhao - RD-09', () => {

    it('identifica talhão livre com texto e ícone', () => {

        render(<EstadoTalhao estado="LIVRE" />);

        expect(
            screen.getByText('Livre')
        ).toBeInTheDocument();

        expect(
            screen.getByTestId('icone-livre')
        ).toBeInTheDocument();

        expect(
            screen.queryByTestId('icone-quarentena')
        ).not.toBeInTheDocument();
    });

    it('identifica talhão em quarentena com texto e ícone', () => {

        render(<EstadoTalhao estado="EM_QUARENTENA" />);

        expect(
            screen.getByText('Em quarentena')
        ).toBeInTheDocument();

        expect(
            screen.getByTestId('icone-quarentena')
        ).toBeInTheDocument();

        expect(
            screen.queryByTestId('icone-livre')
        ).not.toBeInTheDocument();
    });

    it.each([
        ['LIVRE', 'icone-livre'],
        ['EM_QUARENTENA', 'icone-quarentena'],
    ])(
        'mantém o ícone decorativo acessível no estado %s',
        (estado, icone) => {

            render(<EstadoTalhao estado={estado} />);

            expect(
                screen.getByTestId(icone)
            ).toHaveAttribute('aria-hidden', 'true');
        }
    );
});
