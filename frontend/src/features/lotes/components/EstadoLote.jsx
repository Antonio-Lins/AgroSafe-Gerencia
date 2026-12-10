
export default function EstadoLote({ cancelado }) {
    return (
        <span
            className={`badge estado-lote ${
                cancelado
                    ? 'estado-lote--cancelado'
                    : 'estado-lote--ativo'
            }`}
        >
            <svg
                width="14"
                height="14"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
                aria-hidden="true"
            >
                <circle cx="12" cy="12" r="10" />

                {cancelado ? (
                    <>
                        <path d="m15 9-6 6" />
                        <path d="m9 9 6 6" />
                    </>
                ) : (
                    <path d="m9 12 2 2 4-4" />
                )}
            </svg>

            {cancelado ? 'Cancelado' : 'Ativo'}
        </span>
    );
}
