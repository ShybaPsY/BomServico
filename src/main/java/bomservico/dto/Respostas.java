package bomservico.dto;

import bomservico.entities.*;

import java.time.LocalDateTime;
import java.util.List;

/** O que vai para o navegador. Nunca leva senha, e o contato do prestador so vai para ele mesmo. */
public interface Respostas {
    record Entrada(String token, String login, String nome, Papel papel) {
    }

    record DadosUsuario(String login, String nome, String email, String telefone, String bairro, Papel papel) {
        public static DadosUsuario de(Usuario u) {
            return new DadosUsuario(u.getLogin(), u.getNome(), u.getEmail(), u.getTelefone(), u.getBairro(), u.getPapel());
        }
    }

    record DadosCategoria(Long id, String nome) {
        public static DadosCategoria de(Categoria c) {
            return new DadosCategoria(c.getId(), c.getNome());
        }
    }

    record DadosAnuncio(Long id, String titulo, String descricao, List<Dia> dias, String inicio, String fim,
                        String prestador, String bairro, List<DadosCategoria> categorias, List<Long> fotos,
                        long interessados, LocalDateTime criadoEm) {
        public static DadosAnuncio de(Anuncio a, long interessados) {
            return new DadosAnuncio(a.getId(), a.getTitulo(), a.getDescricao(), a.getDias(), a.getInicio(), a.getFim(),
                    a.getUsuario().getNome(), a.getUsuario().getBairro(),
                    a.getCategorias().stream().map(DadosCategoria::de).toList(),
                    a.getFotos().stream().map(Foto::getId).toList(), interessados, a.getCriadoEm());
        }
    }

    record Pagina(List<DadosAnuncio> anuncios, int pagina, int paginas, long total) {
    }

    record DadosMensagem(Long id, Long anuncioId, String anuncio, String nome, String telefone, String email,
                         String texto, boolean lida, LocalDateTime criadaEm) {
        public static DadosMensagem de(Mensagem m) {
            return new DadosMensagem(m.getId(), m.getAnuncio().getId(), m.getAnuncio().getTitulo(), m.getNome(),
                    m.getTelefone(), m.getEmail(), m.getTexto(), m.isLida(), m.getCriadaEm());
        }
    }
}
