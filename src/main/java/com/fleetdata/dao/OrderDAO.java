package com.fleetdata.dao;

import com.fleetdata.model.*;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Moderner DAO-Layer der JSF-Variante: CDI-Bean + @Transactional statt EJB.
 */
@Named  // ← CDI Managed Bean (KEIN EJB!)
@RequestScoped  // ← Bean lebt für einen Request
@Transactional  // ← Automatisches Transaction Management
public class OrderDAO {

    @PersistenceContext
    private EntityManager em;

    // User mit Profile erstellen
    public User createUserWithProfile(String username, String email,
                                      String firstName, String lastName,
                                      LocalDate dateOfBirth) {
        UserProfile profile = new UserProfile(firstName, lastName);
        profile.setDateOfBirth(dateOfBirth);

        User user = new User(username, email);
        user.setProfile(profile);

        em.persist(user);  // Transaction wird automatisch gemanaged!
        return user;
    }

    // Order erstellen und User zuordnen
    public Order createOrder(Long userId, String orderNumber, BigDecimal amount) {
        User user = em.find(User.class, userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found: " + userId);
        }

        Order order = new Order(orderNumber, amount);
        user.addOrder(order);  // Bidirektionale Sync!

        em.persist(order);
        return order;
    }

    // User mit allen Orders laden (JOIN FETCH)
    public User findUserWithOrders(Long userId) {
        return em.createQuery(
            "SELECT DISTINCT u FROM User u " +
            "LEFT JOIN FETCH u.orders " +
            "WHERE u.id = :id",
            User.class
        )
        .setParameter("id", userId)
        .getSingleResult();
    }

    // Orders mit User-Info laden (JOIN FETCH)
    public List<Order> findRecentOrders(int limit) {
        return em.createQuery(
            "SELECT o FROM Order o JOIN FETCH o.user " +
            "ORDER BY o.createdAt DESC",
            Order.class
        )
        .setMaxResults(limit)
        .getResultList();
    }

    // Order Status aktualisieren
    public void updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = em.find(Order.class, orderId);
        if (order != null) {
            order.setStatus(newStatus);
            // Automatisches UPDATE durch Dirty Checking!
        }
    }

    // User löschen (mit allen Orders und Profile)
    public void deleteUser(Long userId) {
        User user = em.find(User.class, userId);
        if (user != null) {
            em.remove(user);
            // Orders und Profile werden durch cascade gelöscht!
        }
    }
}
