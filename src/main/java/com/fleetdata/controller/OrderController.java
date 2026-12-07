package com.fleetdata.controller;

import com.fleetdata.dao.OrderDAO;
import com.fleetdata.model.*;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Named  // ← Für JSF-EL: #{orderController}
@SessionScoped  // ← Bean lebt für die Session
public class OrderController implements Serializable {

    @Inject  // ← CDI Dependency Injection
    private OrderDAO orderDAO;

    // Form Data
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;

    private String orderNumber;
    private BigDecimal orderAmount;

    private List<Order> orders;

    public OrderController() {
        this.orders = new ArrayList<>();
    }

    // Actions für JSF
    public String createTestData() {
        User user = orderDAO.createUserWithProfile(
            "alice_" + System.currentTimeMillis(),
            "alice@example.com",
            "Alice",
            "Johnson",
            LocalDate.of(1990, 5, 15)
        );

        orderDAO.createOrder(
            user.getId(),
            "ORD-" + System.currentTimeMillis(),
            new BigDecimal("99.99")
        );

        refreshOrders();
        return null;  // Stay on same page
    }

    public void refreshOrders() {
        this.orders = orderDAO.findRecentOrders(20);
    }

    // Getters & Setters für JSF-EL
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public BigDecimal getOrderAmount() { return orderAmount; }
    public void setOrderAmount(BigDecimal orderAmount) { this.orderAmount = orderAmount; }

    public List<Order> getOrders() {
        if (orders.isEmpty()) {
            refreshOrders();
        }
        return orders;
    }
}
