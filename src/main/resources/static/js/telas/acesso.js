import { api, sessao } from '../api.js';
import { campo, html, ligarForm } from '../util.js';

function comecar(entrada) {
    sessao.abrir(entrada);
    location.hash = entrada.papel === 'ADMIN' ? '#/admin' : '#/painel';
}

export function camposDosDados(eu = {}) {
    return html`
        ${campo('nome', 'Nome', { valor: eu.nome, maxlength: 60, autocomplete: 'name', dica: 'É o nome que aparece no anúncio.' })}
        ${campo('bairro', 'Bairro (opcional)', { valor: eu.bairro ?? '', maxlength: 60 })}
        ${campo('email', 'E-mail', { valor: eu.email, tipo: 'email', maxlength: 120, autocomplete: 'email' })}
        ${campo('telefone', 'Telefone', { valor: eu.telefone, tipo: 'tel', maxlength: 20, placeholder: '(18) 99999-0000', autocomplete: 'tel-national', dica: 'E-mail e telefone não aparecem no site.' })}`;
}

export async function entrar(caixa) {
    const { demo } = await api.ver('sobre');
    caixa.innerHTML = html`<h1 class="titulo">Entrar</h1>
        <div class="painel estreito">
            <form>
                ${campo('login', 'Login', { autocomplete: 'username', autocapitalize: 'none', spellcheck: 'false' })}
                ${campo('senha', 'Senha', { tipo: 'password', autocomplete: 'current-password' })}
                <p class="acoes"><button>Entrar</button><a href="#/cadastro">Criar cadastro</a></p>
            </form>
        </div>
        ${demo && html`<div class="demo estreito">
            <p>Este site está com dados de exemplo. Para experimentar, entre como:</p>
            <p class="acoes"><button type="button" class="leve" data-login="beto" data-senha="beto1234">Beto, prestador</button>
            <button type="button" class="leve" data-login="admin" data-senha="admin123">Administrador</button></p>
        </div>`}`;
    ligarForm(caixa.querySelector('form'), async form => comecar(await api.criar('entrar', Object.fromEntries(form))));
    caixa.querySelectorAll('[data-login]').forEach(botao => botao.addEventListener('click', () => {
        const form = caixa.querySelector('form');
        form.login.value = botao.dataset.login;
        form.senha.value = botao.dataset.senha;
        form.requestSubmit();
    }));
    return 'Entrar';
}

export async function cadastro(caixa) {
    caixa.innerHTML = html`<h1 class="titulo">Anuncie seu serviço</h1>
        <div class="painel estreito">
            <form>
                ${camposDosDados()}
                ${campo('login', 'Login', { maxlength: 30, autocomplete: 'username', autocapitalize: 'none', spellcheck: 'false', dica: 'Letras minúsculas, números, ponto ou hífen.' })}
                ${campo('senha', 'Senha', { tipo: 'password', maxlength: 72, autocomplete: 'new-password', dica: 'Pelo menos 8 caracteres.' })}
                <p class="acoes"><button>Criar cadastro</button><a href="#/entrar">Já tenho cadastro</a></p>
            </form>
        </div>`;
    ligarForm(caixa.querySelector('form'), async form => {
        const { login, senha, ...dados } = Object.fromEntries(form);
        comecar(await api.criar('prestadores', { login: login.trim(), senha, dados }));
    });
    return 'Criar cadastro';
}
