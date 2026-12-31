package bomservico.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "mensagem")
public class Mensagem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "men_id")
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "anu_id")
    private Anuncio anuncio;
    @Column(name = "men_nome")
    private String nome;
    @Column(name = "men_telefone")
    private String telefone;
    @Column(name = "men_email")
    private String email;
    @Column(name = "men_texto")
    private String texto;
    @Column(name = "men_lida")
    private boolean lida;
    @Column(name = "men_criada_em")
    private LocalDateTime criadaEm;

    protected Mensagem() {
    }

    public Mensagem(Anuncio anuncio, String nome, String telefone, String email, String texto) {
        this.anuncio = anuncio;
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
        this.texto = texto;
        this.criadaEm = LocalDateTime.now();
    }

    public void setLida(boolean lida) { this.lida = lida; }

    public Long getId() { return id; }
    public Anuncio getAnuncio() { return anuncio; }
    public String getNome() { return nome; }
    public String getTelefone() { return telefone; }
    public String getEmail() { return email; }
    public String getTexto() { return texto; }
    public boolean isLida() { return lida; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
}
