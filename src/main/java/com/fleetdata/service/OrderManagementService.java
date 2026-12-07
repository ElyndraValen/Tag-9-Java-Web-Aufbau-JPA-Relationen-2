package com.fleetdata.service;

import com.fleetdata.model.*;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Projekt 1 ("Pure JPA + Servlet", Referenz): klassischer EJB-Service.
 * Jede public-Methode läuft automatisch in einer Container-Transaktion.
 * Vergleiche mit com.fleetdata.dao.OrderDAO (CDI + @Transactional).
 */
@Stateless  // ← EJB Session Bean
public class OrderManagementService {

    @PersistenceContext
    private EntityManager em;

    public User createUserWithProfile(String username, String email,
                                      String firstName, String lastName,
                                      LocalDate dateOfBirth) {
        UserProfile profile = new UserProfile(firstName, lastName);
        profile.setDateOfBirth(dateOfBirth);

        User user = new User(username, email);
        user.setProfile(profile);

        em.persist(user);  // Profile wird per Cascade mit persistiert
        return user;
    }

    public Order createOrder(Long userId, String orderNumber, BigDecimal amount) {
        User user = em.find(User.class, userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found: " + userId);
        }
        Order order = new Order(orderNumber, amount);
        user.addOrder(order);  // beide Seiten der @OneToMany setzen
        em.persist(order);
        return order;
    }

    /** User inkl. Orders in EINER Query (JOIN FETCH) – null, wenn es ihn nicht gibt. */
    public User findUserWithOrders(Long userId) {
        List<User> result = em.createQuery(
                "SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.orders WHERE u.id = :id",
                User.class)
            .setParameter("id", userId)
            .getResultList();
        return result.isEmpty() ? null : result.get(0);
    }

    public List<Order> findRecentOrders(int limit) {
        return em.createQuery(
                "SELECT o FROM Order o JOIN FETCH o.user ORDER BY o.createdAt DESC",
                Order.class)
            .setMaxResults(limit)
            .getResultList();
    }

    /** Alle User mit ihren Orders – @OneToMany-Collection schon geladen. */
    public List<User> findAllUsersWithOrders() {
        return em.createQuery(
                "SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.orders ORDER BY u.username",
                User.class)
            .getResultList();
    }

    /** Order aus der Collection des Users entfernen und löschen. */
    public void removeOrder(Long orderId) {
        Order order = em.find(Order.class, orderId);
        if (order != null) {
            // Bewusst NICHT user.removeOrder(order): dessen order.setUser(null) lässt EclipseLink
            // vor dem DELETE "UPDATE orders SET user_id = NULL" schreiben – das scheitert an
            // nullable = false (auch mit zusätzlichem em.remove, im Payara getestet).
            order.getUser().getOrders().remove(order);  // Collection im Speicher aktuell halten
            em.remove(order);
        }
    }
}
