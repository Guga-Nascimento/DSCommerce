package com.guganascimento.dscommerce.controllers;

import com.guganascimento.dscommerce.ApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Login e identificação do usuário")
class AutenticacaoTest extends ApiTest {

    @Test
    @DisplayName("login correto devolve um token de acesso")
    void loginCorreto() throws Exception {
        login(CLIENTE, SENHA)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isNotEmpty())
                .andExpect(jsonPath("$.token_type").value("Bearer"));
    }

    @Test
    @DisplayName("senha errada é recusada")
    void senhaErrada() throws Exception {
        login(CLIENTE, "errada")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.access_token").doesNotExist());
    }

    @Test
    @DisplayName("usuário que não existe é recusado")
    void usuarioInexistente() throws Exception {
        login("ninguem@gmail.com", SENHA).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("/users/me mostra os dados e os perfis de quem entrou, sem a senha")
    void meusDados() throws Exception {
        enviar(get("/users/me"), ADMIN, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(ADMIN))
                .andExpect(jsonPath("$.roles", containsInAnyOrder("ROLE_CLIENT", "ROLE_ADMIN")))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("sem token, /users/me responde 401")
    void semToken() throws Exception {
        enviar(get("/users/me"), null, null).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("CORS: o front-end autorizado pode chamar a API")
    void corsPermitido() throws Exception {
        mvc.perform(options("/products")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    @DisplayName("CORS: outra origem é recusada")
    void corsRecusado() throws Exception {
        mvc.perform(options("/products")
                        .header("Origin", "http://site-desconhecido.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
