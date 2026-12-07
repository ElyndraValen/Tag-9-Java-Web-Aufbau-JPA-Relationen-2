package com.fleetdata.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** @OneToMany: die Helper-Methoden halten beide Seiten synchron. */
class UserOrderTest {

    @Test
    void addOrderSetztBeideSeiten() {
        User user = new User("alice", "alice@example.com");
        Order order = new Order("ORD-1", new BigDecimal("99.99"));

        user.addOrder(order);

        assertTrue(user.getOrders().contains(order));
        assertSame(user, order.getUser());
    }

    @Test
    void removeOrderLoestBeideSeiten() {
        User user = new User("alice", "alice@example.com");
        Order o1 = new Order("ORD-1", BigDecimal.ONE);
        Order o2 = new Order("ORD-2", BigDecimal.TEN);
        user.addOrder(o1);
        user.addOrder(o2);

        user.removeOrder(o1);

        assertEquals(1, user.getOrders().size());
        assertSame(o2, user.getOrders().get(0));
        assertNull(o1.getUser());
        assertSame(user, o2.getUser());
    }

    @Test
    void neueOrderStartetAlsPending() {
        assertEquals(OrderStatus.PENDING, new Order("ORD-1", BigDecimal.ONE).getStatus());
    }
}
