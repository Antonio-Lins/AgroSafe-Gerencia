import { useEffect, useRef } from 'react';

/**
 * Janela modal usando o <dialog> nativo.
 * Renderize somente quando for abrir.
 */
export default function Modal({
                                titulo,
                                aoFechar,
                                children,
                                bloquearFechamento = false,
                              }) {
  const ref = useRef(null);

  useEffect(() => {
    const dialogo = ref.current;
    if (dialogo && !dialogo.open) dialogo.showModal();
  }, []);

  return (
      <dialog
          ref={ref}
          className="modal"
          onClose={aoFechar}
          onCancel={(evento) => {
            if (bloquearFechamento) {
              evento.preventDefault();
            }
          }}
          aria-labelledby="modal-titulo"
      >
        <h2 id="modal-titulo">{titulo}</h2>
        {children}
      </dialog>
  );
}