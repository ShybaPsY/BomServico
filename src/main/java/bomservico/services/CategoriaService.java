package bomservico.services;

import bomservico.entities.Categoria;
import bomservico.repositories.AnuncioRepository;
import bomservico.repositories.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {
    private final CategoriaRepository categorias;
    private final AnuncioRepository anuncios;

    public CategoriaService(CategoriaRepository categorias, AnuncioRepository anuncios) {
        this.categorias = categorias;
        this.anuncios = anuncios;
    }

    public List<Categoria> listar() {
        return categorias.findAllByOrderByNome();
    }

    @Transactional
    public Categoria criar(String nome) {
        conferirNome(nome, 0L);
        return categorias.save(new Categoria(nome.strip()));
    }

    @Transactional
    public Categoria alterar(Long id, String nome) {
        Categoria categoria = buscar(id);
        conferirNome(nome, id);
        categoria.setNome(nome.strip());
        return categoria;
    }

    @Transactional
    public void apagar(Long id) {
        Categoria categoria = buscar(id);
        if (anuncios.existsByCategoriasId(id))
            throw Erro.conflito(null, "Existem anúncios em " + categoria.getNome() + ". Mude a categoria deles antes");
        categorias.delete(categoria);
    }

    private Categoria buscar(Long id) {
        return categorias.findById(id).orElseThrow(() -> Erro.naoEncontrado("Categoria não encontrada"));
    }

    private void conferirNome(String nome, Long id) {
        if (categorias.existsByBuscaAndIdNot(Texto.simplificar(nome), id))
            throw Erro.conflito("nome", "Já existe uma categoria com esse nome");
    }
}
