package bomservico.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "foto")
public class Foto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fot_id")
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "anu_id")
    private Anuncio anuncio;
    @Column(name = "fot_arquivo")
    private String arquivo;

    protected Foto() {
    }

    public Foto(Anuncio anuncio, String arquivo) {
        this.anuncio = anuncio;
        this.arquivo = arquivo;
    }

    public Long getId() { return id; }
    public Anuncio getAnuncio() { return anuncio; }
    public String getArquivo() { return arquivo; }
}
