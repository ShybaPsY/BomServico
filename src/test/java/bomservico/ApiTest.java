package bomservico;

import bomservico.repositories.FotoRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.*;
import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiTest {
    static final Path PASTA = criarPasta();
    static int numero = 1;

    @Autowired
    MockMvc site;
    @Autowired
    FotoRepository fotos;

    static Path criarPasta() {
        try {
            return Files.createTempDirectory("bomservico");
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @DynamicPropertySource
    static void banco(DynamicPropertyRegistry registro) {
        // com BANCO_URL no ambiente os mesmos testes rodam no PostgreSQL
        if (System.getenv("BANCO_URL") == null)
            registro.add("spring.datasource.url", () -> "jdbc:h2:mem:teste");
        registro.add("bomservico.pasta-fotos", PASTA::toString);
    }

    ResultActions manda(MockHttpServletRequestBuilder pedido, String token, String corpo) throws Exception {
        if (token != null)
            pedido.header("Authorization", "Bearer " + token);
        if (corpo != null)
            pedido.contentType(MediaType.APPLICATION_JSON).content(corpo);
        return site.perform(pedido);
    }

    <T> T le(ResultActions resposta, String caminho) throws Exception {
        return JsonPath.read(resposta.andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8), caminho);
    }

    String entrar(String login, String senha) throws Exception {
        return le(manda(post("/api/entrar"), null, "{\"login\":\"%s\",\"senha\":\"%s\"}".formatted(login, senha))
                .andExpect(status().isOk()), "$.token");
    }

    String novoPrestador() throws Exception {
        return le(manda(post("/api/prestadores"), null, cadastro("pessoa" + numero++, "Pessoa de Teste"))
                .andExpect(status().isCreated()), "$.token");
    }

    String cadastro(String login, String nome) {
        return """
                {"login":"%s","senha":"senha-boa","dados":{"nome":"%s","email":"a@exemplo.com","telefone":"(18) 90000-1234","bairro":"Centro"}}
                """.formatted(login, nome);
    }

    String anuncio(String titulo, String descricao) {
        return """
                {"titulo":"%s","descricao":"%s","dias":["SEX","SEG"],"inicio":"08:00","fim":"18:00","categorias":[1]}
                """.formatted(titulo, descricao);
    }

    long criarAnuncio(String token, String titulo, String descricao) throws Exception {
        Integer id = le(manda(post("/api/anuncios"), token, anuncio(titulo, descricao)).andExpect(status().isCreated()), "$.id");
        return id;
    }

    static final String MENSAGEM = "{\"nome\":\"Ana\",\"telefone\":\"18900001111\",\"email\":\"\",\"texto\":\"Oi\"}";

    ResultActions mensagem(long anuncio, String endereco) throws Exception {
        return manda(post("/api/anuncios/" + anuncio + "/mensagens").with(p -> {
            p.setRemoteAddr(endereco);
            return p;
        }), null, MENSAGEM);
    }

    byte[] imagem(String formato) throws Exception {
        var saida = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(20, 10, BufferedImage.TYPE_INT_RGB), formato, saida);
        return saida.toByteArray();
    }

    ResultActions enviaFoto(long anuncio, String token, byte[] dados) throws Exception {
        return site.perform(multipart("/api/anuncios/" + anuncio + "/fotos")
                .file(new MockMultipartFile("foto", "x.html", "text/html", dados)).header("Authorization", "Bearer " + token));
    }

    long arquivos() throws Exception {
        try (var lista = Files.list(PASTA)) {
            return lista.count();
        }
    }

    @Test
    void anuncioPublicoNaoMostraContatoDoPrestador() throws Exception {
        String texto = manda(get("/api/anuncios"), null, null).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        for (String proibido : List.of("exemplo.com", "90000", "senha", "login"))
            assertFalse(texto.contains(proibido), proibido);
    }

    @Test
    void pesquisaSemAcentoComVariasPalavras() throws Exception {
        String token = novoPrestador();
        long id = criarAnuncio(token, "Afinação de violão", "Troco as cordas 100% na hora");
        for (String busca : List.of("violao", "VIOLÃO cordas", "  afinacao   pessoa ", "100%"))
            manda(get("/api/anuncios").param("busca", busca), null, null).andExpect(jsonPath("$.anuncios[*].id", contains((int) id)));
        for (String busca : List.of("violao guitarra", "100_", "a%b", "\\"))
            manda(get("/api/anuncios").param("busca", busca), null, null).andExpect(jsonPath("$.total", is(0)));
        manda(get("/api/anuncios").param("busca", "eletrica"), null, null)
                .andExpect(jsonPath("$.anuncios[0].titulo", is("Troca de chuveiro e tomada")));
    }

    @Test
    void trocarDeNomeAtualizaAPesquisa() throws Exception {
        String token = novoPrestador();
        criarAnuncio(token, "Conserto de relógio", "Relógio de parede");
        manda(put("/api/eu"), token, "{\"nome\":\"Zuleide Quaresma\",\"email\":\"z@exemplo.com\",\"telefone\":\"1890000-1234\",\"bairro\":\"\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.bairro", nullValue()));
        manda(get("/api/anuncios").param("busca", "zuleide"), null, null).andExpect(jsonPath("$.total", is(1)));
    }

    @Test
    void filtraPorCategoriaEPagina() throws Exception {
        String token = novoPrestador();
        String admin = entrar("admin", "admin123");
        Integer categoria = le(manda(post("/api/categorias"), admin, "{\"nome\":\"Música\"}").andExpect(status().isCreated()), "$.id");
        for (int i = 0; i < 30; i++)
            manda(post("/api/anuncios"), token, anuncio("Som " + i, "x").replace("[1]", "[" + categoria + "]")).andExpect(status().isCreated());
        manda(get("/api/anuncios").param("categoria", "" + categoria), null, null)
                .andExpect(jsonPath("$.anuncios", hasSize(24))).andExpect(jsonPath("$.paginas", is(2))).andExpect(jsonPath("$.anuncios[0].titulo", is("Som 29")));
        manda(get("/api/anuncios").param("categoria", "" + categoria).param("pagina", "1"), null, null).andExpect(jsonPath("$.anuncios", hasSize(6)));
        manda(delete("/api/categorias/" + categoria), admin, null).andExpect(status().isConflict());
        manda(post("/api/categorias"), admin, "{\"nome\":\" MUSICA \"}").andExpect(status().isConflict()).andExpect(jsonPath("$.campos.nome", notNullValue()));
    }

    @Test
    void soAdministradorMexeEmCategoria() throws Exception {
        String prestador = novoPrestador();
        for (String token : new String[]{null, prestador}) {
            int esperado = token == null ? 401 : 403;
            manda(post("/api/categorias"), token, "{\"nome\":\"X\"}").andExpect(status().is(esperado));
            manda(put("/api/categorias/1"), token, "{\"nome\":\"X\"}").andExpect(status().is(esperado));
            manda(delete("/api/categorias/1"), token, null).andExpect(status().is(esperado));
        }
    }

    @Test
    void cadaUmSoMexeNoQueESeu() throws Exception {
        String dono = novoPrestador(), outro = novoPrestador();
        long id = criarAnuncio(dono, "Meu anúncio", "Descrição");
        Integer foto = le(enviaFoto(id, dono, imagem("png")).andExpect(status().isCreated()), "$.id");
        mensagem(id, "10.0.0.1").andExpect(status().isNoContent());
        Integer recado = le(manda(get("/api/eu/mensagens"), dono, null), "$[0].id");

        manda(put("/api/anuncios/" + id), outro, anuncio("Roubado", "x")).andExpect(status().isForbidden());
        manda(delete("/api/anuncios/" + id), outro, null).andExpect(status().isForbidden());
        enviaFoto(id, outro, imagem("png")).andExpect(status().isForbidden());
        manda(delete("/api/fotos/" + foto), outro, null).andExpect(status().isForbidden());
        manda(put("/api/mensagens/" + recado), outro, "{\"lida\":true}").andExpect(status().isForbidden());
        manda(delete("/api/mensagens/" + recado), outro, null).andExpect(status().isForbidden());
        manda(get("/api/eu/mensagens"), outro, null).andExpect(jsonPath("$", hasSize(0)));
        manda(get("/api/eu/mensagens"), null, null).andExpect(status().isUnauthorized());
        manda(delete("/api/anuncios/" + id), null, null).andExpect(status().isUnauthorized());

        manda(put("/api/mensagens/" + recado), dono, "{\"lida\":true}").andExpect(status().isNoContent());
        manda(get("/api/eu/mensagens"), dono, null).andExpect(jsonPath("$[0].lida", is(true)));
        manda(delete("/api/mensagens/" + recado), dono, null).andExpect(status().isNoContent());
    }

    @Test
    void administradorApagaAnuncioMasNaoCria() throws Exception {
        String admin = entrar("admin", "admin123");
        long id = criarAnuncio(novoPrestador(), "Indesejado", "x");
        mensagem(id, "10.0.0.2").andExpect(status().isNoContent());
        manda(post("/api/anuncios"), admin, anuncio("A", "b")).andExpect(status().isForbidden());
        manda(delete("/api/anuncios/" + id), admin, null).andExpect(status().isNoContent());
        manda(get("/api/anuncios/" + id), null, null).andExpect(status().isNotFound());
    }

    @Test
    void fotosTemLimiteEOArquivoSomeJunto() throws Exception {
        String token = novoPrestador();
        long id = criarAnuncio(token, "Com foto", "x");
        long antes = arquivos();
        Integer primeira = le(enviaFoto(id, token, imagem("jpg")).andExpect(status().isCreated()), "$.id");
        enviaFoto(id, token, "<script>alert(1)</script>".getBytes()).andExpect(status().isBadRequest());
        enviaFoto(id, token, imagem("gif")).andExpect(status().isBadRequest());
        enviaFoto(id, token, new byte[0]).andExpect(status().isBadRequest());
        enviaFoto(id, token, imagem("png")).andExpect(status().isCreated());
        enviaFoto(id, token, imagem("png")).andExpect(status().isCreated());
        enviaFoto(id, token, imagem("png")).andExpect(status().isConflict());
        assertEquals(antes + 3, arquivos());
        manda(get("/api/fotos/" + primeira), null, null).andExpect(status().isOk()).andExpect(header().string("Content-Type", "image/jpeg"));
        manda(delete("/api/fotos/" + primeira), token, null).andExpect(status().isNoContent());
        assertEquals(antes + 2, arquivos());
        manda(get("/api/fotos/" + primeira), null, null).andExpect(status().isNotFound());
        manda(delete("/api/anuncios/" + id), token, null).andExpect(status().isNoContent());
        assertEquals(antes, arquivos());
    }

    @Test
    void mostraOErroDeCadaCampo() throws Exception {
        manda(post("/api/prestadores"), null, "{\"login\":\"A B\",\"senha\":\"1\",\"dados\":{\"nome\":\"\",\"email\":\"x\",\"telefone\":\"1\"}}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.keys()", containsInAnyOrder("login", "senha", "nome", "email", "telefone")));
        String token = novoPrestador();
        manda(post("/api/anuncios"), token, "{}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.keys()", containsInAnyOrder("titulo", "descricao", "dias", "inicio", "fim", "categorias")));
        manda(post("/api/anuncios"), token, anuncio("a", "b").replace("[1]", "[1,99999]")).andExpect(jsonPath("$.campos.categorias", notNullValue()));
        manda(post("/api/anuncios"), token, anuncio("a", "b").replace("SEX", "XXX")).andExpect(status().isBadRequest());
        manda(post("/api/anuncios"), token, "{").andExpect(status().isBadRequest());
        manda(post("/api/anuncios/999999/mensagens"), null, MENSAGEM).andExpect(status().isNotFound());
        manda(get("/api/anuncios/abc"), null, null).andExpect(status().isBadRequest());
    }

    @Test
    void ninguemViraAdministradorPeloCadastro() throws Exception {
        String corpo = cadastro("esperto", "Esperto").replace("{\"login\"", "{\"papel\":\"ADMIN\",\"login\"");
        ResultActions resposta = manda(post("/api/prestadores"), null, corpo).andExpect(status().isCreated());
        assertEquals("PRESTADOR", le(resposta, "$.papel"));
        manda(post("/api/prestadores"), null, cadastro("esperto", "Outro")).andExpect(status().isConflict()).andExpect(jsonPath("$.campos.login", notNullValue()));
    }

    @Test
    void bloqueiaDepoisDeMuitasSenhasErradas() throws Exception {
        novoPrestador();
        String login = "pessoa" + (numero - 1);
        String errada = "{\"login\":\"%s\",\"senha\":\"errada\"}".formatted(login);
        for (int i = 0; i < 8; i++)
            manda(post("/api/entrar"), null, errada).andExpect(status().isUnauthorized());
        manda(post("/api/entrar"), null, errada.replace("errada", "senha-boa")).andExpect(status().isTooManyRequests());
        entrar("maria", "maria123");
    }

    @Test
    void limitaMensagensDoMesmoEndereco() throws Exception {
        long id = criarAnuncio(novoPrestador(), "Muito procurado", "x");
        for (int i = 0; i < 10; i++)
            mensagem(id, "10.0.0.9").andExpect(status().isNoContent());
        mensagem(id, "10.0.0.9").andExpect(status().isTooManyRequests());
        mensagem(id, "10.0.0.10").andExpect(status().isNoContent());
        manda(get("/api/anuncios/" + id), null, null).andExpect(jsonPath("$.interessados", is(11)));
    }

    @Test
    void tokenAlteradoNaoEntra() throws Exception {
        String token = novoPrestador();
        String[] partes = token.split("\\.");
        String dados = new String(Base64.getUrlDecoder().decode(partes[1])).replace("PRESTADOR", "ADMIN");
        String falso = partes[0] + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(dados.getBytes()) + "." + partes[2];
        manda(delete("/api/categorias/1"), falso, null).andExpect(status().isUnauthorized());
        String semAssinatura = Base64.getUrlEncoder().withoutPadding().encodeToString("{\"alg\":\"none\"}".getBytes()) + "." + falso.split("\\.")[1] + ".";
        manda(delete("/api/categorias/1"), semAssinatura, null).andExpect(status().isUnauthorized());
    }
}
