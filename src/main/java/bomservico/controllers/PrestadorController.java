package bomservico.controllers;

import bomservico.dto.Pedidos;
import bomservico.dto.Respostas;
import bomservico.services.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/** Area de quem entrou no sistema. O login sempre vem do token, nunca do pedido. */
@RestController
@RequestMapping("/api")
public class PrestadorController {
    private final AnuncioService anuncios;
    private final UsuarioService usuarios;
    private final MensagemService mensagens;

    public PrestadorController(AnuncioService anuncios, UsuarioService usuarios, MensagemService mensagens) {
        this.anuncios = anuncios;
        this.usuarios = usuarios;
        this.mensagens = mensagens;
    }

    @GetMapping("/eu")
    public Respostas.DadosUsuario eu(Authentication quem) {
        return Respostas.DadosUsuario.de(usuarios.buscar(quem.getName()));
    }

    @PutMapping("/eu")
    public Respostas.DadosUsuario alterar(Authentication quem, @Valid @RequestBody Pedidos.Dados dados) {
        return Respostas.DadosUsuario.de(usuarios.alterar(quem.getName(), dados));
    }

    @GetMapping("/eu/anuncios")
    public List<Respostas.DadosAnuncio> meusAnuncios(Authentication quem) {
        return anuncios.doPrestador(quem.getName());
    }

    @GetMapping("/eu/mensagens")
    public List<Respostas.DadosMensagem> minhasMensagens(Authentication quem) {
        return mensagens.doPrestador(quem.getName());
    }

    @PostMapping("/anuncios")
    @ResponseStatus(HttpStatus.CREATED)
    public Respostas.DadosAnuncio criar(Authentication quem, @Valid @RequestBody Pedidos.DadosAnuncio pedido) {
        return anuncios.criar(quem.getName(), pedido);
    }

    @PutMapping("/anuncios/{id}")
    public Respostas.DadosAnuncio alterar(Authentication quem, @PathVariable Long id,
                                          @Valid @RequestBody Pedidos.DadosAnuncio pedido) {
        return anuncios.alterar(id, quem.getName(), pedido);
    }

    @DeleteMapping("/anuncios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(Authentication quem, @PathVariable Long id) {
        boolean admin = quem.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        anuncios.apagar(id, quem.getName(), admin);
    }

    @PostMapping("/anuncios/{id}/fotos")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Long> incluirFoto(Authentication quem, @PathVariable Long id,
                                         @RequestParam MultipartFile foto) throws IOException {
        return Map.of("id", anuncios.incluirFoto(id, quem.getName(), foto.getBytes()));
    }

    @DeleteMapping("/fotos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagarFoto(Authentication quem, @PathVariable Long id) {
        anuncios.apagarFoto(id, quem.getName());
    }

    @PutMapping("/mensagens/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void marcar(Authentication quem, @PathVariable Long id, @RequestBody Pedidos.Leitura leitura) {
        mensagens.marcar(id, quem.getName(), leitura.lida());
    }

    @DeleteMapping("/mensagens/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagarMensagem(Authentication quem, @PathVariable Long id) {
        mensagens.apagar(id, quem.getName());
    }
}
