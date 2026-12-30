package com.guganascimento.dscommerce;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Os outros testes simulam o servidor. Este sobe o servidor de verdade,
 * para pegar erros que só aparecem na inicialização.
 */
@DisplayName("Inicialização")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DscommerceApplicationTests {

    @Value("${local.server.port}")
    private int porta;

    @Test
    @DisplayName("a aplicação inicia e responde em uma porta real")
    void iniciaEResponde() throws Exception {
        HttpRequest requisicao = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + "/products")).build();
        HttpResponse<String> resposta = HttpClient.newHttpClient().send(requisicao, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resposta.statusCode());
    }
}
