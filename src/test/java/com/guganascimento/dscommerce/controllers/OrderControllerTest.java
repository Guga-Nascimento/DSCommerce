package com.guganascimento.dscommerce.controllers;

import com.guganascimento.dscommerce.ApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Pedidos")
class OrderControllerTest extends ApiTest {

    // No import.sql, os pedidos 1 e 3 são da Maria, e o 2 é do Alex.

    @Test
    @DisplayName("o cliente faz um pedido com o preço do catálogo")
    void fazerPedido() throws Exception {
        enviar(post("/orders"), CLIENTE, "{\"items\": [{\"productId\": 1, \"quantity\": 2}, {\"productId\": 5, \"quantity\": 1}]}")
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("WAITING_PAYMENT"))
                .andExpect(jsonPath("$.client.name").value("Maria Brown"))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.total").value(281.99));
    }

    @Test
    @DisplayName("o preço enviado pelo cliente é ignorado")
    void precoAdulterado() throws Exception {
        enviar(post("/orders"), CLIENTE, "{\"items\": [{\"productId\": 1, \"quantity\": 1, \"price\": 0.01}]}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(90.5));
    }

    @Test
    @DisplayName("o total não perde centavos")
    void totalExato() throws Exception {
        enviar(post("/orders"), CLIENTE, "{\"items\": [{\"productId\": 5, \"quantity\": 3}]}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(302.97));
    }

    @Test
    @DisplayName("o mesmo produto em duas linhas vira um item com a quantidade somada")
    void produtoRepetido() throws Exception {
        enviar(post("/orders"), CLIENTE, "{\"items\": [{\"productId\": 1, \"quantity\": 1}, {\"productId\": 1, \"quantity\": 2}]}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].quantity").value(3));
    }

    @Test
    @DisplayName("produto que não existe responde 404")
    void produtoInexistente() throws Exception {
        enviar(post("/orders"), CLIENTE, "{\"items\": [{\"productId\": 9999, \"quantity\": 1}]}")
                .andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @DisplayName("pedido inválido responde 422")
    @ValueSource(strings = {
            "{\"items\": []}",
            "{\"items\": [{\"productId\": 1, \"quantity\": -5}]}",
            "{\"items\": [{\"productId\": 1, \"quantity\": 0}]}",
            "{\"items\": [{\"productId\": 1, \"quantity\": 10000}]}",
            "{\"items\": [{\"productId\": 1}]}",
            "{\"items\": [{\"quantity\": 1}]}"
    })
    void pedidoInvalido(String corpo) throws Exception {
        enviar(post("/orders"), CLIENTE, corpo).andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("sem login não dá para fazer pedido")
    void pedidoSemLogin() throws Exception {
        enviar(post("/orders"), null, "{\"items\": [{\"productId\": 1, \"quantity\": 1}]}")
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("o cliente vê o próprio pedido")
    void verProprioPedido() throws Exception {
        enviar(get("/orders/1"), CLIENTE, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.client.name").value("Maria Brown"));
    }

    @Test
    @DisplayName("o cliente não vê o pedido de outra pessoa")
    void verPedidoAlheio() throws Exception {
        enviar(get("/orders/2"), CLIENTE, null).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("o administrador vê o pedido de qualquer cliente")
    void administradorVePedido() throws Exception {
        enviar(get("/orders/1"), ADMIN, null).andExpect(status().isOk());
    }

    @Test
    @DisplayName("pedido que não existe responde 404")
    void verInexistente() throws Exception {
        enviar(get("/orders/9999"), ADMIN, null).andExpect(status().isNotFound());
    }
}
