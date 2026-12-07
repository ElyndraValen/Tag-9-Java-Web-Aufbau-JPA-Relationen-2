package com.fleetdata.web;

import com.fleetdata.model.Order;
import com.fleetdata.model.User;
import com.fleetdata.service.OrderManagementService;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Projekt 1 ("Pure JPA + Servlet"): @OneToMany User → Orders.
 *
 * GET  /orders              alle User mit ihren Orders + letzte Orders
 * GET  /orders?userId=1     ein User mit Orders (JOIN FETCH)
 * POST /orders              action=create → User + 3 Orders anlegen
 *                           action=remove&orderId=… → Order über user.removeOrder() entfernen
 */
@WebServlet("/orders")
public class OrderServlet extends HttpServlet {

    @EJB  // ← EJB Dependency Injection
    private OrderManagementService orderService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        Page.start(out, "Tag 9 – @OneToMany: User → Orders (Servlet + EJB)");

        out.println("<form method='post'><input type='hidden' name='action' value='create'>"
                + "<button class='button'>Test-User mit 3 Orders anlegen</button></form>");

        Long userId = Page.parseId(req.getParameter("userId"));
        if (userId != null) {
            User user = orderService.findUserWithOrders(userId);
            if (user == null) {
                out.println("<p class='info'>User " + userId + " nicht gefunden.</p>");
            } else {
                out.println("<h2>User " + Page.esc(user.getUsername()) + "</h2>");
                printUser(out, user);
            }
        } else {
            List<User> users = orderService.findAllUsersWithOrders();
            out.println("<h2>Alle User (" + users.size() + ")</h2>");
            if (users.isEmpty()) {
                out.println("<p class='info'>Noch keine Daten – oben auf den Button klicken.</p>");
            }
            for (User user : users) {
                out.println("<h3><a href='orders?userId=" + user.getId() + "'>"
                        + Page.esc(user.getUsername()) + "</a></h3>");
                printUser(out, user);
            }
        }
        Page.end(out);
    }

    private void printUser(PrintWriter out, User user) {
        out.println("<p>" + Page.esc(user.getEmail()) + " · Profil: "
                + Page.esc(user.getProfile().getFirstName()) + " " + Page.esc(user.getProfile().getLastName())
                + " · <strong>" + user.getOrders().size() + " Orders</strong></p>");
        out.println("<table class='orders-table'><tr><th>Order#</th><th>Betrag</th><th>Status</th><th></th></tr>");
        for (Order o : user.getOrders()) {
            out.println("<tr><td>" + Page.esc(o.getOrderNumber()) + "</td><td>€" + o.getTotalAmount()
                    + "</td><td>" + o.getStatus() + "</td><td><form method='post'>"
                    + "<input type='hidden' name='action' value='remove'>"
                    + "<input type='hidden' name='orderId' value='" + o.getId() + "'>"
                    + "<button>entfernen</button></form></td></tr>");
        }
        out.println("</table>");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        if ("create".equals(action)) {
            String suffix = Long.toString(System.nanoTime(), 36);
            User user = orderService.createUserWithProfile("alice_" + suffix, "alice@example.com",
                    "Alice", "Johnson", LocalDate.of(1990, 5, 15));
            orderService.createOrder(user.getId(), "ORD-" + suffix + "-1", new BigDecimal("99.99"));
            orderService.createOrder(user.getId(), "ORD-" + suffix + "-2", new BigDecimal("149.50"));
            orderService.createOrder(user.getId(), "ORD-" + suffix + "-3", new BigDecimal("79.00"));
            resp.sendRedirect("orders?userId=" + user.getId());  // Post/Redirect/Get
        } else if ("remove".equals(action) && Page.parseId(req.getParameter("orderId")) != null) {
            orderService.removeOrder(Page.parseId(req.getParameter("orderId")));
            resp.sendRedirect("orders");
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unbekannte Aktion");
        }
    }
}
