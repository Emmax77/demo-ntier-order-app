package com.oraclemax.demo.ntier;

import com.oraclemax.demo.ntier.business.application.OrderApplicationService;
import com.oraclemax.demo.ntier.persistence.OrderRepository;
import com.oraclemax.demo.ntier.presentation.dto.CreateOrderRequest;
import com.oraclemax.demo.ntier.presentation.dto.OrderResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class OrderApplicationServiceTest {

    @Autowired
    private OrderApplicationService orderApplicationService;

    @Autowired
    private OrderRepository orderRepository;

    @BeforeEach
    void clean() {
        orderRepository.deleteAll();
    }

    @Test
    void createsOrderAndComputesTotal() {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("Acme");
        request.setProduct("Forklift");
        request.setQuantity(2);
        request.setUnitPrice(new BigDecimal("1500.00"));

        OrderResponse response = orderApplicationService.createOrder(request);

        assertThat(response.getId()).isNotNull();
        assertThat(response.getTotal()).isEqualByComparingTo("3000.00");
        assertThat(response.getStatus()).isEqualTo("CREATED");
    }

    @Test
    void rejectsOrderAboveMaxTotal() {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("Acme");
        request.setProduct("Excavator");
        request.setQuantity(10);
        request.setUnitPrice(new BigDecimal("50000"));

        assertThatThrownBy(() -> orderApplicationService.createOrder(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("exceeds");
    }
}
