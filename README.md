# BomServiço

Classificados de serviços do bairro. Quem precisa procura e manda uma mensagem, quem faz cadastra o anúncio e recebe os contatos no painel.

Cada anúncio é um cartaz de poste com tirinhas para arrancar. As tirinhas que faltam são as pessoas que já escreveram para aquele prestador.

![Página inicial](imagens/inicio.png)

![Anúncio aberto](imagens/anuncio.png)

## Rodar

Precisa só do Java 21:

```
./mvnw spring-boot:run
```

Abra `http://localhost:8080`. O banco fica num arquivo em `dados/` e já vem com anúncios de exemplo. Na tela de entrar há botões para testar como prestador e como administrador.

Com PostgreSQL, pelo Docker:

```
docker compose up --build
```

Os testes rodam com `./mvnw test`.

## O que tem

- **Visitante:** pesquisa sem depender de acento, filtro por categoria e envio de mensagem ao prestador.
- **Prestador:** cadastro, anúncios com até três fotos, mensagens recebidas e dados pessoais.
- **Administrador:** categorias e remoção de qualquer anúncio.

O telefone e o e-mail do prestador nunca saem na parte pública. Cada pessoa só altera o que é dela, e isso é conferido no servidor.

## Como foi feito

- **Servidor:** Spring Boot 4, Spring Security com JWT, Spring Data JPA e Flyway.
- **Páginas:** HTML, CSS e JavaScript em módulos, sem framework e sem etapa de build. Ficam em `src/main/resources/static`.
- **Banco:** H2 em arquivo ou PostgreSQL, com o mesmo esquema.

## Configuração

| Variável | Para que serve |
|---|---|
| `PORT` | porta do site (8080) |
| `BANCO_URL`, `BANCO_USUARIO`, `BANCO_SENHA` | conexão com o PostgreSQL |
| `JWT_SEGREDO` | chave que assina o login, com 32 caracteres ou mais. Sem ela, todos precisam entrar de novo quando o sistema reinicia |
| `DEMO` | `false` para começar sem os dados de exemplo |
| `ADMIN_SENHA` | senha do primeiro administrador quando `DEMO=false` |
| `PASTA_FOTOS` | onde ficam as fotos |

Começou como trabalho da faculdade e foi refeito do zero.
