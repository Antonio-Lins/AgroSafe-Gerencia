
import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';

import EstadoLote from '../components/EstadoLote.jsx';
import { listarLotes } from '../services/loteService.js';
import { buscarTalhao } from '../../talhoes/services/talhaoService.js';

import '../../../styles/componentes.css';
import '../../../styles/historico.css';
import '../../../styles/lotes.css';

const FILTROS_VAZIOS = {
    dataInicial: '',
    dataFinal: '',
};

const MENSAGEM_PERIODO_INVALIDO =
    'Período inválido: a data inicial não pode ser posterior à data final.';

const formatarData = (iso) =>
    iso.split('-').reverse().join('/');

const formatarQuantidade = (n) =>
    Number(n).toLocaleString('pt-BR', {
        maximumFractionDigits: 2,
    });

export default function LotesLista() {
    const { id } = useParams();

    return <LotesListaConteudo key={id} id={id} />;
}

function LotesListaConteudo({ id }) {
    const [talhao, setTalhao] = useState(null);

    const [lotes, setLotes] = useState(null);

    const [erroTalhao, setErroTalhao] = useState(null);
    const [erroLotes, setErroLotes] = useState(null);
    const [erroPeriodo, setErroPeriodo] = useState('');

    const [tentativa, setTentativa] = useState(0);

    const [filtros, setFiltros] =
        useState(FILTROS_VAZIOS);

    const [filtrosAplicados, setFiltrosAplicados] =
        useState(FILTROS_VAZIOS);

    // Carrega os dados do talhão.
    useEffect(() => {
        let ativo = true;

        async function carregarTalhao() {
            setErroTalhao(null);
            setTalhao(null);

            const resultado = await buscarTalhao(id);

            if (!ativo) return;

            if (!resultado.ok) {
                setErroTalhao(resultado);
                return;
            }

            setTalhao(resultado.dados);
        }

        carregarTalhao();

        return () => {
            ativo = false;
        };
    }, [id, tentativa]);

    // Consulta os lotes sempre que os filtros são aplicados.
    useEffect(() => {
        let ativo = true;

        async function carregarLotes() {
            setLotes(null);
            setErroLotes(null);

            const resultado = await listarLotes(
                id,
                filtrosAplicados,
            );

            if (!ativo) return;

            if (!resultado.ok) {
                setErroLotes(resultado);
                return;
            }

            setLotes(resultado.dados);
        }

        carregarLotes();

        return () => {
            ativo = false;
        };
    }, [id, filtrosAplicados, tentativa]);

    function alterarFiltro(campo, valor) {
        setFiltros((atual) => ({
            ...atual,
            [campo]: valor,
        }));

        setErroPeriodo('');
    }

    function aplicarFiltros(evento) {
        evento.preventDefault();

        const { dataInicial, dataFinal } = filtros;

        if (
            dataInicial &&
            dataFinal &&
            dataInicial > dataFinal
        ) {
            setErroPeriodo(MENSAGEM_PERIODO_INVALIDO);
            return;
        }

        setErroPeriodo('');

        setFiltrosAplicados({ ...filtros });
    }

    function limparFiltros() {
        setFiltros({ ...FILTROS_VAZIOS });

        setFiltrosAplicados({ ...FILTROS_VAZIOS });

        setErroPeriodo('');
    }

    const filtrando = Boolean(
        filtrosAplicados.dataInicial ||
        filtrosAplicados.dataFinal,
    );

    const erro = erroTalhao || erroLotes;

    const carregando =
        !erro && (talhao === null || lotes === null);

    const naoEncontrado = erro?.status === 404;

    return (
        <section>
            <div className="head">
                <div>
                    <h1>
                        {talhao
                            ? `Lotes do talhão ${talhao.codigo}`
                            : 'Lotes do talhão'}
                    </h1>

                    {talhao && (
                        <p>
                            {talhao.cultura}

                            {lotes && (
                                <>
                                    {' · '}
                                    {lotes.length}{' '}
                                    {lotes.length === 1
                                        ? 'lote'
                                        : 'lotes'}
                                </>
                            )}
                        </p>
                    )}
                </div>

                <Link
                    to="/talhoes"
                    className="btn ghost link-btn"
                >
                    Voltar para talhões
                </Link>
            </div>

            {!naoEncontrado && (
                <form
                    className="card hist-filtros"
                    aria-label="Filtros de lotes"
                    onSubmit={aplicarFiltros}
                    noValidate
                >
                    <div className="hist-filtros-campos">
                        <div className="hist-filtro">
                            <label htmlFor="lote-data-inicial">
                                Data inicial
                            </label>

                            <input
                                id="lote-data-inicial"
                                type="date"
                                value={filtros.dataInicial}
                                aria-invalid={
                                    erroPeriodo
                                        ? 'true'
                                        : undefined
                                }
                                aria-describedby={
                                    erroPeriodo
                                        ? 'lote-erro-periodo'
                                        : undefined
                                }
                                onChange={(e) =>
                                    alterarFiltro(
                                        'dataInicial',
                                        e.target.value,
                                    )
                                }
                            />
                        </div>

                        <div className="hist-filtro">
                            <label htmlFor="lote-data-final">
                                Data final
                            </label>

                            <input
                                id="lote-data-final"
                                type="date"
                                value={filtros.dataFinal}
                                aria-invalid={
                                    erroPeriodo
                                        ? 'true'
                                        : undefined
                                }
                                aria-describedby={
                                    erroPeriodo
                                        ? 'lote-erro-periodo'
                                        : undefined
                                }
                                onChange={(e) =>
                                    alterarFiltro(
                                        'dataFinal',
                                        e.target.value,
                                    )
                                }
                            />
                        </div>
                    </div>

                    {erroPeriodo && (
                        <div
                            id="lote-erro-periodo"
                            className="form-err"
                            role="alert"
                        >
                            {erroPeriodo}
                        </div>
                    )}

                    <div className="hist-filtros-acoes">
                        <button
                            type="submit"
                            className="btn"
                        >
                            Aplicar filtros
                        </button>

                        <button
                            type="button"
                            className="btn ghost"
                            onClick={limparFiltros}
                        >
                            Limpar filtros
                        </button>
                    </div>
                </form>
            )}

            {erro && (
                <div className="form-err" role="alert">
                    {erro.mensagem}{' '}

                    {!naoEncontrado && (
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

            {carregando && (
                <p className="sub" role="status">
                    Carregando lotes...
                </p>
            )}

            {talhao && lotes && !erro && (
                <div className="card">
                    {lotes.length === 0 ? (
                        <div className="vazio">
                            {filtrando
                                ? 'Nenhum lote encontrado para o período selecionado.'
                                : 'Não há lotes registrados neste talhão.'}
                        </div>
                    ) : (
                        <table
                            className="tabela tabela-lotes"
                            aria-label="Lotes do talhão"
                        >
                            <thead>
                            <tr>
                                <th>Código do lote</th>
                                <th>Data da colheita</th>
                                <th>Quantidade</th>
                                <th>Situação</th>
                                <th>Ações</th>
                            </tr>
                            </thead>

                            <tbody>
                            {lotes.map((lote) => (
                                <tr key={lote.id}>
                                    <td data-label="Código do lote">
                                        <strong>
                                            {lote.codigo}
                                        </strong>
                                    </td>

                                    <td data-label="Data da colheita">
                                        {formatarData(
                                            lote.dataColheita,
                                        )}
                                    </td>

                                    <td data-label="Quantidade">
                                        {formatarQuantidade(
                                            lote.quantidade,
                                        )}
                                    </td>

                                    <td data-label="Situação">
                                        <EstadoLote
                                            cancelado={
                                                lote.cancelado
                                            }
                                        />
                                    </td>

                                    <td className="acoes">
                                        <Link
                                            to={
                                                `/rastreabilidade/lote/` +
                                                encodeURIComponent(
                                                    lote.codigo,
                                                )
                                            }
                                            className="btn ghost sm link-btn"
                                            aria-label={`Ver detalhes do lote ${lote.codigo}`}
                                        >
                                            Ver detalhes
                                        </Link>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    )}
                </div>
            )}
        </section>
    );
}
