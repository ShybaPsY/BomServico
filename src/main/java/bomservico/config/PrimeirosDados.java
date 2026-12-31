package bomservico.config;

import bomservico.dto.Pedidos;
import bomservico.entities.*;
import bomservico.repositories.*;
import bomservico.services.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/** Preenche o banco vazio. As pessoas do exemplo sao inventadas. */
@Component
public class PrimeirosDados implements ApplicationRunner {
    private static final Logger LOG = LoggerFactory.getLogger(PrimeirosDados.class);
    private static final Set<Dia> SEMANA = EnumSet.range(Dia.SEG, Dia.SEX);
    private static final Set<Dia> ATE_SABADO = EnumSet.range(Dia.SEG, Dia.SAB);
    private static final Set<Dia> FIM_DE_SEMANA = EnumSet.of(Dia.SEX, Dia.SAB, Dia.DOM);
    private static final Set<Dia> TODOS = EnumSet.allOf(Dia.class);

    private final Configuracao configuracao;
    private final UsuarioService usuarios;
    private final UsuarioRepository tabelaUsuarios;
    private final CategoriaRepository categorias;
    private final AnuncioRepository anuncios;
    private final MensagemRepository mensagens;
    private final Map<String, Categoria> porNome = new HashMap<>();
    private int telefone = 1;

    public PrimeirosDados(Configuracao configuracao, UsuarioService usuarios, UsuarioRepository tabelaUsuarios,
                          CategoriaRepository categorias, AnuncioRepository anuncios, MensagemRepository mensagens) {
        this.configuracao = configuracao;
        this.usuarios = usuarios;
        this.tabelaUsuarios = tabelaUsuarios;
        this.categorias = categorias;
        this.anuncios = anuncios;
        this.mensagens = mensagens;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (tabelaUsuarios.count() > 0)
            return;
        for (String nome : List.of("Aulas", "Beleza", "Comida", "Construção", "Elétrica", "Encanamento", "Fretes",
                "Informática", "Jardim", "Limpeza", "Animais", "Reparos"))
            porNome.put(nome, categorias.save(new Categoria(nome)));

        if (!configuracao.demo()) {
            if (configuracao.adminSenha().length() < 8)
                throw new IllegalStateException("Com DEMO=false, informe ADMIN_SENHA com 8 caracteres ou mais");
            pessoa("admin", configuracao.adminSenha(), Papel.ADMIN, "Administrador", null);
            return;
        }

        pessoa("admin", "admin123", Papel.ADMIN, "Administrador", null);
        Usuario maria = pessoa("maria", "maria123", Papel.PRESTADOR, "Maria Aparecida", "Vila Nova");
        Usuario beto = pessoa("beto", "beto1234", Papel.PRESTADOR, "Beto Ferreira", "Centro");
        Usuario joana = pessoa("joana", "joana123", Papel.PRESTADOR, "Joana Prado", "Jardim das Flores");
        Usuario ivo = pessoa("ivo", "ivo12345", Papel.PRESTADOR, "Ivo Santana", "Parque do Povo");
        Usuario cida = pessoa("cida", "cida1234", Papel.PRESTADOR, "Cida Moraes", "Vila Operária");

        anuncio(cida, "Passeio com cachorro", "Passeio de 40 minutos na praça, até três cachorros por vez. Mando foto e levo água. Também cuido em casa quando a família viaja.", TODOS, "07:00", "19:00", 2, "Animais");
        anuncio(ivo, "Frete pequeno e mudança", "Caminhonete com carroceria fechada. Mudança de quitinete, entrega de móvel comprado pela internet e retirada de entulho. Ajudo a carregar.", ATE_SABADO, "07:00", "18:00", 5, "Fretes");
        anuncio(joana, "Aula de matemática", "Do 6º ano ao ensino médio, na sua casa ou por vídeo. Começo pela prova que está chegando e depois organizo o que ficou para trás.", SEMANA, "14:00", "21:00", 3, "Aulas");
        anuncio(beto, "Troca de chuveiro e tomada", "Instalo chuveiro, tomada, ventilador de teto e luminária. Levo material se precisar e deixo o disjuntor conferido.", ATE_SABADO, "08:00", "18:00", 6, "Elétrica", "Reparos");
        anuncio(maria, "Marmita da semana", "Cinco marmitas congeladas por semana, com cardápio trocado toda segunda. Tem opção sem carne. Entrego no bairro.", SEMANA, "09:00", "15:00", 4, "Comida");
        anuncio(cida, "Faxina e passadoria", "Faxina completa ou só a parte pesada: cozinha, banheiro e vidro. Passo roupa por hora.", SEMANA, "08:00", "17:00", 1, "Limpeza");
        anuncio(beto, "Vazamento, sifão e descarga", "Descubro de onde vem o vazamento antes de quebrar a parede. Troco sifão, registro, torneira e reparo de descarga.", TODOS, "08:00", "20:00", 2, "Encanamento", "Reparos");
        anuncio(joana, "Formatação de notebook", "Limpeza, troca de pasta térmica, SSD e sistema novo, com seus arquivos guardados antes. Orçamento no mesmo dia.", ATE_SABADO, "10:00", "19:00", 0, "Informática");
        anuncio(ivo, "Corte de grama e poda", "Quintal, calçada e terreno. Levo a roçadeira e recolho tudo no fim.", ATE_SABADO, "07:00", "16:00", 0, "Jardim");
        anuncio(maria, "Bolo de festa por encomenda", "Massa de chocolate, cenoura ou baunilha, com recheio à escolha. Peça com três dias de antecedência.", FIM_DE_SEMANA, "09:00", "18:00", 3, "Comida");
        anuncio(cida, "Unha em casa", "Pé, mão e esmaltação em gel na sua casa. Material esterilizado.", FIM_DE_SEMANA, "10:00", "20:00", 1, "Beleza");
        anuncio(beto, "Pedreiro para obra pequena", "Muro, contrapiso, reboco e assentamento de piso. Passo o preço por metro antes de começar.", SEMANA, "07:00", "17:00", 2, "Construção");
        LOG.info("Banco vazio: cadastrei as pessoas e os anuncios de exemplo");
    }

    private Usuario pessoa(String login, String senha, Papel papel, String nome, String bairro) {
        return usuarios.criar(login, senha, papel, new Pedidos.Dados(nome, login + "@exemplo.com", proximoTelefone(), bairro));
    }

    private void anuncio(Usuario dono, String titulo, String descricao, Set<Dia> dias, String inicio, String fim,
                         int interessados, String... nomes) {
        Anuncio anuncio = new Anuncio(dono);
        anuncio.setDados(titulo, descricao, dias, inicio, fim);
        for (String nome : nomes)
            anuncio.getCategorias().add(porNome.get(nome));
        anuncios.save(anuncio);

        String[] quem = {"Renata", "Seu Osvaldo", "Luiz Paulo", "Dona Neide", "Carla", "Téo"};
        String[] texto = {"Oi! Você atende esta semana?", "Quanto fica e quando você pode vir?",
                "Vi seu anúncio. Pode me ligar?", "Bom dia, consegue sábado de manhã?",
                "Preciso para amanhã, dá tempo?", "Um vizinho indicou você. Me chama quando puder."};
        for (int i = 0; i < interessados; i++) {
            Mensagem mensagem = new Mensagem(anuncio, quem[i], proximoTelefone(), null, texto[i]);
            mensagem.setLida(i % 2 == 0);
            mensagens.save(mensagem);
        }
    }

    private String proximoTelefone() {
        return String.format("(18) 90000-%04d", telefone++);
    }
}
