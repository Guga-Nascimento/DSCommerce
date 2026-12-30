package com.guganascimento.dscommerce.controllers;

import com.guganascimento.dscommerce.ApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Produtos")
class ProductControllerTest extends ApiTest {

    private static String produto(String nome, String descricao, String preco, String categorias) {
        return """
                {"name": "%s", "description": "%s", "price": %s, "imgUrl": "https://exemplo.com/foto.jpg",
                 "categories": [%s]}
                """.formatted(nome, descricao, preco, categorias);
    }

    private static final String VALIDO = produto("Teclado mecânico", "Teclado com switches azuis", "349.90", "{\"id\": 2}");

    @Test
    @DisplayName("a lista é pública e vem paginada")
    void listar() throws Exception {
        mvc.perform(get("/products").param("size", "5").param("sort", "name"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.content[0].name").value("Macbook Pro"))
                .andExpect(jsonPath("$.totalElements").value(25));
    }

    @Test
    @DisplayName("a busca por nome ignora maiúsculas e minúsculas")
    void buscarPorNome() throws Exception {
        mvc.perform(get("/products").param("name", "mAcBoOk"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Macbook Pro"));
    }

    @Test
    @DisplayName("o detalhe traz as categorias")
    void detalhar() throws Exception {
        mvc.perform(get("/products/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Smart TV"))
                .andExpect(jsonPath("$.categories.length()").value(2));
    }

    @Test
    @DisplayName("produto que não existe responde 404")
    void detalharInexistente() throws Exception {
        mvc.perform(get("/products/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value("/products/9999"));
    }

    @Test
    @DisplayName("o administrador cadastra um produto")
    void cadastrar() throws Exception {
        enviar(post("/products"), ADMIN, VALIDO)
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.price").value(349.90))
                .andExpect(jsonPath("$.categories[0].name").value("Eletrônicos"));
    }

    @Test
    @DisplayName("o cliente não pode cadastrar produto")
    void cadastrarComoCliente() throws Exception {
        enviar(post("/products"), CLIENTE, VALIDO).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("sem login não dá para cadastrar produto")
    void cadastrarSemLogin() throws Exception {
        enviar(post("/products"), null, VALIDO).andExpect(status().isUnauthorized());
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("dados inválidos respondem 422 e dizem qual campo corrigir")
    @CsvSource(delimiter = '|', quoteCharacter = '`', value = {
            "nome curto          | TV              | Descrição com tamanho certo | 10.0  | {\"id\": 1} | name",
            "descrição curta     | Produto válido  | curta                       | 10.0  | {\"id\": 1} | description",
            "preço zero          | Produto válido  | Descrição com tamanho certo | 0     | {\"id\": 1} | price",
            "preço negativo      | Produto válido  | Descrição com tamanho certo | -1    | {\"id\": 1} | price",
            "três casas decimais | Produto válido | Descrição com tamanho certo | 10.999 | {\"id\": 1} | price",
            "sem preço           | Produto válido  | Descrição com tamanho certo | null  | {\"id\": 1} | price",
            "sem categoria       | Produto válido  | Descrição com tamanho certo | 10.0  | ``          | categories",
            "categoria sem id    | Produto válido  | Descrição com tamanho certo | 10.0  | {}          | categories[0].id"
    })
    void cadastrarInvalido(String caso, String nome, String descricao, String preco, String categorias, String campo) throws Exception {
        enviar(post("/products"), ADMIN, produto(nome, descricao, preco, categorias))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errors[*].fieldName", hasItem(campo)));
    }

    @Test
    @DisplayName("categoria que não existe responde 404")
    void cadastrarComCategoriaInexistente() throws Exception {
        enviar(post("/products"), ADMIN, produto("Produto válido", "Descrição com tamanho certo", "10.0", "{\"id\": 999}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("o administrador altera um produto")
    void alterar() throws Exception {
        enviar(put("/products/1"), ADMIN, VALIDO)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Teclado mecânico"));
    }

    @Test
    @DisplayName("alterar produto que não existe responde 404")
    void alterarInexistente() throws Exception {
        enviar(put("/products/9999"), ADMIN, VALIDO).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("o administrador exclui um produto sem pedidos")
    void excluir() throws Exception {
        enviar(delete("/products/25"), ADMIN, null).andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("excluir produto que não existe responde 404")
    void excluirInexistente() throws Exception {
        enviar(delete("/products/9999"), ADMIN, null).andExpect(status().isNotFound());
    }

    // Sem a transação do teste: o banco só recusa a exclusão quando ela é gravada de verdade.
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    @DisplayName("produto que já foi vendido não pode ser excluído")
    void excluirProdutoVendido() throws Exception {
        enviar(delete("/products/1"), ADMIN, null).andExpect(status().isBadRequest());
        mvc.perform(get("/products/1")).andExpect(status().isOk());
    }
}
