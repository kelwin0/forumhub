package com.alura.forumhub;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnabledIfEnvironmentVariable(named = "FORUMHUB_TEST_MYSQL_PORT", matches = "[0-9]{1,5}")
class ForumhubApiTest {
    private final HttpClient cliente = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
    private static final String CHAVE = UUID.randomUUID().toString();
    private static final String SENHA = UUID.randomUUID().toString();

    @LocalServerPort int porta;
    @Autowired JdbcTemplate jdbc;

    @DynamicPropertySource
    static void bancoDeTeste(DynamicPropertyRegistry props) {
        String porta = System.getenv("FORUMHUB_TEST_MYSQL_PORT");
        props.add("spring.datasource.url", () -> "jdbc:mysql://127.0.0.1:" + porta
                + "/forumhub_test?sslMode=DISABLED&allowPublicKeyRetrieval=true");
        props.add("spring.datasource.username", () -> "forumhub");
        props.add("spring.datasource.password", () -> System.getenv("FORUMHUB_TEST_MYSQL_PASSWORD"));
        props.add("api.security.token.secret", () -> CHAVE);
        props.add("server.address", () -> "127.0.0.1");
    }

    @Test
    void documentacaoMostraAsRotasEAutenticacao() throws Exception {
        String doc = enviar("GET", "/v3/api-docs", null, null, 200).body();
        assertTrue(doc.contains("\"/topicos/{id}\""));
        assertTrue(doc.contains("\"/usuarios\""));
        assertTrue(doc.contains("\"bearer\""));
        enviar("GET", "/swagger-ui/index.html", null, null, 200);
    }

    @Test
    void exigeAutenticacaoERecusaContaDeExemplo() throws Exception {
        enviar("GET", "/topicos", null, null, 401);
        enviar("GET", "/topicos", "invalido", null, 401);
        enviar("POST", "/login", null, login("aluno@alura.com.br", "123456"), 401);
        enviar("POST", "/login", null, login("naoexiste@example.org", SENHA), 401);
        enviar("POST", "/login", null, "{}", 400);
    }

    @Test
    void validaCadastroProtegeSenhaETrataContaRemovida() throws Exception {
        String email = emailAleatorio();
        enviar("POST", "/usuarios", null, cadastro("email", "curta"), 400);
        enviar("POST", "/usuarios", null, cadastro(email, "á".repeat(40)), 400);
        var resposta = enviar("POST", "/usuarios", null, cadastro(email, SENHA), 201);
        assertFalse(resposta.body().contains("senha"));
        String hash = jdbc.queryForObject("SELECT senha FROM usuarios WHERE email = ?", String.class, email);
        assertNotEquals(SENHA, hash);
        enviar("POST", "/usuarios", null, cadastro(email, SENHA), 409);
        enviar("POST", "/login", null, login(email, "invalida"), 401);
        var token = entrar(email);
        jdbc.update("DELETE FROM usuarios WHERE email = ?", email);
        enviar("GET", "/topicos", token, null, 401);
    }

    @Test
    void cicloCompletoComDoisUsuarios() throws Exception {
        String autor = novoUsuario();
        String leitor = novoUsuario();
        String titulo = "Pergunta " + UUID.randomUUID();
        var resposta = enviar("POST", "/topicos", autor, topico(titulo), 201);
        String caminho = "/topicos/" + JsonPath.read(resposta.body(), "$.id");
        assertTrue(resposta.headers().firstValue("Location").orElseThrow().endsWith(caminho));
        assertEquals("Ana", JsonPath.read(resposta.body(), "$.autor"));
        assertEquals("ABERTO", JsonPath.read(resposta.body(), "$.status"));

        String pagina = enviar("GET", "/topicos?page=0&size=3&sort=id,desc", leitor, null, 200).body();
        assertEquals(3, (int) JsonPath.read(pagina, "$.size"));
        assertEquals(titulo, JsonPath.read(pagina, "$.content[0].titulo"));
        enviar("GET", caminho, leitor, null, 200);
        String alteracao = "{\"status\":\"FECHADO\"}";
        enviar("PUT", caminho, leitor, alteracao, 403);
        enviar("DELETE", caminho, leitor, null, 403);
        enviar("PUT", caminho, autor, alteracao, 200);
        String atualizado = enviar("GET", caminho, leitor, null, 200).body();
        assertEquals("FECHADO", JsonPath.read(atualizado, "$.status"));
        assertEquals(titulo, JsonPath.read(atualizado, "$.titulo"));
        enviar("DELETE", caminho, autor, null, 204);
        enviar("GET", caminho, autor, null, 404);
    }

    @Test
    void validaEntradasNoCadastroENaEdicao() throws Exception {
        String token = novoUsuario();
        enviar("GET", "/topicos?sort=inexistente", token, null, 400);
        enviar("GET", "/topicos/xyz", token, null, 400);
        enviar("POST", "/topicos", token, topico("  "), 400);
        enviar("POST", "/topicos", token, topico("x".repeat(201)), 400);
        String dados = topico(UUID.randomUUID().toString());
        String indevido = dados.replace("}", ",\"emailAutor\":\"outro@example.org\"}");
        enviar("POST", "/topicos", token, indevido, 400);
        String caminho = criar(token, dados);
        for (String corpo : new String[]{"{}", "{\"curso\":\" \"}", "{\"titulo\":\"\"}",
                "{\"mensagem\":\" \"}", "{\"status\":\"DESCONHECIDO\"}", "{"}) {
            enviar("PUT", caminho, token, corpo, 400);
        }
        enviar("DELETE", caminho, token, null, 204);
    }

    @Test
    void duplicidadeRetornaConflitoEPreservaDadosAnteriores() throws Exception {
        String token = novoUsuario();
        String titulo = "Dúvida " + UUID.randomUUID();
        String original = criar(token, topico(titulo));
        enviar("POST", "/topicos", token, topico("  " + titulo + " "), 409);
        String segundo = criar(token, topico(titulo + " 2"));
        enviar("PUT", segundo, token, topico(titulo), 409);
        String corpo = enviar("GET", segundo, token, null, 200).body();
        assertEquals(titulo + " 2", JsonPath.read(corpo, "$.titulo"));
        enviar("DELETE", original, token, null, 204);
        enviar("DELETE", segundo, token, null, 204);
    }

    @Test
    void consideraMensagemCompletaAoIdentificarDuplicatas() throws Exception {
        String token = novoUsuario();
        String comum = topico(UUID.randomUUID().toString());
        String prefixo = "x".repeat(4000);
        String um = criar(token, comum.replace("Como testar?", prefixo + "A"));
        String dois = criar(token, comum.replace("Como testar?", prefixo + "B"));
        enviar("DELETE", um, token, null, 204);
        enviar("DELETE", dois, token, null, 204);
    }

    @Test
    void criacoesSimultaneasResultamEmUmUnicoTopico() throws Exception {
        String token = novoUsuario();
        String dados = topico(UUID.randomUUID().toString());
        var pedido = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + porta + "/topicos"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + token)
                .POST(HttpRequest.BodyPublishers.ofString(dados)).build();
        var um = cliente.sendAsync(pedido, HttpResponse.BodyHandlers.ofString());
        var dois = cliente.sendAsync(pedido, HttpResponse.BodyHandlers.ofString());
        var respostas = List.of(um.join(), dois.join());
        assertEquals(List.of(201, 409), respostas.stream().map(HttpResponse::statusCode).sorted().toList());
        String salvo = respostas.stream().filter(r -> r.statusCode() == 201).findFirst().orElseThrow().body();
        enviar("DELETE", "/topicos/" + JsonPath.read(salvo, "$.id"), token, null, 204);
    }

    private String criar(String token, String corpo) throws Exception {
        var resposta = enviar("POST", "/topicos", token, corpo, 201);
        return "/topicos/" + JsonPath.read(resposta.body(), "$.id");
    }

    private String novoUsuario() throws Exception {
        String email = emailAleatorio();
        enviar("POST", "/usuarios", null, cadastro(email, SENHA), 201);
        return entrar(email);
    }

    private String entrar(String email) throws Exception {
        var resposta = enviar("POST", "/login", null, login(email, SENHA), 200);
        return JsonPath.read(resposta.body(), "$.token");
    }

    private String emailAleatorio() {
        return UUID.randomUUID() + "@example.org";
    }

    private String cadastro(String email, String senha) {
        return """
                {"nome":"Ana","email":"%s","senha":"%s"}
                """.formatted(email, senha);
    }

    private String login(String email, String senha) {
        return """
                {"email":"%s","senha":"%s"}
                """.formatted(email, senha);
    }

    private String topico(String titulo) {
        return """
                {"titulo":"%s","mensagem":"Como testar?","curso":"Java"}
                """.formatted(titulo);
    }

    private HttpResponse<String> enviar(String metodo, String caminho, String token, String corpo,
                                        int esperado) throws Exception {
        var req = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + porta + caminho))
                .timeout(Duration.ofSeconds(30)).header("Content-Type", "application/json");
        if (token != null) req.header("Authorization", "Bearer " + token);
        req.method(metodo, corpo == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(corpo));
        var resposta = cliente.send(req.build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(esperado, resposta.statusCode(), metodo + " " + caminho);
        return resposta;
    }
}
