const TROCAS = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' };

class Html {
    constructor(texto) { this.texto = texto; }
    toString() { return this.texto; }
}

function escapar(valor) {
    if (valor instanceof Html) return valor.texto;
    if (Array.isArray(valor)) return valor.map(escapar).join('');
    if (valor === null || valor === undefined || valor === false) return '';
    return String(valor).replace(/[&<>"']/g, letra => TROCAS[letra]);
}

/** Monta HTML escapando tudo o que vem de fora: html`<p>${texto}</p>` */
export function html(partes, ...valores) {
    return new Html(partes.reduce((tudo, parte, i) => tudo + escapar(valores[i - 1]) + parte));
}

export const DIAS = [['SEG', 'Seg'], ['TER', 'Ter'], ['QUA', 'Qua'], ['QUI', 'Qui'], ['SEX', 'Sex'], ['SAB', 'Sáb'], ['DOM', 'Dom']];

/** ['SEG','TER','QUA','SEX'] vira "Seg a Qua, Sex" */
export function textoDosDias(dias) {
    if (dias.length === 7) return 'Todos os dias';
    const grupos = [];
    DIAS.forEach(([codigo, nome], i) => {
        if (!dias.includes(codigo)) return;
        const ultimo = grupos.at(-1);
        if (ultimo && ultimo.fim === i - 1) Object.assign(ultimo, { fim: i, ate: nome });
        else grupos.push({ inicio: i, fim: i, de: nome, ate: nome });
    });
    return grupos.map(g => g.inicio === g.fim ? g.de : g.fim === g.inicio + 1 ? `${g.de} e ${g.ate}` : `${g.de} a ${g.ate}`).join(', ');
}

export function dataCurta(texto) {
    return new Date(texto).toLocaleString('pt-BR', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' });
}

let relogio;
export function avisar(texto) {
    const aviso = document.getElementById('aviso');
    aviso.textContent = texto;
    clearTimeout(relogio);
    relogio = setTimeout(() => aviso.textContent = '', 5000);
}

export function campo(nome, titulo, extra = {}) {
    const { valor = '', tipo = 'text', dica, ...atributos } = extra;
    const outros = Object.entries(atributos).map(([chave, v]) => html` ${chave}="${v}"`);
    return html`<div class="campo">
        <label for="${nome}">${titulo}</label>
        ${tipo === 'textarea'
            ? html`<textarea id="${nome}" name="${nome}"${outros}>${valor}</textarea>`
            : html`<input id="${nome}" name="${nome}" type="${tipo}" value="${valor}"${outros}>`}
        ${dica && html`<p class="dica">${dica}</p>`}
    </div>`;
}

/** Liga um formulario: trava o botao enquanto envia e mostra o erro embaixo de cada campo. */
export function ligarForm(form, enviar) {
    form.noValidate = true;
    form.addEventListener('submit', async evento => {
        evento.preventDefault();
        limparErros(form);
        const botao = form.querySelector('button:not([type=button])');
        botao.disabled = true;
        try {
            await enviar(new FormData(form));
        } catch (erro) {
            mostrarErros(form, erro);
        } finally {
            botao.disabled = false;
        }
    });
}

function limparErros(form) {
    form.querySelectorAll('.erro').forEach(e => e.remove());
    form.querySelectorAll('[aria-invalid]').forEach(e => { e.removeAttribute('aria-invalid'); e.removeAttribute('aria-describedby'); });
}

function mostrarErros(form, erro) {
    const soltos = [];
    let primeiro;
    for (const [nome, texto] of Object.entries(erro.campos ?? {})) {
        const alvo = form.querySelector(`[name="${nome}"]`);
        if (!alvo) { soltos.push(texto); continue; }
        const p = Object.assign(document.createElement('p'), { className: 'erro', id: `erro-${nome}`, textContent: texto });
        (alvo.closest('.campo, fieldset')).append(p);
        alvo.setAttribute('aria-invalid', 'true');
        alvo.setAttribute('aria-describedby', p.id);
        primeiro ??= alvo;
    }
    if (soltos.length || !primeiro) {
        const p = Object.assign(document.createElement('p'), { className: 'erro', textContent: soltos.join('. ') || erro.message });
        p.setAttribute('role', 'alert');
        form.append(p);
    }
    primeiro?.focus();
}
