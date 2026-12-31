import { api } from '../api.js';
import { avisar, campo, html, ligarForm } from '../util.js';

function moldura(caixa, atual, miolo) {
    const aba = (para, texto) => html`<a href="#/admin${para}"${para === atual && html` aria-current="page"`}>${texto}</a>`;
    caixa.innerHTML = html`<h1 class="titulo">Administração</h1>
        <nav class="abas" aria-label="Administração">${aba('', 'Categorias')}${aba('/anuncios', 'Anúncios')}</nav>
        <div class="painel">${miolo}</div>`;
}

export async function categorias(caixa) {
    let alterando = null;
    await desenhar();

    async function desenhar() {
        const lista = await api.ver('categorias');
        moldura(caixa, '', html`
            <form class="estreito" id="nova">${campo('nome', 'Nova categoria', { maxlength: 30 })}<p class="acoes"><button>Incluir</button></p></form><br>
            <ul class="linhas">${lista.map(c => html`<li data-id="${c.id}">
                ${c.id === alterando
                    ? html`<form class="estreito" id="altera"><div class="campo"><label for="nome-novo">Nome da categoria</label><input id="nome-novo" name="nome" value="${c.nome}" maxlength="30"></div>
                        <p class="acoes"><button>Salvar</button><button type="button" class="texto" data-acao="desistir">Desistir</button></p></form>`
                    : html`<h3>${c.nome}</h3><div class="acoes"><button class="texto" data-acao="alterar">Alterar</button><button class="texto" data-acao="apagar">Apagar</button></div>`}
            </li>`)}</ul>`);
        ligarForm(caixa.querySelector('#nova'), async form => {
            await api.criar('categorias', { nome: form.get('nome') });
            avisar('Categoria incluída');
            await desenhar();
        });
        const altera = caixa.querySelector('#altera');
        if (altera) {
            altera.nome.focus();
            ligarForm(altera, async form => {
                await api.alterar(`categorias/${alterando}`, { nome: form.get('nome') });
                alterando = null;
                avisar('Categoria salva');
                await desenhar();
            });
        }
        caixa.querySelectorAll('[data-acao]').forEach(botao => botao.addEventListener('click', async () => {
            const id = Number(botao.closest('li').dataset.id);
            try {
                if (botao.dataset.acao === 'apagar') {
                    if (!confirm(`Apagar a categoria ${lista.find(c => c.id === id).nome}?`)) return;
                    await api.apagar(`categorias/${id}`);
                    avisar('Categoria apagada');
                } else alterando = botao.dataset.acao === 'alterar' ? id : null;
                await desenhar();
            } catch (erro) {
                avisar(erro.message);
            }
        }));
    }
    return 'Categorias';
}

export async function moderar(caixa, { consulta }) {
    const busca = consulta.get('busca') ?? '';
    const pagina = Number(consulta.get('pagina')) || 0;
    const endereco = numero => `#/admin/anuncios?${new URLSearchParams({ busca, pagina: numero })}`;
    const achados = await api.ver(`anuncios?${new URLSearchParams({ busca, pagina })}`);
    moldura(caixa, '/anuncios', html`
        <form role="search" class="estreito">${campo('busca', 'Procurar anúncio', { valor: busca, tipo: 'search', maxlength: 80 })}<p class="acoes"><button>Procurar</button></p></form><br>
        ${achados.total === 0 && html`<p>Nenhum anúncio encontrado.</p>`}
        <ul class="linhas">${achados.anuncios.map(a => html`<li data-id="${a.id}">
            <div><h3><a href="#/anuncio/${a.id}">${a.titulo}</a></h3><p class="dica">${a.prestador}. ${a.categorias.map(c => c.nome).join(', ')}</p><p>${a.descricao}</p></div>
            <div class="acoes"><button class="texto">Apagar</button></div>
        </li>`)}</ul>
        ${achados.paginas > 1 && html`<nav class="paginas" aria-label="Páginas">
            ${pagina > 0 && html`<a href="${endereco(pagina - 1)}">Mais novos</a>`}<span>Página ${pagina + 1} de ${achados.paginas}</span>
            ${pagina + 1 < achados.paginas && html`<a href="${endereco(pagina + 1)}">Mais antigos</a>`}</nav>`}`);
    caixa.querySelector('form').addEventListener('submit', evento => {
        evento.preventDefault();
        location.hash = `#/admin/anuncios?${new URLSearchParams({ busca: evento.target.busca.value.trim() })}`;
    });
    caixa.querySelectorAll('li button').forEach(botao => botao.addEventListener('click', async () => {
        const item = botao.closest('li');
        const anuncio = achados.anuncios.find(a => a.id === Number(item.dataset.id));
        if (!confirm(`Apagar "${anuncio.titulo}", de ${anuncio.prestador}?`)) return;
        try {
            await api.apagar(`anuncios/${anuncio.id}`);
            item.remove();
            avisar('Anúncio apagado');
        } catch (erro) {
            avisar(erro.message);
        }
    }));
    return 'Anúncios';
}
