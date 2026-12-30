package com.guganascimento.dscommerce;

import tools.jackson.databind.json.JsonMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base dos testes de API: sobe a aplicação com o banco H2 e os dados do import.sql.
 * O token vem do login real, então a segurança é testada junto. Cada teste desfaz o que gravou.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public abstract class ApiTest {

    /** Usuários do import.sql: Maria é cliente; Alex é cliente e administrador. */
    protected static final String CLIENTE = "maria@gmail.com";
    protected static final String ADMIN = "alex@gmail.com";
    protected static final String SENHA = "123456";

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JsonMapper json;

    protected ResultActions login(String email, String senha) throws Exception {
        return mvc.perform(post("/oauth2/token")
                .with(httpBasic("myclientid", "myclientsecret"))
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("grant_type", "password")
                .param("username", email)
                .param("password", senha));
    }

    protected String token(String email) throws Exception {
        String corpo = login(email, SENHA).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(corpo).get("access_token").asString();
    }

    protected ResultActions enviar(MockHttpServletRequestBuilder requisicao, String email, String corpo) throws Exception {
        if (email != null) {
            requisicao.header("Authorization", token(email));
        }
        if (corpo != null) {
            requisicao.contentType(MediaType.APPLICATION_JSON).content(corpo);
        }
        return mvc.perform(requisicao);
    }
}
