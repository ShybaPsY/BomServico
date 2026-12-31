package bomservico.services;

import bomservico.config.Configuracao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Iterator;
import java.util.UUID;

/** Guarda os arquivos das fotos. O banco so conhece o nome do arquivo. */
@Service
public class FotoService {
    private static final int LADO_MAXIMO = 8000;
    private final Path pasta;

    public FotoService(Configuracao configuracao) throws IOException {
        pasta = configuracao.pastaFotos().toAbsolutePath().normalize();
        Files.createDirectories(pasta);
    }

    public String guardar(byte[] dados) {
        String arquivo = UUID.randomUUID() + "." + tipoDaImagem(dados);
        try {
            Files.write(pasta.resolve(arquivo), dados);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return arquivo;
    }

    public Path caminho(String arquivo) {
        return pasta.resolve(arquivo);
    }

    /** Apaga os arquivos so depois que o banco confirmou, para um erro nao deixar anuncio sem foto. */
    public void apagarDepois(Collection<String> arquivos) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                for (String arquivo : arquivos)
                    try {
                        Files.deleteIfExists(caminho(arquivo));
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
            }
        });
    }

    /** Olha o conteudo, nao o nome do arquivo. */
    private String tipoDaImagem(byte[] dados) {
        try (ImageInputStream entrada = ImageIO.createImageInputStream(new ByteArrayInputStream(dados))) {
            Iterator<ImageReader> leitores = ImageIO.getImageReaders(entrada);
            if (leitores.hasNext()) {
                ImageReader leitor = leitores.next();
                try {
                    leitor.setInput(entrada);
                    String formato = leitor.getFormatName().toLowerCase();
                    boolean cabe = leitor.getWidth(0) <= LADO_MAXIMO && leitor.getHeight(0) <= LADO_MAXIMO;
                    if (cabe && formato.equals("png"))
                        return "png";
                    if (cabe && formato.equals("jpeg"))
                        return "jpg";
                } finally {
                    leitor.dispose();
                }
            }
        } catch (IOException e) {
            // arquivo quebrado: cai na mensagem de baixo
        }
        throw Erro.invalido("foto", "Envie uma foto em JPG ou PNG de até 5 MB");
    }
}
