
export default function EstadoTalhao({ estado }) {
    const emQuarentena = estado === 'EM_QUARENTENA';

    return (
        <span className="estado-talhao">
            {emQuarentena ? (
                <svg
                    className="estado-talhao-icone"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="2"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    aria-hidden="true"
                    data-testid="icone-quarentena"
                >
                    <rect
                        x="3"
                        y="11"
                        width="18"
                        height="11"
                        rx="2"
                    />
                    <path d="M7 11V7a5 5 0 0 1 10 0v4" />
                </svg>
            ) : (
                <svg
                    className="estado-talhao-icone"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="2"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    aria-hidden="true"
                    data-testid="icone-livre"
                >
                    <circle cx="12" cy="12" r="10" />
                    <path d="m8 12 3 3 5-6" />
                </svg>
            )}

            <span>
                {emQuarentena ? 'Em quarentena' : 'Livre'}
            </span>
        </span>
    );
}
