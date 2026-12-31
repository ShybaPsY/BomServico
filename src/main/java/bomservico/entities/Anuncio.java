package bomservico.entities;

import bomservico.services.Texto;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "anuncio")
public class Anuncio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "anu_id")
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usu_login")
    private Usuario usuario;
    @Column(name = "anu_titulo")
    private String titulo;
    @Column(name = "anu_descricao")
    private String descricao;
    @Column(name = "anu_dias")
    private String dias;
    @Column(name = "anu_inicio")
    private String inicio;
    @Column(name = "anu_fim")
    private String fim;
    @Column(name = "anu_busca")
    private String busca;
    @Column(name = "anu_criado_em")
    private LocalDateTime criadoEm;
    @ManyToMany
    @JoinTable(name = "anu_cat", joinColumns = @JoinColumn(name = "anu_id"), inverseJoinColumns = @JoinColumn(name = "cat_id"))
    @OrderBy("nome")
    private Set<Categoria> categorias = new LinkedHashSet<>();
    @OneToMany(mappedBy = "anuncio", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<Foto> fotos = new ArrayList<>();

    protected Anuncio() {
    }

    public Anuncio(Usuario usuario) {
        this.usuario = usuario;
        this.criadoEm = LocalDateTime.now();
    }

    public void setDados(String titulo, String descricao, Collection<Dia> dias, String inicio, String fim) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.dias = String.join(",", new TreeSet<>(dias).stream().map(Dia::name).toList());
        this.inicio = inicio;
        this.fim = fim;
        atualizaBusca();
    }

    /** Texto sem acento usado na pesquisa. Precisa ser refeito quando o prestador muda de nome ou bairro. */
    public void atualizaBusca() {
        String bairro = usuario.getBairro() == null ? "" : usuario.getBairro();
        busca = Texto.simplificar(String.join(" ", titulo, descricao, usuario.getNome(), bairro));
    }

    public List<Dia> getDias() {
        return Arrays.stream(dias.split(",")).map(Dia::valueOf).toList();
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public String getInicio() { return inicio; }
    public String getFim() { return fim; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public Set<Categoria> getCategorias() { return categorias; }
    public List<Foto> getFotos() { return fotos; }
}
