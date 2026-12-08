import Modal from '../../../shared/components/Modal.jsx';

const formatarData = (iso) => iso.split('-').reverse().join('/');

// "2026-10-12T09:30:00" -> "12/10/2026 às 09:30" (sem passar por Date, para não mudar de fuso)
const formatarDataHora = (iso) => {
    if (!iso) return null;
    const [data, hora = ''] = iso.split('T');
    return `${formatarData(data)} às ${hora.slice(0, 5)}`;
};

const formatarQuantidade = (n) =>
    Number(n).toLocaleString('pt-BR', { minimumFractionDigits: 0, maximumFractionDigits: 2 });

/**
 * US-25: detalhes de um registro do histórico (aplicação ou colheita) para auditoria.
 * Mostra quem registrou e quando e, só quando o registro foi cancelado, o motivo, quem cancelou
 * e quando. Em registro ativo, a seção de cancelamento nem é renderizada.
 */
export default function DetalhesRegistroModal({ item, aoFechar }) {
    const ehAplicacao = item.tipo === 'APLICACAO';
    const nome = ehAplicacao ? 'aplicação' : 'colheita';

    return (
        <Modal titulo={`Detalhes da ${nome}`} aoFechar={aoFechar}>
            <dl className="detalhes-lista">
                <dt>Data</dt>
                <dd>{formatarData(item.dataReferencia)}</dd>

                {ehAplicacao ? (
                    <>
                        <dt>Defensivo</dt>
                        <dd>{item.defensivoNome}</dd>
                        <dt>Liberação calculada</dt>
                        <dd>{formatarData(item.dataLiberacaoCalculada)}</dd>
                    </>
                ) : (
                    <>
                        <dt>Quantidade</dt>
                        <dd>{formatarQuantidade(item.quantidade)}</dd>
                    </>
                )}

                <dt>Situação</dt>
                <dd>{item.cancelado ? 'Cancelada' : 'Ativa'}</dd>
            </dl>

            <h3 className="detalhes-secao">Registro</h3>
            <dl className="detalhes-lista">
                <dt>Registrado por</dt>
                <dd>{item.autorRegistro || 'Não informado'}</dd>
                <dt>Data e hora do registro</dt>
                {/* Registros anteriores à US-25 não têm a hora guardada. */}
                <dd>{formatarDataHora(item.dataHoraRegistro) || 'Não registrada'}</dd>
            </dl>

            {item.cancelado && (
                <>
                    <h3 className="detalhes-secao detalhes-secao-cancelamento">Dados do cancelamento</h3>
                    <dl className="detalhes-lista">
                        <dt>Motivo</dt>
                        <dd className="detalhes-motivo">{item.motivoCancelamento}</dd>
                        <dt>Cancelado por</dt>
                        <dd>{item.autorCancelamento || 'Não informado'}</dd>
                        <dt>Data e hora do cancelamento</dt>
                        <dd>{formatarDataHora(item.dataHoraCancelamento) || 'Não informada'}</dd>
                    </dl>
                </>
            )}

            <div className="modal-acoes">
                <button type="button" className="btn ghost" onClick={aoFechar}>
                    Fechar
                </button>
            </div>
        </Modal>
    );
}