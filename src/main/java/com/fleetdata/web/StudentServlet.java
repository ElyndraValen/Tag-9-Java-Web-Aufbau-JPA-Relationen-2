package com.fleetdata.web;

import com.fleetdata.model.Course;
import com.fleetdata.model.Student;
import com.fleetdata.service.StudentCourseService;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.stream.Collectors;

/**
 * @ManyToMany Student ↔ Course.
 *
 * GET  /students                                   beide Seiten der Relation anzeigen
 * POST /students  action=create                    Testdaten anlegen
 * POST /students  action=drop&studentId=…&courseId=…  Student aus Kurs austragen
 */
@WebServlet("/students")
public class StudentServlet extends HttpServlet {

    @EJB
    private StudentCourseService service;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        Page.start(out, "Tag 9 – @ManyToMany: Student ↔ Course");

        out.println("<form method='post'><input type='hidden' name='action' value='create'>"
                + "<button class='button'>3 Kurse + 3 Studenten anlegen</button></form>");

        out.println("<h2>Studenten → Kurse (Owning Side)</h2>");
        out.println("<table class='orders-table'><tr><th>ID</th><th>Student</th><th>Kurse</th></tr>");
        for (Student s : service.findAllStudentsWithCourses()) {
            out.println("<tr><td>" + s.getId() + "</td><td>" + Page.esc(s.getName()) + " ("
                    + Page.esc(s.getEmail()) + ")</td><td>");
            for (Course c : s.getCourses()) {
                out.println("<form method='post' style='display:inline'>"
                        + "<input type='hidden' name='action' value='drop'>"
                        + "<input type='hidden' name='studentId' value='" + s.getId() + "'>"
                        + "<input type='hidden' name='courseId' value='" + c.getId() + "'>"
                        + Page.esc(c.getTitle()) + " <button title='austragen'>×</button></form> ");
            }
            out.println("</td></tr>");
        }
        out.println("</table>");

        out.println("<h2>Kurse → Studenten (inverse Seite, mappedBy)</h2>");
        out.println("<table class='orders-table'><tr><th>ID</th><th>Kurs</th><th>Credits</th><th>Studenten</th></tr>");
        for (Course c : service.findAllCoursesWithStudents()) {
            String names = c.getStudents().stream().map(Student::getName).sorted()
                    .collect(Collectors.joining(", "));
            out.println("<tr><td>" + c.getId() + "</td><td>" + Page.esc(c.getTitle()) + "</td><td>"
                    + c.getCredits() + "</td><td>" + Page.esc(names) + " (" + c.getStudents().size() + ")</td></tr>");
        }
        out.println("</table>");
        Page.end(out);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        if ("create".equals(action)) {
            service.createTestData(Long.toString(System.nanoTime(), 36));
            resp.sendRedirect("students");
        } else if ("drop".equals(action)) {
            Long studentId = Page.parseId(req.getParameter("studentId"));
            Long courseId = Page.parseId(req.getParameter("courseId"));
            if (studentId == null || courseId == null || !service.dropCourse(studentId, courseId)) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Student oder Kurs nicht gefunden");
                return;
            }
            resp.sendRedirect("students");
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unbekannte Aktion");
        }
    }
}
