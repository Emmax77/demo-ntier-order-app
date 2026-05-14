package com.oraclemax.demo.ntier.business.application;

import com.oraclemax.demo.ntier.business.domain.Order;
import com.oraclemax.demo.ntier.business.domain.OrderDomainService;
import com.oraclemax.demo.ntier.persistence.OrderEntity;
import com.oraclemax.demo.ntier.persistence.OrderRepository;
import com.oraclemax.demo.ntier.presentation.dto.CreateOrderRequest;
import com.oraclemax.demo.ntier.presentation.dto.OrderResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Capa de negocio (business tier).
 *
 * Orquesta el caso de uso "crear orden": valida vía servicio de dominio,
 * persiste a través del repositorio y devuelve un DTO a la capa de presentación.
 *
 * Nota didactica para el blog:
 *   N-Tier separa físicamente, pero acá la capa de negocio depende
 *   directamente de OrderEntity y OrderRepository (JPA). Distribuir
 *   no es lo mismo que desacoplar.
 */
@Service
public class OrderApplicationService {

    private final OrderDomainService orderDomainService;
    private final OrderRepository orderRepository;

    public OrderApplicationService(OrderDomainService orderDomainService,
                                   OrderRepository orderRepository) {
        this.orderDomainService = orderDomainService;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Order order = new Order(
                request.getCustomerName(),
                request.getProduct(),
                request.getQuantity(),
                request.getUnitPrice()
        );

        orderDomainService.validate(order);

        OrderEntity entity = new OrderEntity();
        entity.setCustomerName(order.getCustomerName());
        entity.setProduct(order.getProduct());
        entity.setQuantity(order.getQuantity());
        entity.setUnitPrice(order.getUnitPrice());
        entity.setTotal(order.total());
        entity.setStatus("CREATED");
        entity.setCreatedAt(LocalDateTime.now());

        OrderEntity saved = orderRepository.save(entity);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        OrderEntity entity = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
        return toResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders() {
        return orderRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private OrderResponse toResponse(OrderEntity entity) {
        return new OrderResponse(
                entity.getId(),
                entity.getCustomerName(),
                entity.getProduct(),
                entity.getQuantity(),
                entity.getUnitPrice(),
                entity.getTotal(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}
