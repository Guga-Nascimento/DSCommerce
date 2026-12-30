package com.guganascimento.dscommerce.DTO;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.guganascimento.dscommerce.entities.Category;
import com.guganascimento.dscommerce.entities.Product;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


public class ProductDTO {

    private Long id;
    @Size(min = 3, max = 80, message = "Nome precisa ter mais de 3 caracteres e menos de 80:")
    @NotBlank(message = "Campo requerido")
    private String name;
    @Size(min = 10, message = "Descrição precisa ter no mínimo 10 caracteres")
    @NotBlank(message = "Campo requerido")
    private String description;
    @NotNull(message = "Campo requerido")
    @Positive(message = "O preço precisa ser positivo")
    @Digits(integer = 10, fraction = 2, message = "O preço aceita no máximo duas casas decimais")
    private BigDecimal price;
    private String imgUrl;
    @NotEmpty(message = "deve ter ao menos uma categoria")
    private List<@Valid CategoryDTO> categories = new ArrayList<>();

    @JsonCreator
    public ProductDTO(Long id, String name, String description, BigDecimal price, String imgUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.imgUrl = imgUrl;
    }
    public ProductDTO(Product entity){
        id = entity.getId();
        name = entity.getName();
        description = entity.getDescription();
        price = entity.getPrice();
        imgUrl = entity.getImgUrl();
        for(Category cat : entity.getCategories()){
            categories.add(new CategoryDTO(cat));
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public List<CategoryDTO> getCategories() {
        return categories;
    }
}
