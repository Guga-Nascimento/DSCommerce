package com.guganascimento.dscommerce.DTO;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.guganascimento.dscommerce.entities.Category;
import jakarta.validation.constraints.NotNull;

public class CategoryDTO {
    @NotNull(message = "Informe a categoria")
    private Long id;
    private String name;

    @JsonCreator
    public CategoryDTO(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public CategoryDTO(Category entity) {
        id = entity.getId();
        name = entity.getName();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
