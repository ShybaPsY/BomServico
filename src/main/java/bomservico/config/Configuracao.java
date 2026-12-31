package bomservico.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties("bomservico")
public record Configuracao(String jwtSegredo, int jwtHoras, Path pastaFotos, boolean demo, String adminSenha) {
}
