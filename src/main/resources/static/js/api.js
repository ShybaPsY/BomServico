const CHAVE = 'bomservico';

export const sessao = {
    get atual() { return JSON.parse(sessionStorage.getItem(CHAVE)); },
    abrir(entrada) { sessionStorage.setItem(CHAVE, JSON.stringify(entrada)); },
    fechar() { sessionStorage.removeItem(CHAVE); },
};

export class ErroDaApi extends Error {
    constructor(status, mensagem, campos) {
        super(mensagem);
        this.status = status;
        this.campos = campos;
    }
}

async function pedir(metodo, caminho, corpo) {
    const cabecalhos = {};
    const token = sessao.atual?.token;
    if (token) cabecalhos.Authorization = `Bearer ${token}`;
    if (corpo && !(corpo instanceof FormData)) {
        cabecalhos['Content-Type'] = 'application/json';
        corpo = JSON.stringify(corpo);
    }
    let resposta;
    try {
        resposta = await fetch(`api/${caminho}`, { method: metodo, headers: cabecalhos, body: corpo });
    } catch {
        throw new ErroDaApi(0, 'Sem conexão com o servidor. Confira a internet e tente de novo');
    }
    if (resposta.status === 401 && token) {
        sessao.fechar();
        location.hash = '#/entrar';
        throw new ErroDaApi(401, 'Seu acesso venceu. Entre de novo');
    }
    const texto = await resposta.text();
    let dados = null;
    try {
        dados = texto && JSON.parse(texto);
    } catch {
        // resposta que nao veio do sistema, como a pagina de erro de um proxy
    }
    if (!resposta.ok) throw new ErroDaApi(resposta.status, dados?.detail ?? 'Algo deu errado. Tente de novo', dados?.campos);
    return dados;
}

export const api = {
    ver: caminho => pedir('GET', caminho),
    criar: (caminho, corpo) => pedir('POST', caminho, corpo),
    alterar: (caminho, corpo) => pedir('PUT', caminho, corpo),
    apagar: caminho => pedir('DELETE', caminho),
};
