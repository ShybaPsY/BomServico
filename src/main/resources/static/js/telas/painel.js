import { api, sessao } from '../api.js';
import { avisar, campo, dataCurta, DIAS, html, ligarForm, textoDosDias } from '../util.js';
import { camposDosDados } from './acesso.js';

function moldura(caixa, atual, miolo) {
    const aba = (para, texto) => html`<a href="#/painel${para}"${para === atual && html` aria-current="page"`}>${texto}</a>`;
    caixa.innerHTML = html`<h1 class="titulo">Seu painel</h1>
        <nav class="abas" aria-label="Seu painel">${aba('', 'Mensagens')}${aba('/anuncios', 'Meus anúncios')}${aba('/dados', 'Meus dados')}</nav>
        <div class="painel">${miolo}</div>`;
}

export async function mensagens(caixa) {
    let lista = await api.ver('eu/mensagens');
    desenhar();

    function desenhar() {
        moldura(caixa, '', lista.length === 0
            ? html`<h2>Nenhuma mensagem</h2><p>Quando alguém escrever pelo seu anúncio, a mensagem aparece aqui.</p>`
            : html`<ul class="linhas">${lista.map(m => html`<li class="${!m.lida && 'nova'}" data-id="${m.id}">
                <div>
                    <h3>${m.nome}</h3>
                    <p class="dica">${m.anuncio}, ${dataCurta(m.criadaEm)}</p>
                    <p>${m.texto}</p>
                    <p><a href="tel:+55${m.telefone.replace(/\D/g, '')}">${m.telefone}</a>${m.email && html`, <a href="mailto:${m.email}">${m.email}</a>`}</p>
                </div>
                <div class="acoes"><button class="texto" data-acao="ler">${m.lida ? 'Marcar como não lida' : 'Marcar como lida'}</button><button class="texto" data-acao="apagar">Apagar</button></div>
            </li>`)}</ul>`);
        caixa.querySelectorAll('[data-acao]').forEach(botao => botao.addEventListener('click', () => agir(botao)));
    }

    async function agir(botao) {
        const id = Number(botao.closest('li').dataset.id);
        const mensagem = lista.find(m => m.id === id);
        try {
            if (botao.dataset.acao === 'ler') {
                await api.alterar(`mensagens/${id}`, { lida: !mensagem.lida });
                mensagem.lida = !mensagem.lida;
            } else {
                if (!confirm(`Apagar a mensagem de ${mensagem.nome}?`)) return;
                await api.apagar(`mensagens/${id}`);
                lista = lista.filter(m => m !== mensagem);
                avisar('Mensagem apagada');
            }
            desenhar();
        } catch (erro) {
            avisar(erro.message);
        }
    }
    return 'Mensagens';
}

export async function meusAnuncios(caixa) {
    let lista = await api.ver('eu/anuncios');
    desenhar();

    function desenhar() {
        moldura(caixa, '/anuncios', html`<p class="acoes"><a class="botao" href="#/painel/anuncios/novo">Novo anúncio</a></p><br>
            ${lista.length === 0 && html`<p>Você ainda não tem anúncios.</p>`}
            <ul class="linhas">${lista.map(a => html`<li data-id="${a.id}">
                <div>
                    <h3><a href="#/anuncio/${a.id}">${a.titulo}</a></h3>
                    <p class="dica">${a.categorias.map(c => c.nome).join(', ')}. ${textoDosDias(a.dias)}, das ${a.inicio} às ${a.fim}</p>
                    <p>${a.interessados === 1 ? '1 mensagem recebida' : `${a.interessados} mensagens recebidas`}</p>
                </div>
                <div class="acoes"><a href="#/painel/anuncios/${a.id}">Alterar</a><button class="texto">Apagar</button></div>
            </li>`)}</ul>`);
        caixa.querySelectorAll('li button').forEach(botao => botao.addEventListener('click', async () => {
            const anuncio = lista.find(a => a.id === Number(botao.closest('li').dataset.id));
            if (!confirm(`Apagar "${anuncio.titulo}"? As fotos e as mensagens dele somem junto.`)) return;
            try {
                await api.apagar(`anuncios/${anuncio.id}`);
                lista = lista.filter(a => a !== anuncio);
                avisar('Anúncio apagado');
                desenhar();
            } catch (erro) {
                avisar(erro.message);
            }
        }));
    }
    return 'Meus anúncios';
}

export async function editarAnuncio(caixa, { valor }) {
    const novo = valor === 'novo';
    const [categorias, meus] = await Promise.all([api.ver('categorias'), novo ? [] : api.ver('eu/anuncios')]);
    const a = novo ? { titulo: '', descricao: '', dias: ['SEG', 'TER', 'QUA', 'QUI', 'SEX'], inicio: '08:00', fim: '18:00', categorias: [], fotos: [] }
        : meus.find(anuncio => anuncio.id === Number(valor));
    if (!a) throw new Error('Esse anúncio não é seu ou já foi apagado');

    moldura(caixa, '/anuncios', html`<h2>${novo ? 'Novo anúncio' : 'Alterar anúncio'}</h2>
        <form class="estreito">
            ${campo('titulo', 'Título', { valor: a.titulo, maxlength: 60, placeholder: 'Conserto de máquina de lavar' })}
            ${campo('descricao', 'O que você faz', { valor: a.descricao, tipo: 'textarea', maxlength: 1000 })}
            <fieldset><legend>Categorias (até 3)</legend><div class="opcoes">
                ${categorias.map(c => html`<label><input type="checkbox" name="categorias" value="${c.id}"${a.categorias.some(minha => minha.id === c.id) && html` checked`}><span>${c.nome}</span></label>`)}
            </div></fieldset>
            <fieldset><legend>Dias de atendimento</legend><div class="opcoes">
                ${DIAS.map(([codigo, nome]) => html`<label><input type="checkbox" name="dias" value="${codigo}"${a.dias.includes(codigo) && html` checked`}><span>${nome}</span></label>`)}
            </div></fieldset>
            <div class="dupla">${campo('inicio', 'Das', { valor: a.inicio, tipo: 'time' })}${campo('fim', 'Até', { valor: a.fim, tipo: 'time' })}</div>
            <fieldset><legend>Fotos (até 3)</legend>
                <ul class="miniaturas"></ul>
                <div class="campo"><input type="file" name="foto" accept="image/jpeg,image/png" aria-label="Incluir foto"></div>
            </fieldset>
            <p class="acoes"><button>${novo ? 'Publicar' : 'Salvar'}</button><a href="#/painel/anuncios">Voltar sem salvar</a></p>
        </form>`);

    // as fotos so vao para o servidor (ou saem dele) quando o anuncio e salvo
    let fotos = a.fotos.map(id => ({ id, endereco: `api/fotos/${id}` }));
    const apagadas = [];
    let salvo = novo ? null : a.id;
    const form = caixa.querySelector('form');
    const escolher = form.foto;
    escolher.addEventListener('change', () => {
        if (escolher.files[0]) fotos.push({ arquivo: escolher.files[0], endereco: URL.createObjectURL(escolher.files[0]) });
        escolher.value = '';
        desenharFotos();
    });

    function desenharFotos() {
        const lista = caixa.querySelector('.miniaturas');
        lista.innerHTML = html`${fotos.map((foto, i) => html`<li><img src="${foto.endereco}" alt="Foto ${i + 1}"><button type="button" class="texto">Tirar</button></li>`)}`;
        lista.querySelectorAll('button').forEach((botao, i) => botao.addEventListener('click', () => {
            const [tirada] = fotos.splice(i, 1);
            if (tirada.id) apagadas.push(tirada.id);
            desenharFotos();
        }));
        escolher.closest('.campo').hidden = fotos.length >= 3;
    }
    desenharFotos();

    ligarForm(form, async dados => {
        const corpo = {
            titulo: dados.get('titulo'), descricao: dados.get('descricao'), inicio: dados.get('inicio'), fim: dados.get('fim'),
            dias: dados.getAll('dias'), categorias: dados.getAll('categorias').map(Number),
        };
        // se uma foto falhar depois de publicar, tentar de novo altera em vez de publicar outro igual
        if (salvo) await api.alterar(`anuncios/${salvo}`, corpo);
        else salvo = (await api.criar('anuncios', corpo)).id;
        while (apagadas.length) {
            await api.apagar(`fotos/${apagadas[0]}`);
            apagadas.shift();
        }
        for (const foto of fotos.filter(f => f.arquivo)) {
            const envio = new FormData();
            envio.append('foto', foto.arquivo);
            foto.id = (await api.criar(`anuncios/${salvo}/fotos`, envio)).id;
            delete foto.arquivo;
        }
        avisar(novo ? 'Anúncio publicado' : 'Anúncio salvo');
        location.hash = '#/painel/anuncios';
    });
    return novo ? 'Novo anúncio' : 'Alterar anúncio';
}

export async function meusDados(caixa) {
    const eu = await api.ver('eu');
    moldura(caixa, '/dados', html`<form class="estreito">${camposDosDados(eu)}<p class="acoes"><button>Salvar</button></p></form>`);
    ligarForm(caixa.querySelector('form'), async form => {
        const salvo = await api.alterar('eu', Object.fromEntries(form));
        sessao.abrir({ ...sessao.atual, nome: salvo.nome });
        avisar('Dados salvos');
    });
    return 'Meus dados';
}
