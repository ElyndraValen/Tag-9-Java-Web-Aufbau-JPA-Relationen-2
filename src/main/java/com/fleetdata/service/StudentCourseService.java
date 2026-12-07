package com.fleetdata.service;

import com.fleetdata.model.Course;
import com.fleetdata.model.Student;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

/**
 * @ManyToMany-Demo (Student ↔ Course) im Stil von Projekt 1 (EJB).
 */
@Stateless
public class StudentCourseService {

    @PersistenceContext
    private EntityManager em;

    /** Legt drei Kurse und drei Studenten mit Einschreibungen an. */
    public void createTestData(String suffix) {
        Course java = new Course("Java Grundlagen", 5);
        Course jakarta = new Course("Jakarta EE", 5);
        Course db = new Course("Datenbanken", 3);

        Student anna = new Student("Anna", "anna" + suffix + "@example.com");
        anna.enrollInCourse(java);
        anna.enrollInCourse(jakarta);

        Student ben = new Student("Ben", "ben" + suffix + "@example.com");
        ben.enrollInCourse(java);
        ben.enrollInCourse(db);

        Student clara = new Student("Clara", "clara" + suffix + "@example.com");
        clara.enrollInCourse(java);
        clara.enrollInCourse(jakarta);
        clara.enrollInCourse(db);

        // CascadeType.PERSIST nimmt die Kurse mit, die Join Table füllt JPA
        em.persist(anna);
        em.persist(ben);
        em.persist(clara);
    }

    public List<Student> findAllStudentsWithCourses() {
        return em.createQuery(
                "SELECT DISTINCT s FROM Student s LEFT JOIN FETCH s.courses ORDER BY s.id",
                Student.class)
            .getResultList();
    }

    public List<Course> findAllCoursesWithStudents() {
        return em.createQuery(
                "SELECT DISTINCT c FROM Course c LEFT JOIN FETCH c.students ORDER BY c.id",
                Course.class)
            .getResultList();
    }

    /** Austragen: Zeile in student_courses verschwindet, Student und Kurs bleiben. */
    public boolean dropCourse(Long studentId, Long courseId) {
        Student student = em.find(Student.class, studentId);
        Course course = em.find(Course.class, courseId);
        if (student == null || course == null) {
            return false;
        }
        student.dropCourse(course);
        return true;
    }
}
