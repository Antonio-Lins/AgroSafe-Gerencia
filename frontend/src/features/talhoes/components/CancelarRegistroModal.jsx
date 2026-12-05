import { useState } from 'react';
import Modal from '../../../shared/components/Modal.jsx';

const LIMITE_MOTIVO = 500;

export default function CancelarRegistroModal({ item, aoConfirmar, aoFechar }) {
    const ehAplicacao = item.tipo === 'APLICACAO';
    const nome = ehAplicacao ? 'aplicação' : 'colheita';

    const [motivo, setMotivo] = useState('');
    const [erro, setErro] = useState('');
    const [erroGeral, setErroGeral] = useState('');
    const [cancelando, setCancelando] = useState(false);

    // Mesmas regras do backend: motivo obrigatório e de até 500 caracteres
    async function enviar(evento) {
        evento.preventDefault();
        setErroGeral('');

        if (!motivo.trim()) {
            setErro('O motivo do cancelamento é obrigatório');
            return;
        }
        setErro('');

        setCancelando(true);
        const resultado = await aoConfirmar(motivo.trim());
        setCancelando(false);

        if (!resultado.ok) {
            setErroGeral(resultado.mensagem);
        }
    }

    return (
        <Modal titulo={`Cancelar ${nome}?`} aoFechar={aoFechar}>
            <p className="sub modal-texto">
                O registro não é excluído: continua no histórico, marcado como cancelado e com o motivo.
            </p>

            <form onSubmit={enviar} noValidate>
                <label htmlFor="cancelamento-motivo">Motivo do cancelamento</label>
                <textarea
                    id="cancelamento-motivo"
                    autoFocus
                    maxLength={LIMITE_MOTIVO}
                    className={erro ? 'bad' : ''}
                    value={motivo}
                    onChange={(e) => setMotivo(e.target.value)}
                />
                <div className="contador">
                    {motivo.length}/{LIMITE_MOTIVO}
                </div>
                <div className="err">{erro}</div>

                {erroGeral && (
                    <div className="form-err" role="alert">
                        {erroGeral}
                    </div>
                )}

                <div className="modal-acoes">
                    <button type="button" className="btn ghost" onClick={aoFechar} disabled={cancelando}>
                        Voltar
                    </button>
                    <button type="submit" className="btn danger" disabled={cancelando}>
                        {cancelando ? 'Cancelando...' : `Cancelar ${nome}`}
                    </button>
                </div>
            </form>
        </Modal>
    );
}