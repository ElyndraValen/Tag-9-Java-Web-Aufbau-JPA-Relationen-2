package com.fleetdata.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** @ManyToMany: Helper-Methoden + equals/hashCode für Set-Collections. */
class StudentCourseTest {

    @Test
    void enrollInCoursePflegtBeideSeiten() {
        Student anna = new Student("Anna", "anna@example.com");
        Student ben = new Student("Ben", "ben@example.com");
        Course java = new Course("Java", 5);

        anna.enrollInCourse(java);
        ben.enrollInCourse(java);

        assertTrue(anna.getCourses().contains(java));
        assertEquals(2, java.getStudents().size());
        assertTrue(java.getStudents().contains(anna));
        assertTrue(java.getStudents().contains(ben));
    }

    @Test
    void dropCourseEntferntNurDieseVerbindung() {
        Student anna = new Student("Anna", "anna@example.com");
        Student ben = new Student("Ben", "ben@example.com");
        Course java = new Course("Java", 5);
        Course db = new Course("Datenbanken", 3);
        anna.enrollInCourse(java);
        anna.enrollInCourse(db);
        ben.enrollInCourse(java);

        anna.dropCourse(java);

        assertEquals(Set.of(db), anna.getCourses());
        assertFalse(java.getStudents().contains(anna));
        assertTrue(java.getStudents().contains(ben), "andere Einschreibungen bleiben");
        assertTrue(db.getStudents().contains(anna));
    }

    @Test
    void transienteEntitiesSindNurSichSelbstGleich() {
        // ohne ID: zwei neue Kurse dürfen im Set nicht zusammenfallen
        Course a = new Course("Java", 5);
        Course b = new Course("Java", 5);
        assertNotEquals(a, b);
        assertEquals(2, new HashSet<>(Set.of(a, b)).size());
    }

    @Test
    void hashCodeBleibtNachIdVergabeStabil() {
        // simuliert persist(): die ID kommt erst nach dem Einfügen ins Set
        Student anna = new Student("Anna", "anna@example.com");
        Set<Student> set = new HashSet<>();
        set.add(anna);
        anna.setId(42L);
        assertTrue(set.contains(anna), "Entity muss nach ID-Vergabe im HashSet auffindbar bleiben");
        assertTrue(set.remove(anna));
    }

    @Test
    void gleicheIdBedeutetGleicheEntity() {
        Course geladen1 = new Course("Java", 5);
        Course geladen2 = new Course("Java (alt)", 5);
        geladen1.setId(7L);
        geladen2.setId(7L);
        assertEquals(geladen1, geladen2);
        assertEquals(geladen1.hashCode(), geladen2.hashCode());
    }
}
