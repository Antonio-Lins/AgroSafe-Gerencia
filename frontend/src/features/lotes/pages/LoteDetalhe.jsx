
import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';

import { useAuth } from '../../auth/AuthContext.jsx';
import EstadoLote from '../components/EstadoLote.jsx';

import {
    consultarLote,
    exportarRelatorio,
} from '../services/loteService.js';

import '../../../styles/componentes.css';
import '../../../styles/historico.css';
import '../../../styles/lotes.css';

const formatarData = (iso) =>
    iso ? iso.split('-').reverse().join('/') : '—';

const formatarQuantidade = (n) =>
    Number(n).toLocaleString('pt-BR', {
        maximumFractionDigits: 2,
    });

/**
 * Tabela reutilizada para separar aplicações válidas
 * e aplicações canceladas na rastreabilidade.
 */
function TabelaAplicacoes({
                              titulo,
                              aplicacoes,
                              mensagemVazia,
                              canceladas = false,
                          }) {
    return (
        <section className="lote-secao">
            <h2>{titulo}</h2>

            <div className="card">
                {aplicacoes.length === 0 ? (
                    <div className="vazio">
                        {mensagemVazia}
                    </div>
                ) : (
                    <table
                        className="tabela tabela-lotes"
                        aria-label={titulo}
                    >
                        <thead>
                        <tr>
                            <th>Defensivo</th>
                            <th>Princípio ativo</th>
                            <th>Data da aplicação</th>
                            <th>Data de liberação</th>

                            {canceladas && (
                                <th>Cancelamento</th>
                            )}
                        </tr>
                        </thead>

                        <tbody>
                        {aplicacoes.map((aplicacao) => (
                            <tr key={aplicacao.id}>
                                <td data-label="Defensivo">
                                    {aplicacao.defensivo}
                                </td>

                                <td data-label="Princípio ativo">
                                    {aplicacao.principioAtivo}
                                </td>

                                <td data-label="Data da aplicação">
                                    {formatarData(
                                        aplicacao.dataAplicacao,
                                    )}
                                </td>

                                <td data-label="Data de liberação">
                                    {formatarData(
                                        aplicacao.dataLiberacao,
                                    )}
                                </td>

                                {canceladas && (
                                    <td data-label="Cancelamento">
                                        <div className="estado">
                                                <span className="badge cancelada">
                                                    Cancelada
                                                </span>

                                            <span className="hist-motivo">
                                                    Motivo:{' '}
                                                {
                                                    aplicacao.motivoCancelamento
                                                }
                                                </span>
                                        </div>
                                    </td>
                                )}
                            </tr>
                        ))}
                        </tbody>
                    </table>
                )}
            </div>
        </section>
    );
}

export default function LoteDetalhe() {
    const { codigo } = useParams();

    return (
        <LoteDetalheConteudo
            key={codigo}
            codigo={codigo}
        />
    );
}

function LoteDetalheConteudo({ codigo }) {
    const { ehGestor } = useAuth();

    const [lote, setLote] = useState(null);

    const [erro, setErro] = useState(null);
    const [tentativa, setTentativa] = useState(0);

    const [exportando, setExportando] = useState(false);

    const [erroExportacao, setErroExportacao] =
        useState('');

    const [sucessoExportacao, setSucessoExportacao] =
        useState('');

    useEffect(() => {
        let ativo = true;

        async function carregar() {
            setLote(null);
            setErro(null);

            const resultado = await consultarLote(codigo);

            if (!ativo) return;

            if (!resultado.ok) {
                setErro(resultado);
                return;
            }

            setLote(resultado.dados);
        }

        carregar();

        return () => {
            ativo = false;
        };
    }, [codigo, tentativa]);

    // US-37: inicia o download do PDF retornado pelo backend.
    async function baixarRelatorio() {
        if (!ehGestor || exportando || !lote) return;

        setExportando(true);
        setErroExportacao('');
        setSucessoExportacao('');

        let url = null;
        let link = null;

        try {
            const resultado = await exportarRelatorio(
                lote.codigo,
            );

            if (!resultado.ok) {
                setErroExportacao(resultado.mensagem);
                return;
            }

            const { arquivo, nomeArquivo } =
                resultado.dados;

            url = URL.createObjectURL(arquivo);

            link = document.createElement('a');
            link.href = url;
            link.download = nomeArquivo;

            document.body.appendChild(link);

            link.click();

            setSucessoExportacao(
                'Download do relatório iniciado.',
            );
        } catch {
            setErroExportacao(
                'Não foi possível baixar o relatório. Tente novamente.',
            );
        } finally {
            if (link) link.remove();

            if (url) {
                // Libera a URL após dar tempo ao navegador
                // para iniciar o download.
                const urlTemporaria = url;

                window.setTimeout(
                    () => URL.revokeObjectURL(urlTemporaria),
                    1000,
                );
            }

            setExportando(false);
        }
    }

    return (
        <section>
            <div className="head">
                <div>
                    <h1>Rastreabilidade do lote</h1>
                    <p className="lote-codigo">{codigo}</p>
                </div>

                <div className="lote-acoes">
                    <Link
                        to={
                            lote
                                ? `/rastreabilidade/talhao/${lote.talhaoId}`
                                : '/talhoes'
                        }
                        className="btn ghost link-btn"
                    >
                        {lote
                            ? 'Voltar para lotes'
                            : 'Voltar para talhões'}
                    </Link>

                    {ehGestor && lote && (
                        <button
                            type="button"
                            className="btn"
                            onClick={baixarRelatorio}
                            disabled={exportando}
                        >
                            {exportando
                                ? 'Gerando relatório...'
                                : 'Exportar relatório (PDF)'}
                        </button>
                    )}
                </div>
            </div>

            {erro && (
                <div className="form-err" role="alert">
                    {erro.mensagem}{' '}

                    {erro.status !== 404 && (
                        <button
                            type="button"
                            className="link"
                            onClick={() =>
                                setTentativa((n) => n + 1)
                            }
                        >
                            Tentar de novo
                        </button>
                    )}
                </div>
            )}

            {erroExportacao && (
                <div className="form-err" role="alert">
                    {erroExportacao}
                </div>
            )}

            {sucessoExportacao && (
                <div
                    className="lote-sucesso"
                    role="status"
                >
                    {sucessoExportacao}
                </div>
            )}

            {!lote && !erro && (
                <p className="sub" role="status">
                    Carregando lote...
                </p>
            )}

            {lote && !erro && (
                <>
                    <div className="card lote-resumo">
                        <div className="lote-resumo-cabecalho">
                            <h2>Identificação do lote</h2>

                            <EstadoLote
                                cancelado={lote.cancelado}
                            />
                        </div>

                        <dl className="detalhes-lista">
                            <dt>Código</dt>
                            <dd>{lote.codigo}</dd>

                            <dt>Talhão</dt>
                            <dd>{lote.talhaoCodigo}</dd>

                            <dt>Data da colheita</dt>
                            <dd>
                                {formatarData(
                                    lote.dataColheita,
                                )}
                            </dd>

                            <dt>Quantidade</dt>
                            <dd>
                                {formatarQuantidade(
                                    lote.quantidade,
                                )}
                            </dd>
                        </dl>

                        {lote.cancelado && (
                            <div className="lote-cancelamento">
                                <h3>Lote cancelado</h3>

                                <p>
                                    Este lote está associado
                                    a uma colheita cancelada.
                                    Seus dados permanecem
                                    disponíveis para auditoria.
                                </p>

                                <p>
                                    <strong>
                                        Motivo do cancelamento:
                                    </strong>
                                </p>

                                <p className="detalhes-motivo">
                                    {lote.motivoCancelamento}
                                </p>
                            </div>
                        )}
                    </div>

                    <TabelaAplicacoes
                        titulo="Aplicações anteriores à colheita"
                        aplicacoes={lote.aplicacoes ?? []}
                        mensagemVazia={
                            lote.mensagem ||
                            'Não há aplicações anteriores a esta colheita.'
                        }
                    />

                    <TabelaAplicacoes
                        titulo="Aplicações canceladas"
                        aplicacoes={
                            lote.aplicacoesCanceladas ?? []
                        }
                        mensagemVazia="Nenhuma aplicação cancelada."
                        canceladas
                    />
                </>
            )}
        </section>
    );
}
