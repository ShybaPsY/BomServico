package bomservico.entities;

import bomservico.services.Texto;
import jakarta.persistence.*;

@Entity
@Table(name = "categoria")
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cat_id")
    private Long id;
    @Column(name = "cat_nome")
    private String nome;
    @Column(name = "cat_busca")
    private String busca;

    protected Categoria() {
    }

    public Categoria(String nome) {
        setNome(nome);
    }

    public void setNome(String nome) {
        this.nome = nome;
        this.busca = Texto.simplificar(nome);
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
}
