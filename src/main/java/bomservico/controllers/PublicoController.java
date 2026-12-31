package bomservico.controllers;

import bomservico.config.Configuracao;
import bomservico.dto.Pedidos;
import bomservico.dto.Respostas;
import bomservico.services.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

/** O que qualquer visitante pode fazer. */
@RestController
@RequestMapping("/api")
public class PublicoController {
    private final AnuncioService anuncios;
    private final UsuarioService usuarios;
    private final MensagemService mensagens;
    private final FotoService fotos;
    private final boolean demo;

    public PublicoController(AnuncioService anuncios, UsuarioService usuarios, MensagemService mensagens,
                             FotoService fotos, Configuracao configuracao) {
        this.anuncios = anuncios;
        this.usuarios = usuarios;
        this.mensagens = mensagens;
        this.fotos = fotos;
        this.demo = configuracao.demo();
    }

    @GetMapping("/sobre")
    public Map<String, Boolean> sobre() {
        return Map.of("demo", demo);
    }

    @PostMapping("/entrar")
    public Respostas.Entrada entrar(@Valid @RequestBody Pedidos.Login pedido) {
        return usuarios.entrar(pedido);
    }

    @PostMapping("/prestadores")
    @ResponseStatus(HttpStatus.CREATED)
    public Respostas.Entrada cadastrar(@Valid @RequestBody Pedidos.Cadastro pedido) {
        return usuarios.cadastrar(pedido);
    }

    @GetMapping("/anuncios")
    public Respostas.Pagina pesquisar(@RequestParam(defaultValue = "") String busca,
                                      @RequestParam(required = false) Long categoria,
                                      @RequestParam(defaultValue = "0") int pagina) {
        return anuncios.pesquisar(busca, categoria, pagina);
    }

    @GetMapping("/anuncios/{id}")
    public Respostas.DadosAnuncio ver(@PathVariable Long id) {
        return anuncios.ver(id);
    }

    @PostMapping("/anuncios/{id}/mensagens")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void enviarMensagem(@PathVariable Long id, @Valid @RequestBody Pedidos.NovaMensagem pedido,
                               HttpServletRequest requisicao) {
        mensagens.enviar(id, pedido, requisicao.getRemoteAddr());
    }

    @GetMapping("/fotos/{id}")
    public ResponseEntity<Resource> foto(@PathVariable Long id) {
        String arquivo = anuncios.arquivoDaFoto(id);
        return ResponseEntity.ok()
                .contentType(arquivo.endsWith("png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic())
                .body(new FileSystemResource(fotos.caminho(arquivo)));
    }
}
