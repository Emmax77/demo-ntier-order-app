package com.oraclemax.demo.ntier.business.domain;

import java.math.BigDecimal;

public class Order {

    private final String customerName;
    private final String product;
    private final Integer quantity;
    private final BigDecimal unitPrice;

    public Order(String customerName, String product, Integer quantity, BigDecimal unitPrice) {
        this.customerName = customerName;
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public BigDecimal total() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getProduct() {
        return product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
}
