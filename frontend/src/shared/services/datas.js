/**
 * Data de hoje no fuso do aparelho, no formato yyyy-MM-dd (o mesmo da API e do input type="date").
 * Usada para já deixar a data preenchida nas telas de registro (D9: menos toques).
 */
export function dataLocalHoje() {
    const hoje = new Date();

    const ano = hoje.getFullYear();
    const mes = String(hoje.getMonth() + 1).padStart(2, '0');
    const dia = String(hoje.getDate()).padStart(2, '0');

    return `${ano}-${mes}-${dia}`;
}