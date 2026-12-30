package com.guganascimento.dscommerce.services;

import com.guganascimento.dscommerce.DTO.OrderDTO;
import com.guganascimento.dscommerce.DTO.OrderItemDTO;
import com.guganascimento.dscommerce.entities.*;
import com.guganascimento.dscommerce.repositories.OrderItemRepository;
import com.guganascimento.dscommerce.repositories.OrderRepository;
import com.guganascimento.dscommerce.repositories.ProductRepository;
import com.guganascimento.dscommerce.services.exceptions.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderRepository repository;
    @Autowired
    private UserService userService;
    @Autowired
    private OrderItemRepository orderItemRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private AuthService authService;
    @Transactional(readOnly = true)
    public OrderDTO findById(Long id){
        Order order = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Recurso não encontrado"));
        authService.validateSelfOrAdmin(order.getClient().getId());
        return new OrderDTO(order);
    }
    @Transactional
    public OrderDTO insert(OrderDTO dto) {
        Order order = new Order();
        order.setMoment(Instant.now());
        order.setStatus(OrderStatus.WAITING_PAYMENT);
        User user = userService.authenticated();
        order.setClient(user);
        repository.save(order);

        // O mesmo produto em mais de uma linha vira um único item, com a quantidade somada.
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        for (OrderItemDTO itemDTO : dto.getItems()) {
            quantities.merge(itemDTO.getProductId(), itemDTO.getQuantity(), Integer::sum);
        }
        quantities.forEach((productId, quantity) -> {
            Product product = productRepository.findById(productId).orElseThrow(
                    () -> new ResourceNotFoundException("Produto não encontrado: " + productId));
            // O preço vem sempre do catálogo, nunca do que o cliente enviou.
            order.getItems().add(new OrderItem(order, product, quantity, product.getPrice()));
        });
        orderItemRepository.saveAll(order.getItems());
        return new OrderDTO(order);
    }
}

