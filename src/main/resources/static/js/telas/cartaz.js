import { html, textoDosDias } from '../util.js';

const CORES = ['amarelo', 'rosa', 'verde', 'azul', 'laranja', 'branco'];
const TIRAS = 8;

/** Cada categoria tem sempre a mesma cor de papel. */
export const corDaCategoria = id => CORES[id % CORES.length];

/** Ordem em que as tirinhas somem: parece sorteada, mas e sempre a mesma para o anuncio. */
function ordemDasTiras(id) {
    const ordem = [...Array(TIRAS).keys()];
    let numero = id * 7919;
    for (let i = TIRAS - 1; i > 0; i--) {
        numero = (numero * 1103515245 + 12345) % 2147483648;
        const j = numero % (i + 1);
        [ordem[i], ordem[j]] = [ordem[j], ordem[i]];
    }
    return ordem;
}

/** Cada pessoa interessada arranca uma tirinha. Sempre sobra pelo menos uma. */
export function tirasQueSairam(anuncio, interessados = anuncio.interessados) {
    return ordemDasTiras(anuncio.id).slice(0, Math.min(interessados, TIRAS - 1));
}

export function cartaz(anuncio, { aberto = false } = {}) {
    const sairam = tirasQueSairam(anuncio);
    const nome = anuncio.prestador.split(' ')[0];
    const tiras = [...Array(TIRAS).keys()].map(i => html`<span class="tira${sairam.includes(i) && ' arrancada'}">Falar com ${nome}</span>`);
    return html`<article class="cartaz" data-cor="${corDaCategoria(anuncio.categorias[0].id)}">
        <div class="folha">
            ${aberto ? html`<h1>${anuncio.titulo}</h1>` : html`<h2><a href="#/anuncio/${anuncio.id}">${anuncio.titulo}</a></h2>`}
            ${aberto && anuncio.fotos.length > 0 && html`<div class="fotos">${anuncio.fotos.map((foto, i) => html`<img src="api/fotos/${foto}" alt="Foto ${i + 1} do serviço">`)}</div>`}
            <p class="descricao">${anuncio.descricao}</p>
            <dl>
                <dt>Quem faz</dt><dd class="quem">${anuncio.prestador}</dd>
                ${anuncio.bairro && html`<dt>Bairro</dt><dd>${anuncio.bairro}</dd>`}
                <dt>Atendimento</dt><dd>${textoDosDias(anuncio.dias)}, das ${anuncio.inicio} às ${anuncio.fim}</dd>
                ${aberto && html`<dt>Categorias</dt><dd>${anuncio.categorias.map(c => c.nome).join(', ')}</dd>`}
            </dl>
        </div>
        <div class="tiras" aria-hidden="true">${tiras}</div>
    </article>`;
}
