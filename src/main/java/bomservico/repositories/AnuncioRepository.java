package bomservico.repositories;

import bomservico.entities.Anuncio;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface AnuncioRepository extends JpaRepository<Anuncio, Long>, JpaSpecificationExecutor<Anuncio> {
    List<Anuncio> findByUsuarioLoginOrderByIdDesc(String login);

    boolean existsByCategoriasId(Long categoria);

    /** A palavra pode estar no anuncio, no nome do prestador, no bairro ou no nome de uma categoria. */
    static Specification<Anuncio> comPalavra(String palavra) {
        String trecho = "%" + palavra.replaceAll("([\\\\%_])", "\\\\$1") + "%";
        return (anuncio, consulta, cb) -> {
            var sub = consulta.subquery(Long.class);
            var outro = sub.from(Anuncio.class);
            sub.select(outro.get("id")).where(cb.like(outro.join("categorias").get("busca"), trecho, '\\'));
            return cb.or(cb.like(anuncio.get("busca"), trecho, '\\'), anuncio.get("id").in(sub));
        };
    }

    static Specification<Anuncio> daCategoria(Long categoria) {
        return (anuncio, consulta, cb) -> cb.equal(anuncio.join("categorias").get("id"), categoria);
    }
}
