package bomservico.controllers;

import bomservico.services.Erro;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.TreeMap;

/** Todo erro sai no mesmo formato: detail com o texto e campos com o problema de cada campo. */
@RestControllerAdvice
public class ErrosController extends ResponseEntityExceptionHandler {
    @ExceptionHandler(Erro.class)
    ResponseEntity<ProblemDetail> erro(Erro erro) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(erro.getStatus(), erro.getMessage());
        if (erro.getCampo() != null)
            problema.setProperty("campos", Map.of(erro.getCampo(), erro.getMessage()));
        return ResponseEntity.status(erro.getStatus()).body(problema);
    }

    /** Duas pessoas gravaram a mesma coisa ao mesmo tempo e o banco recusou a segunda. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ProblemDetail> conflito(DataIntegrityViolationException erro) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Isso acabou de mudar. Atualize a página e tente de novo"));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException erro,
            HttpHeaders cabecalhos, HttpStatusCode status, WebRequest pedido) {
        Map<String, String> campos = new TreeMap<>();
        erro.getFieldErrors().forEach(e -> campos.putIfAbsent(
                e.getField().replace("dados.", "").replaceAll("\\[.*", ""), e.getDefaultMessage()));
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, "Confira os campos marcados");
        problema.setProperty("campos", campos);
        return ResponseEntity.status(status).body(problema);
    }

    @Override
    protected ResponseEntity<Object> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException erro,
            HttpHeaders cabecalhos, HttpStatusCode status, WebRequest pedido) {
        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE).body(ProblemDetail.forStatusAndDetail(
                HttpStatus.CONTENT_TOO_LARGE, "Envie uma foto em JPG ou PNG de até 5 MB"));
    }
}
