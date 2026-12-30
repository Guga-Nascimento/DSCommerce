package com.guganascimento.dscommerce.controllers;

import com.guganascimento.dscommerce.ApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Categorias")
class CategoryControllerTest extends ApiTest {

    @Test
    @DisplayName("a lista de categorias é pública")
    void listar() throws Exception {
        mvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", containsInAnyOrder("Livros", "Eletrônicos", "Computadores")));
    }
}
