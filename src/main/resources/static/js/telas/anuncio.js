import { api } from '../api.js';
import { campo, html, ligarForm } from '../util.js';
import { cartaz, tirasQueSairam } from './cartaz.js';

export async function anuncio(caixa, { valor }) {
    const dados = await api.ver(`anuncios/${valor}`);
    const nome = dados.prestador.split(' ')[0];
    caixa.innerHTML = html`<div class="aberto">
        ${cartaz(dados, { aberto: true })}
        <section class="painel" aria-labelledby="falar">
            <h2 id="falar">Fale com ${nome}</h2>
            <form>
                ${campo('nome', 'Seu nome', { maxlength: 60, autocomplete: 'name' })}
                ${campo('telefone', 'Telefone', { tipo: 'tel', maxlength: 20, placeholder: '(18) 99999-0000', autocomplete: 'tel-national' })}
                ${campo('email', 'E-mail (opcional)', { tipo: 'email', maxlength: 120, autocomplete: 'email' })}
                ${campo('texto', 'O que você precisa', { tipo: 'textarea', maxlength: 1000 })}
                <button>Enviar mensagem</button>
                <p class="dica">Só ${nome} vê seus dados.</p>
            </form>
        </section>
    </div>`;

    ligarForm(caixa.querySelector('form'), async form => {
        await api.criar(`anuncios/${valor}/mensagens`, Object.fromEntries(form));
        arrancarTira();
        const painel = caixa.querySelector('.painel');
        painel.innerHTML = html`<h2 tabindex="-1">Mensagem enviada</h2><p>${nome} recebeu seu telefone e vai entrar em contato.</p>
            <p class="acoes"><a class="botao leve" href="#/">Ver outros anúncios</a></p>`;
        painel.querySelector('h2').focus();
    });

    function arrancarTira() {
        const proxima = tirasQueSairam(dados, dados.interessados + 1).at(-1);
        if (dados.interessados >= 7) return;
        const tira = caixa.querySelectorAll('.tira')[proxima];
        tira.classList.add('caindo');
        tira.addEventListener('animationend', () => tira.classList.replace('caindo', 'arrancada'));
    }
    return dados.titulo;
}
