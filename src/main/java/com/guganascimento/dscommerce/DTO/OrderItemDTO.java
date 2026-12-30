package com.guganascimento.dscommerce.DTO;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.guganascimento.dscommerce.entities.OrderItem;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class OrderItemDTO {

    @NotNull(message = "Informe o produto")
    private Long productId;
    private String name;
    private BigDecimal price;
    @NotNull(message = "Informe a quantidade")
    @Positive(message = "A quantidade precisa ser maior que zero")
    @Max(value = 9999, message = "A quantidade máxima por item é 9999")
    private Integer quantity;
    private String imgUrl;

    @JsonCreator
    public OrderItemDTO(Long productId, String name, BigDecimal price, Integer quantity, String imgUrl) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.imgUrl = imgUrl;
    }
    public OrderItemDTO(OrderItem entity) {
        productId = entity.getProduct().getId();
        name = entity.getProduct().getName();
        price = entity.getPrice();
        quantity = entity.getQuantity();
        imgUrl = entity.getProduct().getImgUrl();
    }

    public Long getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getQuantity() {
        return quantity;
    }
    public BigDecimal getSubTotal(){
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    public String getImgUrl() {
        return imgUrl;
    }
}
