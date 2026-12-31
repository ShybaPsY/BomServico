package bomservico.dto;

import bomservico.entities.Dia;
import jakarta.validation.constraints.*;

import java.util.Set;

/** O que chega do navegador. */
public interface Pedidos {
    String TELEFONE = "\\(?\\d{2}\\)? ?\\d{4,5}-?\\d{4}";
    String HORA = "([01]\\d|2[0-3]):[0-5]\\d";

    record Login(@NotBlank(message = "Informe o login") String login,
                 @NotBlank(message = "Informe a senha") String senha) {
    }

    record Dados(@NotBlank(message = "Informe o nome") @Size(max = 60, message = "Use até 60 letras") String nome,
                 @NotBlank(message = "Informe o e-mail") @Email(message = "E-mail inválido") @Size(max = 120, message = "E-mail muito longo") String email,
                 @NotNull(message = "Informe o telefone") @Pattern(regexp = TELEFONE, message = "Telefone com DDD, como (18) 99999-0000") String telefone,
                 @Size(max = 60, message = "Use até 60 letras") String bairro) {
    }

    record Cadastro(@NotNull(message = "Informe o login") @Pattern(regexp = "[a-z0-9._-]{3,30}", message = "De 3 a 30 letras minúsculas, números, ponto ou hífen") String login,
                    @NotNull(message = "Informe a senha") @Size(min = 8, max = 72, message = "A senha precisa ter de 8 a 72 caracteres") String senha,
                    @NotNull(message = "Preencha seus dados") @jakarta.validation.Valid Dados dados) {
    }

    record DadosAnuncio(@NotBlank(message = "Dê um título ao anúncio") @Size(max = 60, message = "Use até 60 letras") String titulo,
                        @NotBlank(message = "Conte o que você faz") @Size(max = 1000, message = "Use até 1000 letras") String descricao,
                        @NotEmpty(message = "Marque pelo menos um dia") Set<@NotNull Dia> dias,
                        @NotNull(message = "Informe o início") @Pattern(regexp = HORA, message = "Horário inválido") String inicio,
                        @NotNull(message = "Informe o fim") @Pattern(regexp = HORA, message = "Horário inválido") String fim,
                        @NotEmpty(message = "Escolha pelo menos uma categoria") @Size(max = 3, message = "Escolha até 3 categorias") Set<@NotNull Long> categorias) {
    }

    record DadosCategoria(@NotBlank(message = "Informe o nome") @Size(max = 30, message = "Use até 30 letras") String nome) {
    }

    record NovaMensagem(@NotBlank(message = "Informe seu nome") @Size(max = 60, message = "Use até 60 letras") String nome,
                        @NotNull(message = "Informe o telefone") @Pattern(regexp = TELEFONE, message = "Telefone com DDD, como (18) 99999-0000") String telefone,
                        @Email(message = "E-mail inválido") @Size(max = 120, message = "E-mail muito longo") String email,
                        @NotBlank(message = "Escreva a mensagem") @Size(max = 1000, message = "Use até 1000 letras") String texto) {
    }

    record Leitura(boolean lida) {
    }
}
