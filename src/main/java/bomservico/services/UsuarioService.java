package bomservico.services;

import bomservico.config.Configuracao;
import bomservico.dto.Pedidos;
import bomservico.dto.Respostas;
import bomservico.entities.Anuncio;
import bomservico.entities.Papel;
import bomservico.entities.Usuario;
import bomservico.repositories.AnuncioRepository;
import bomservico.repositories.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final AnuncioRepository anuncios;
    private final PasswordEncoder senhas;
    private final JwtEncoder jwt;
    private final Duration validade;
    private final Limitador errosDeSenha = new Limitador(8, Duration.ofMinutes(10), Clock.systemUTC());
    private final String senhaFalsa;

    public UsuarioService(UsuarioRepository usuarios, AnuncioRepository anuncios, PasswordEncoder senhas,
                          JwtEncoder jwt, Configuracao configuracao) {
        this.usuarios = usuarios;
        this.anuncios = anuncios;
        this.senhas = senhas;
        this.jwt = jwt;
        this.validade = Duration.ofHours(configuracao.jwtHoras());
        this.senhaFalsa = senhas.encode("ninguem usa esta senha");
    }

    public Respostas.Entrada entrar(Pedidos.Login pedido) {
        String login = pedido.login().strip().toLowerCase();
        if (errosDeSenha.estourou(login))
            throw Erro.muitasTentativas();
        Usuario usuario = usuarios.findById(login).orElse(null);
        // confere uma senha mesmo sem usuario, para o tempo de resposta nao contar quais logins existem
        boolean certa = senhas.matches(pedido.senha(), usuario == null ? senhaFalsa : usuario.getSenha());
        if (usuario == null || !certa) {
            errosDeSenha.contar(login);
            throw Erro.naoEntrou();
        }
        errosDeSenha.zerar(login);
        return entrada(usuario);
    }

    @Transactional
    public Respostas.Entrada cadastrar(Pedidos.Cadastro pedido) {
        if (usuarios.existsById(pedido.login()))
            throw Erro.conflito("login", "Esse login já está em uso");
        return entrada(criar(pedido.login(), pedido.senha(), Papel.PRESTADOR, pedido.dados()));
    }

    @Transactional
    public Usuario criar(String login, String senha, Papel papel, Pedidos.Dados dados) {
        Usuario usuario = new Usuario(login, senhas.encode(senha), papel);
        preencher(usuario, dados);
        return usuarios.save(usuario);
    }

    @Transactional(readOnly = true)
    public Usuario buscar(String login) {
        return usuarios.findById(login).orElseThrow(() -> Erro.naoEncontrado("Usuário não encontrado"));
    }

    @Transactional
    public Usuario alterar(String login, Pedidos.Dados dados) {
        Usuario usuario = buscar(login);
        preencher(usuario, dados);
        anuncios.findByUsuarioLoginOrderByIdDesc(login).forEach(Anuncio::atualizaBusca);
        return usuario;
    }

    private void preencher(Usuario usuario, Pedidos.Dados dados) {
        String bairro = dados.bairro() == null || dados.bairro().isBlank() ? null : dados.bairro().strip();
        usuario.setDados(dados.nome().strip(), dados.email().strip(), dados.telefone().strip(), bairro);
    }

    private Respostas.Entrada entrada(Usuario usuario) {
        Instant agora = Instant.now();
        JwtClaimsSet dados = JwtClaimsSet.builder()
                .subject(usuario.getLogin())
                .claim("papel", usuario.getPapel().name())
                .issuedAt(agora)
                .expiresAt(agora.plus(validade))
                .build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwt.encode(JwtEncoderParameters.from(cabecalho, dados)).getTokenValue();
        return new Respostas.Entrada(token, usuario.getLogin(), usuario.getNome(), usuario.getPapel());
    }
}
