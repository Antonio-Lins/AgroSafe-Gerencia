import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { useAuth } from '../../auth/AuthContext.jsx';
import Aviso from '../../../shared/components/Aviso.jsx';
import CancelarRegistroModal from '../components/CancelarRegistroModal.jsx';
import DetalhesRegistroModal from '../components/DetalhesRegistroModal.jsx';
import { buscarTalhao, consultarHistorico } from '../services/talhaoService.js';
import { listarDefensivos } from '../../defensivos/services/defensivoService.js';
import { cancelarAplicacao } from '../../aplicacoes/services/aplicacaoService.js';
import { cancelarColheita } from '../../colheitas/services/colheitaService.js';
import '../../../styles/componentes.css';
import '../../../styles/historico.css';

const formatarData = (iso) => iso.split('-').reverse().join('/');

const formatarQuantidade = (n) =>
    Number(n).toLocaleString('pt-BR', { minimumFractionDigits: 0, maximumFractionDigits: 2 });

const formatarHectares = (n) =>
    Number(n).toLocaleString('pt-BR', { minimumFractionDigits: 1, maximumFractionDigits: 2 });

const FILTROS_VAZIOS = { dataInicio: '', dataFim: '', tipo: '', defensivoId: '' };

const MENSAGEM_PERIODO_INVALIDO = 'Período inválido: a data inicial não pode ser posterior à data final.';

const temFiltro = (filtros) => Boolean(filtros.dataInicio || filtros.dataFim || filtros.tipo || filtros.defensivoId);

/**
 * US-23: histórico de aplicações e colheitas de um talhão, do mais recente ao mais antigo
 * (a ordem vem pronta do backend). Gestor e Operador consultam; só o Gestor vê o botão de cancelar.
 * US-25: cada registro tem a ação "Ver detalhes" (autor, data/hora e, se cancelado, dados do cancelamento).
 * US-24: filtros por período, tipo de registro e defensivo. O período é validado aqui antes de
 * chamar a API: com data inicial posterior à final, o filtro não é aplicado.
 */
export default function HistoricoTalhao() {
    const { id } = useParams();
    // key={id}: ao trocar de talhão, a tela recomeça com os filtros limpos.
    return <HistoricoTalhaoConteudo key={id} id={id} />;
}

function HistoricoTalhaoConteudo({ id }) {
    const { ehGestor, usuario } = useAuth();

    const [talhao, setTalhao] = useState(null);
    const [historico, setHistorico] = useState(null); // null = ainda carregando
    const [erro, setErro] = useState(null); // { status, mensagem }
    const [tentativa, setTentativa] = useState(0);
    const [cancelando, setCancelando] = useState(null);
    const [detalhando, setDetalhando] = useState(null);
    const [aviso, setAviso] = useState(null);

    // US-24: "filtros" são os valores dos campos; "filtrosAplicados" são os que a consulta usa.
    const [filtros, setFiltros] = useState(FILTROS_VAZIOS);
    const [filtrosAplicados, setFiltrosAplicados] = useState(FILTROS_VAZIOS);
    const [erroPeriodo, setErroPeriodo] = useState(null);
    const [defensivos, setDefensivos] = useState([]);

    const mostrarAviso = (texto, comErro = false) => setAviso({ id: Date.now(), texto, erro: comErro });
    const fecharAviso = useCallback(() => setAviso(null), []);

    // O talhão carrega uma vez; os filtros só refazem a consulta do histórico.
    useEffect(() => {
        let ativo = true;

        async function carregarTalhao() {
            setTalhao(null);
            setErro(null);

            const resultado = await buscarTalhao(id);
            if (!ativo) return;

            if (!resultado.ok) {
                setErro({ status: resultado.status, mensagem: resultado.mensagem });
                return;
            }
            setTalhao(resultado.dados);
        }

        carregarTalhao();
        return () => {
            ativo = false;
        };
    }, [id, tentativa]);

    useEffect(() => {
        let ativo = true;

        async function carregarHistorico() {
            setHistorico(null);
            setErro(null);

            // Sem filtros a chamada é idêntica à da US-23.
            const resultado = temFiltro(filtrosAplicados)
                ? await consultarHistorico(id, filtrosAplicados)
                : await consultarHistorico(id);
            if (!ativo) return;

            if (!resultado.ok) {
                setErro({ status: resultado.status, mensagem: resultado.mensagem });
                return;
            }
            setHistorico(resultado.dados);
        }

        carregarHistorico();
        return () => {
            ativo = false;
        };
    }, [id, tentativa, filtrosAplicados]);

    // Opções do seletor de defensivo. Se falhar, o filtro fica só com "Todos os defensivos".
    useEffect(() => {
        let ativo = true;

        async function carregarDefensivos() {
            const resultado = await listarDefensivos();
            if (ativo && resultado?.ok) setDefensivos(resultado.dados ?? []);
        }

        carregarDefensivos();
        return () => {
            ativo = false;
        };
    }, []);

    function alterarFiltro(campo, valor) {
        setFiltros((atual) => {
            const proximo = { ...atual, [campo]: valor };
            // Colheita não tem defensivo: escolher "Colheita" limpa o defensivo.
            if (campo === 'tipo' && valor === 'COLHEITA') proximo.defensivoId = '';
            return proximo;
        });
        if (campo === 'dataInicio' || campo === 'dataFim') setErroPeriodo(null);
    }

    function aplicarFiltros(evento) {
        evento.preventDefault();
        if (filtros.dataInicio && filtros.dataFim && filtros.dataInicio > filtros.dataFim) {
            // Período inválido: não chama a API e mantém a lista que já estava na tela.
            setErroPeriodo(MENSAGEM_PERIODO_INVALIDO);
            return;
        }
        setErroPeriodo(null);
        setFiltrosAplicados(filtros);
    }

    function limparFiltros() {
        setFiltros(FILTROS_VAZIOS);
        setFiltrosAplicados(FILTROS_VAZIOS);
        setErroPeriodo(null);
    }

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
    const filtrando = temFiltro(filtrosAplicados);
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

            {!naoEncontrado && (
                <form
                    className="card hist-filtros"
                    aria-label="Filtros do histórico"
                    onSubmit={aplicarFiltros}
                    noValidate
                >
                    <div className="hist-filtros-campos">
                        <div className="hist-filtro">
                            <label htmlFor="filtro-data-inicio">Data inicial</label>
                            <input
                                id="filtro-data-inicio"
                                type="date"
                                value={filtros.dataInicio}
                                aria-invalid={erroPeriodo ? 'true' : undefined}
                                aria-describedby={erroPeriodo ? 'filtro-erro-periodo' : undefined}
                                onChange={(e) => alterarFiltro('dataInicio', e.target.value)}
                            />
                        </div>

                        <div className="hist-filtro">
                            <label htmlFor="filtro-data-fim">Data final</label>
                            <input
                                id="filtro-data-fim"
                                type="date"
                                value={filtros.dataFim}
                                aria-invalid={erroPeriodo ? 'true' : undefined}
                                aria-describedby={erroPeriodo ? 'filtro-erro-periodo' : undefined}
                                onChange={(e) => alterarFiltro('dataFim', e.target.value)}
                            />
                        </div>

                        <div className="hist-filtro">
                            <label htmlFor="filtro-tipo">Tipo de registro</label>
                            <select
                                id="filtro-tipo"
                                value={filtros.tipo}
                                onChange={(e) => alterarFiltro('tipo', e.target.value)}
                            >
                                <option value="">Todos</option>
                                <option value="APLICACAO">Aplicação</option>
                                <option value="COLHEITA">Colheita</option>
                            </select>
                        </div>

                        <div className="hist-filtro">
                            <label htmlFor="filtro-defensivo">Defensivo</label>
                            <select
                                id="filtro-defensivo"
                                value={filtros.defensivoId}
                                disabled={filtros.tipo === 'COLHEITA'}
                                onChange={(e) => alterarFiltro('defensivoId', e.target.value)}
                            >
                                <option value="">Todos os defensivos</option>
                                {defensivos.map((defensivo) => (
                                    <option key={defensivo.id} value={defensivo.id}>
                                        {defensivo.nomeComercial}
                                    </option>
                                ))}
                            </select>
                        </div>
                    </div>

                    {erroPeriodo && (
                        <div id="filtro-erro-periodo" className="form-err" role="alert">
                            {erroPeriodo}
                        </div>
                    )}

                    <div className="hist-filtros-acoes">
                        <button type="submit" className="btn">
                            Aplicar filtros
                        </button>
                        <button type="button" className="btn ghost" onClick={limparFiltros}>
                            Limpar filtros
                        </button>
                    </div>
                </form>
            )}

            {!historico && !erro && (
                <p className="sub" role="status">
                    Carregando histórico...
                </p>
            )}

            {historico && !erro && (
                <div className="card">
                    {total === 0 ? (
                        <div className="vazio">
                            {filtrando
                                ? 'Nenhum registro encontrado para os filtros aplicados.'
                                : 'Não há registros de aplicações ou colheitas neste talhão.'}
                        </div>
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