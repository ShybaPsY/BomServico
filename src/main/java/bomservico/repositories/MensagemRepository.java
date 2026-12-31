package bomservico.repositories;

import bomservico.entities.Mensagem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {
    record Total(Long anuncio, Long total) {
    }

    @EntityGraph(attributePaths = "anuncio")
    List<Mensagem> findByAnuncioUsuarioLoginOrderByIdDesc(String login);

    @Query("select new bomservico.repositories.MensagemRepository$Total(m.anuncio.id, count(m)) "
            + "from Mensagem m where m.anuncio.id in :anuncios group by m.anuncio.id")
    List<Total> contarPorAnuncio(Collection<Long> anuncios);
}
