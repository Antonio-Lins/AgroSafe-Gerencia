import { useState } from 'react';

import Modal from '../../../shared/components/Modal.jsx';

export default function UsuarioDesativarModal({
                                                  usuario,
                                                  aoConfirmar,
                                                  aoFechar,
                                              }) {
    const [desativando, setDesativando] = useState(false);
    const [erro, setErro] = useState('');

    async function confirmar() {
        if (desativando) return;

        setDesativando(true);
        setErro('');

        try {
            const resultado = await aoConfirmar();

            if (!resultado.ok) {
                setErro(resultado.mensagem);
            }
        } catch {
            setErro('Não foi possível desativar o usuário.');
        } finally {
            setDesativando(false);
        }
    }

    return (
        <Modal
            titulo="Desativar usuário?"
            aoFechar={aoFechar}
            bloquearFechamento={desativando}
        >
            <p className="sub modal-texto">
                O usuário <strong>{usuario.nome}</strong>
                {' '}perderá o acesso ao sistema.
            </p>

            <p className="sub modal-texto">
                Seu cadastro e seus registros históricos
                serão preservados.
            </p>

            <p className="sub modal-texto">
                Esta ação não poderá ser revertida pela interface.
            </p>

            {erro && (
                <div className="form-err" role="alert">
                    {erro}
                </div>
            )}

            <div className="modal-acoes">
                <button
                    type="button"
                    className="btn ghost"
                    onClick={aoFechar}
                    disabled={desativando}
                    autoFocus
                >
                    Cancelar
                </button>

                <button
                    type="button"
                    className="btn danger"
                    onClick={confirmar}
                    disabled={desativando}
                >
                    {desativando ? 'Desativando...' : 'Desativar'}
                </button>
            </div>
        </Modal>
    );
}