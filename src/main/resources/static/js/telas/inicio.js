import { api } from '../api.js';
import { html } from '../util.js';
import { cartaz, corDaCategoria } from './cartaz.js';

export async function inicio(caixa, { consulta }) {
    const busca = consulta.get('busca') ?? '';
    const categoria = Number(consulta.get('categoria')) || null;
    const pagina = Number(consulta.get('pagina')) || 0;
    const link = mudancas => {
        const novo = new URLSearchParams(Object.entries({ busca, categoria, ...mudancas }).filter(([, valor]) => valor));
        return `#/${novo.size ? '?' + novo : ''}`;
    };

    const parametros = new URLSearchParams({ busca, pagina, ...(categoria && { categoria }) });
    const [categorias, achados] = await Promise.all([api.ver('categorias'), api.ver(`anuncios?${parametros}`)]);
    const filtrando = busca || categoria;

    caixa.innerHTML = html`
        <section class="procura">
            <h1>Quem faz isso pra você?</h1>
            <form role="search">
                <input type="search" name="busca" value="${busca}" aria-label="O que você precisa" placeholder="chuveiro, frete, bolo..." maxlength="80">
                <button>Procurar</button>
            </form>
            <nav class="categorias" aria-label="Categorias">
                ${categorias.map(c => html`<a data-cor="${corDaCategoria(c.id)}" href="${link({ categoria: c.id === categoria ? null : c.id })}"${c.id === categoria && html` aria-current="true"`}>${c.nome}</a>`)}
            </nav>
        </section>
        <section aria-label="Anúncios">
            ${filtrando && html`<div class="resumo"><p>${achados.total === 1 ? '1 anúncio' : `${achados.total} anúncios`}</p><a href="#/">Limpar a procura</a></div>`}
            ${achados.anuncios.length > 0 && html`<div class="muro">${achados.anuncios.map(a => cartaz(a))}</div>`}
            ${achados.total === 0 && (filtrando
                ? html`<div class="vazio"><h2>Ninguém anunciou isso ainda</h2><p>Tente uma palavra mais curta ou veja outra categoria.</p><a class="botao" href="#/">Ver todos os anúncios</a></div>`
                : html`<div class="vazio"><h2>O mural está vazio</h2><p>Cadastre-se e coloque o primeiro anúncio.</p><a class="botao" href="#/cadastro">Quero anunciar</a></div>`)}
            ${achados.paginas > 1 && html`<nav class="paginas" aria-label="Páginas">
                ${pagina > 0 && html`<a class="botao leve" href="${link({ pagina: pagina - 1 })}">Mais novos</a>`}
                <span>Página ${achados.pagina + 1} de ${achados.paginas}</span>
                ${pagina + 1 < achados.paginas && html`<a class="botao leve" href="${link({ pagina: pagina + 1 })}">Mais antigos</a>`}
            </nav>`}
        </section>`;

    caixa.querySelector('form').addEventListener('submit', evento => {
        evento.preventDefault();
        location.hash = link({ busca: new FormData(evento.target).get('busca').trim() });
    });
}
