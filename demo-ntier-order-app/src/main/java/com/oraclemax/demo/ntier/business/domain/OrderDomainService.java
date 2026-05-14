package com.oraclemax.demo.ntier.business.domain;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class OrderDomainService {

    private static final BigDecimal MAX_TOTAL = new BigDecimal("100000");

    public void validate(Order order) {
        if (order.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (order.getUnitPrice().signum() <= 0) {
            throw new IllegalArgumentException("Unit price must be positive");
        }
        if (order.total().compareTo(MAX_TOTAL) > 0) {
            throw new IllegalArgumentException("Order total exceeds the allowed maximum");
        }
    }
}
