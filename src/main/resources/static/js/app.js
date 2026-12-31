import { sessao } from './api.js';
import { html } from './util.js';
import { inicio } from './telas/inicio.js';
import { anuncio } from './telas/anuncio.js';
import { entrar, cadastro } from './telas/acesso.js';
import { mensagens, meusAnuncios, editarAnuncio, meusDados } from './telas/painel.js';
import { categorias, moderar } from './telas/admin.js';

// caminho, tela e quem pode abrir
const ROTAS = [
    [/^\/$/, inicio],
    [/^\/anuncio\/(\d+)$/, anuncio],
    [/^\/entrar$/, entrar],
    [/^\/cadastro$/, cadastro],
    [/^\/painel$/, mensagens, 'PRESTADOR'],
    [/^\/painel\/anuncios$/, meusAnuncios, 'PRESTADOR'],
    [/^\/painel\/anuncios\/(novo|\d+)$/, editarAnuncio, 'PRESTADOR'],
    [/^\/painel\/dados$/, meusDados, 'PRESTADOR'],
    [/^\/admin$/, categorias, 'ADMIN'],
    [/^\/admin\/anuncios$/, moderar, 'ADMIN'],
];

const conteudo = document.getElementById('conteudo');
const topo = document.getElementById('topo');
let abertura = 0;
let telaAnterior;

function desenharTopo(caminho) {
    const eu = sessao.atual;
    const link = (para, texto) => html`<a href="#${para}"${caminho.startsWith(para) && html` aria-current="page"`}>${texto}</a>`;
    topo.innerHTML = html`
        <a class="marca" href="#/">BomServiço</a>
        <nav aria-label="Principal">
            ${!eu && html`${link('/entrar', 'Entrar')}<a class="botao" href="#/cadastro">Quero anunciar</a>`}
            ${eu?.papel === 'PRESTADOR' && link('/painel', eu.nome.split(' ')[0])}
            ${eu?.papel === 'ADMIN' && link('/admin', 'Administração')}
            ${eu && html`<button class="texto" id="sair">Sair</button>`}
        </nav>`;
    topo.querySelector('#sair')?.addEventListener('click', () => {
        sessao.fechar();
        if (caminho === '/') abrir();
        else location.hash = '#/';
    });
}

async function abrir() {
    const [caminho, consulta] = (location.hash.slice(1) || '/').split('?');
    const papel = sessao.atual?.papel;
    const rota = ROTAS.find(([formato]) => formato.test(caminho));
    if (rota?.[2] && rota[2] !== papel) {
        location.replace(papel ? '#/' : '#/entrar');
        return;
    }
    desenharTopo(caminho);
    const minha = ++abertura;
    const caixa = document.createElement('div');
    try {
        if (!rota) throw new Error('Essa página não existe');
        const titulo = await rota[1](caixa, { valor: caminho.match(rota[0])[1], consulta: new URLSearchParams(consulta) });
        if (minha !== abertura) return;
        document.title = titulo ? `${titulo} | BomServiço` : 'BomServiço';
    } catch (erro) {
        if (minha !== abertura) return;
        caixa.innerHTML = html`<div class="vazio"><h2>${erro.message}</h2><a class="botao" href="#/">Ver os anúncios</a></div>`;
        document.title = 'BomServiço';
    }
    conteudo.replaceChildren(caixa);
    // na mesma tela (trocar filtro, por exemplo) nao pula para o topo nem rouba o foco
    if (telaAnterior !== undefined && telaAnterior !== caminho) {
        scrollTo(0, 0);
        conteudo.focus({ preventScroll: true });
    }
    telaAnterior = caminho;
}

document.querySelector('.pular').addEventListener('click', evento => {
    evento.preventDefault();
    conteudo.focus();
});
addEventListener('hashchange', abrir);
abrir();
