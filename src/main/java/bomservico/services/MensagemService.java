package bomservico.services;

import bomservico.dto.Pedidos;
import bomservico.dto.Respostas.DadosMensagem;
import bomservico.entities.Anuncio;
import bomservico.entities.Mensagem;
import bomservico.repositories.AnuncioRepository;
import bomservico.repositories.MensagemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.util.List;

@Service
public class MensagemService {
    private final MensagemRepository mensagens;
    private final AnuncioRepository anuncios;
    private final Limitador envios = new Limitador(10, Duration.ofMinutes(10), Clock.systemUTC());

    public MensagemService(MensagemRepository mensagens, AnuncioRepository anuncios) {
        this.mensagens = mensagens;
        this.anuncios = anuncios;
    }

    @Transactional
    public void enviar(Long anuncioId, Pedidos.NovaMensagem pedido, String endereco) {
        if (envios.estourou(endereco))
            throw Erro.muitasTentativas();
        Anuncio anuncio = anuncios.findById(anuncioId).orElseThrow(() -> Erro.naoEncontrado("Anúncio não encontrado"));
        String email = pedido.email() == null || pedido.email().isBlank() ? null : pedido.email().strip();
        mensagens.save(new Mensagem(anuncio, pedido.nome().strip(), pedido.telefone().strip(), email, pedido.texto().strip()));
        envios.contar(endereco);
    }

    @Transactional(readOnly = true)
    public List<DadosMensagem> doPrestador(String login) {
        return mensagens.findByAnuncioUsuarioLoginOrderByIdDesc(login).stream().map(DadosMensagem::de).toList();
    }

    @Transactional
    public void marcar(Long id, String login, boolean lida) {
        minha(id, login).setLida(lida);
    }

    @Transactional
    public void apagar(Long id, String login) {
        mensagens.delete(minha(id, login));
    }

    private Mensagem minha(Long id, String login) {
        Mensagem mensagem = mensagens.findById(id).orElseThrow(() -> Erro.naoEncontrado("Mensagem não encontrada"));
        if (!mensagem.getAnuncio().getUsuario().getLogin().equals(login))
            throw Erro.proibido();
        return mensagem;
    }
}
