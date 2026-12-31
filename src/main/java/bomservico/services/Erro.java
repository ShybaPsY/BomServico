package bomservico.services;

import org.springframework.http.HttpStatus;

/** Erro que pode ser mostrado para quem esta usando o site. */
public class Erro extends RuntimeException {
    private final HttpStatus status;
    private final String campo;

    private Erro(HttpStatus status, String campo, String mensagem) {
        super(mensagem);
        this.status = status;
        this.campo = campo;
    }

    public static Erro naoEncontrado(String mensagem) {
        return new Erro(HttpStatus.NOT_FOUND, null, mensagem);
    }

    public static Erro proibido() {
        return new Erro(HttpStatus.FORBIDDEN, null, "Isso não é seu para alterar");
    }

    public static Erro conflito(String campo, String mensagem) {
        return new Erro(HttpStatus.CONFLICT, campo, mensagem);
    }

    public static Erro invalido(String campo, String mensagem) {
        return new Erro(HttpStatus.BAD_REQUEST, campo, mensagem);
    }

    public static Erro naoEntrou() {
        return new Erro(HttpStatus.UNAUTHORIZED, null, "Login ou senha incorretos");
    }

    public static Erro muitasTentativas() {
        return new Erro(HttpStatus.TOO_MANY_REQUESTS, null, "Muitas tentativas. Espere alguns minutos e tente de novo");
    }

    public HttpStatus getStatus() { return status; }
    public String getCampo() { return campo; }
}
