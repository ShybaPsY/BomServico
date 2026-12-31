package bomservico.services;

import bomservico.dto.Pedidos;
import bomservico.dto.Respostas.DadosAnuncio;
import bomservico.dto.Respostas.Pagina;
import bomservico.entities.*;
import bomservico.repositories.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnuncioService {
    public static final int POR_PAGINA = 24;
    public static final int MAXIMO_DE_FOTOS = 3;

    private final AnuncioRepository anuncios;
    private final CategoriaRepository categorias;
    private final FotoRepository fotos;
    private final MensagemRepository mensagens;
    private final UsuarioRepository usuarios;
    private final FotoService arquivos;

    public AnuncioService(AnuncioRepository anuncios, CategoriaRepository categorias, FotoRepository fotos,
                          MensagemRepository mensagens, UsuarioRepository usuarios, FotoService arquivos) {
        this.anuncios = anuncios;
        this.categorias = categorias;
        this.fotos = fotos;
        this.mensagens = mensagens;
        this.usuarios = usuarios;
        this.arquivos = arquivos;
    }

    @Transactional(readOnly = true)
    public Pagina pesquisar(String busca, Long categoria, int pagina) {
        List<Specification<Anuncio>> filtros = new ArrayList<>();
        Arrays.stream(Texto.simplificar(busca).split(" ")).filter(p -> !p.isEmpty()).limit(8)
                .forEach(palavra -> filtros.add(AnuncioRepository.comPalavra(palavra)));
        if (categoria != null)
            filtros.add(AnuncioRepository.daCategoria(categoria));
        Page<Anuncio> achados = anuncios.findAll(Specification.allOf(filtros),
                PageRequest.of(Math.max(pagina, 0), POR_PAGINA, Sort.by("id").descending()));
        return new Pagina(comInteressados(achados.getContent()), achados.getNumber(), achados.getTotalPages(),
                achados.getTotalElements());
    }

    @Transactional(readOnly = true)
    public DadosAnuncio ver(Long id) {
        return comInteressados(List.of(buscar(id))).getFirst();
    }

    @Transactional(readOnly = true)
    public List<DadosAnuncio> doPrestador(String login) {
        return comInteressados(anuncios.findByUsuarioLoginOrderByIdDesc(login));
    }

    @Transactional
    public DadosAnuncio criar(String login, Pedidos.DadosAnuncio pedido) {
        Usuario usuario = usuarios.findById(login).orElseThrow(() -> Erro.naoEncontrado("Usuário não encontrado"));
        Anuncio anuncio = new Anuncio(usuario);
        preencher(anuncio, pedido);
        return DadosAnuncio.de(anuncios.save(anuncio), 0);
    }

    @Transactional
    public DadosAnuncio alterar(Long id, String login, Pedidos.DadosAnuncio pedido) {
        Anuncio anuncio = meu(id, login);
        preencher(anuncio, pedido);
        return comInteressados(List.of(anuncio)).getFirst();
    }

    /** O dono apaga o proprio anuncio e o administrador apaga qualquer um. */
    @Transactional
    public void apagar(Long id, String login, boolean admin) {
        Anuncio anuncio = admin ? buscar(id) : meu(id, login);
        arquivos.apagarDepois(anuncio.getFotos().stream().map(Foto::getArquivo).toList());
        anuncios.delete(anuncio);
    }

    @Transactional
    public Long incluirFoto(Long id, String login, byte[] dados) {
        Anuncio anuncio = meu(id, login);
        if (anuncio.getFotos().size() >= MAXIMO_DE_FOTOS)
            throw Erro.conflito("foto", "O anúncio já tem " + MAXIMO_DE_FOTOS + " fotos");
        return fotos.save(new Foto(anuncio, arquivos.guardar(dados))).getId();
    }

    @Transactional
    public void apagarFoto(Long id, String login) {
        Foto foto = fotos.findById(id).orElseThrow(() -> Erro.naoEncontrado("Foto não encontrada"));
        Anuncio anuncio = meu(foto.getAnuncio().getId(), login);
        arquivos.apagarDepois(List.of(foto.getArquivo()));
        anuncio.getFotos().remove(foto);
    }

    @Transactional(readOnly = true)
    public String arquivoDaFoto(Long id) {
        return fotos.findById(id).map(Foto::getArquivo).orElseThrow(() -> Erro.naoEncontrado("Foto não encontrada"));
    }

    private void preencher(Anuncio anuncio, Pedidos.DadosAnuncio pedido) {
        if (pedido.inicio().equals(pedido.fim()))
            throw Erro.invalido("fim", "O fim precisa ser diferente do início");
        List<Categoria> escolhidas = categorias.findAllById(pedido.categorias());
        if (escolhidas.size() != pedido.categorias().size())
            throw Erro.invalido("categorias", "Uma das categorias não existe mais");
        anuncio.setDados(pedido.titulo().strip(), pedido.descricao().strip(), pedido.dias(), pedido.inicio(), pedido.fim());
        anuncio.getCategorias().clear();
        anuncio.getCategorias().addAll(escolhidas);
    }

    private Anuncio buscar(Long id) {
        return anuncios.findById(id).orElseThrow(() -> Erro.naoEncontrado("Anúncio não encontrado"));
    }

    private Anuncio meu(Long id, String login) {
        Anuncio anuncio = buscar(id);
        if (!anuncio.getUsuario().getLogin().equals(login))
            throw Erro.proibido();
        return anuncio;
    }

    private List<DadosAnuncio> comInteressados(List<Anuncio> lista) {
        if (lista.isEmpty())
            return List.of();
        Map<Long, Long> totais = mensagens.contarPorAnuncio(lista.stream().map(Anuncio::getId).toList()).stream()
                .collect(Collectors.toMap(MensagemRepository.Total::anuncio, MensagemRepository.Total::total));
        return lista.stream().map(a -> DadosAnuncio.de(a, totais.getOrDefault(a.getId(), 0L))).toList();
    }
}
