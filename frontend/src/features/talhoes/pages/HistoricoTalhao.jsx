import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { useAuth } from '../../auth/AuthContext.jsx';
import Aviso from '../../../shared/components/Aviso.jsx';
import CancelarRegistroModal from '../components/CancelarRegistroModal.jsx';
import DetalhesRegistroModal from '../components/DetalhesRegistroModal.jsx';
import { buscarTalhao, consultarHistorico } from '../services/talhaoService.js';
import { cancelarAplicacao } from '../../aplicacoes/services/aplicacaoService.js';
import { cancelarColheita } from '../../colheitas/services/colheitaService.js';
import '../../../styles/componentes.css';
import '../../../styles/historico.css';

const formatarData = (iso) => iso.split('-').reverse().join('/');

const formatarQuantidade = (n) =>
    Number(n).toLocaleString('pt-BR', { minimumFractionDigits: 0, maximumFractionDigits: 2 });

const formatarHectares = (n) =>
    Number(n).toLocaleString('pt-BR', { minimumFractionDigits: 1, maximumFractionDigits: 2 });

/**
 * US-23: histórico de aplicações e colheitas de um talhão, do mais recente ao mais antigo
 * (a ordem vem pronta do backend). Gestor e Operador consultam; só o Gestor vê o botão de cancelar.
 * US-25: cada registro tem a ação "Ver detalhes" (autor, data/hora e, se cancelado, dados do cancelamento).
 */
export default function HistoricoTalhao() {
    const { id } = useParams();
    const { ehGestor, usuario } = useAuth();

    const [talhao, setTalhao] = useState(null);
    const [historico, setHistorico] = useState(null); // null = ainda carregando
    const [erro, setErro] = useState(null); // { status, mensagem }
    const [tentativa, setTentativa] = useState(0);
    const [cancelando, setCancelando] = useState(null);
    const [detalhando, setDetalhando] = useState(null);
    const [aviso, setAviso] = useState(null);

    const mostrarAviso = (texto, comErro = false) => setAviso({ id: Date.now(), texto, erro: comErro });
    const fecharAviso = useCallback(() => setAviso(null), []);

    useEffect(() => {
        let ativo = true;

        async function carregar() {
            setTalhao(null);
            setHistorico(null);
            setErro(null);

            const [resultadoTalhao, resultadoHistorico] = await Promise.all([
                buscarTalhao(id),
                consultarHistorico(id),
            ]);
            if (!ativo) return;

            // Talhão inexistente (404) vem de qualquer uma das duas chamadas.
            const falha = [resultadoTalhao, resultadoHistorico].find((resultado) => !resultado.ok);
            if (falha) {
                setErro({ status: falha.status, mensagem: falha.mensagem });
                return;
            }
            setTalhao(resultadoTalhao.dados);
            setHistorico(resultadoHistorico.dados);
        }

        carregar();
        return () => {
            ativo = false;
        };
    }, [id, tentativa]);

    async function confirmarCancelamento(motivo) {
        const alvo = cancelando;
        const resultado =
            alvo.tipo === 'APLICACAO'
                ? await cancelarAplicacao(alvo.id, motivo)
                : await cancelarColheita(alvo.id, motivo);

        if (resultado.ok) {
            // O registro continua na lista, agora marcado como cancelado.
            setHistorico((lista) =>
                lista.map((item) =>
                    item.tipo === alvo.tipo && item.id === alvo.id
                        ? {
                            ...item,
                            cancelado: true,
                            motivoCancelamento: resultado.dados.motivoCancelamento,
                            // Quem cancela é o próprio usuário logado (só o Gestor cancela).
                            autorCancelamento: usuario?.nome ?? null,
                            dataHoraCancelamento: resultado.dados.canceladaEm,
                        }
                        : item,
                ),
            );
            setCancelando(null);
            mostrarAviso(alvo.tipo === 'APLICACAO' ? 'Aplicação cancelada.' : 'Colheita cancelada.');
        }
        return resultado;
    }

    const total = historico?.length ?? 0;
    const naoEncontrado = erro?.status === 404;

    return (
        <section>
            <div className="head">
                <div>
                    <h1>Histórico do talhão{talhao ? ` ${talhao.codigo}` : ''}</h1>
                    {talhao && historico && (
                        <p>
                            {talhao.cultura} · {formatarHectares(talhao.hectares)} ha · {total}{' '}
                            {total === 1 ? 'registro' : 'registros'}
                        </p>
                    )}
                </div>
                <Link to="/talhoes" className="btn ghost link-btn">
                    Voltar para talhões
                </Link>
            </div>

            {!ehGestor && (
                <div className="ro">Você está como Operador: pode consultar o histórico, mas só o Gestor cancela registros.</div>
            )}

            {erro && (
                <div className="form-err" role="alert">
                    {naoEncontrado ? erro.mensagem || 'Talhão não encontrado.' : erro.mensagem}{' '}
                    {!naoEncontrado && (
                        <button type="button" className="link" onClick={() => setTentativa((n) => n + 1)}>
                            Tentar de novo
                        </button>
                    )}
                </div>
            )}

            {!historico && !erro && (
                <p className="sub" role="status">
                    Carregando histórico...
                </p>
            )}

            {historico && (
                <div className="card">
                    {total === 0 ? (
                        <div className="vazio">Não há registros de aplicações ou colheitas neste talhão.</div>
                    ) : (
                        <table className="tabela">
                            <thead>
                            <tr>
                                <th>Tipo</th>
                                <th>Data</th>
                                <th>Detalhes</th>
                                <th>Liberação</th>
                                <th>Situação</th>
                                <th>Ações</th>
                            </tr>
                            </thead>
                            <tbody>
                            {historico.map((item) => {
                                const ehAplicacao = item.tipo === 'APLICACAO';
                                const nome = ehAplicacao ? 'aplicação' : 'colheita';
                                return (
                                    <tr
                                        key={`${item.tipo}-${item.id}`}
                                        className={item.cancelado ? 'hist-cancelado' : undefined}
                                    >
                                        <td data-label="Tipo">
                        <span className={`badge ${ehAplicacao ? 'tipo-aplicacao' : 'tipo-colheita'}`}>
                          {ehAplicacao ? 'Aplicação' : 'Colheita'}
                        </span>
                                        </td>
                                        <td data-label="Data">{formatarData(item.dataReferencia)}</td>
                                        <td data-label="Detalhes">
                        <span className="hist-detalhe">
                          {ehAplicacao
                              ? item.defensivoNome
                              : `Quantidade: ${formatarQuantidade(item.quantidade)}`}
                        </span>
                                        </td>
                                        <td data-label="Liberação">
                                            {ehAplicacao ? formatarData(item.dataLiberacaoCalculada) : '—'}
                                        </td>
                                        <td data-label="Situação">
                                            {item.cancelado ? (
                                                <div className="estado">
                                                    <span className="badge cancelada">Cancelada</span>
                                                    <span className="hist-motivo">Motivo: {item.motivoCancelamento}</span>
                                                </div>
                                            ) : (
                                                <span className="badge">Ativa</span>
                                            )}
                                        </td>
                                        <td className="acoes">
                                            <button
                                                type="button"
                                                className="btn ghost sm"
                                                aria-label={`Ver detalhes da ${nome} de ${formatarData(item.dataReferencia)}`}
                                                onClick={() => setDetalhando(item)}
                                            >
                                                Ver detalhes
                                            </button>
                                            {ehGestor && !item.cancelado && (
                                                <button
                                                    type="button"
                                                    className="btn ghost sm"
                                                    aria-label={`Cancelar ${nome} de ${formatarData(item.dataReferencia)}`}
                                                    onClick={() => setCancelando(item)}
                                                >
                                                    Cancelar
                                                </button>
                                            )}
                                        </td>
                                    </tr>
                                );
                            })}
                            </tbody>
                        </table>
                    )}
                </div>
            )}

            {cancelando && (
                <CancelarRegistroModal
                    item={cancelando}
                    aoConfirmar={confirmarCancelamento}
                    aoFechar={() => setCancelando(null)}
                />
            )}

            {detalhando && <DetalhesRegistroModal item={detalhando} aoFechar={() => setDetalhando(null)} />}

            <Aviso aviso={aviso} aoFechar={fecharAviso} />
        </section>
    );
}