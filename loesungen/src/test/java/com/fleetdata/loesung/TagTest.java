package com.fleetdata.loesung;

import static org.junit.jupiter.api.Assertions.*;

import com.fleetdata.model.Course;
import org.junit.jupiter.api.Test;

class TagTest {

    @Test
    void gleicherKursWirdNurEinmalZugeordnet() {
        Course java = new Course("Java", 5);
        java.setId(1L);
        Course javaNochmalGeladen = new Course("Java", 5);
        javaNochmalGeladen.setId(1L);
        Tag tag = new Tag("Web");

        tag.addCourse(java);
        tag.addCourse(javaNochmalGeladen);

        assertEquals(1, tag.getCourses().size());
    }

    @Test
    void removeCourseEntferntZuordnung() {
        Course java = new Course("Java", 5);
        java.setId(1L);
        Course db = new Course("DB", 3);
        db.setId(2L);
        Tag tag = new Tag("Web");
        tag.addCourse(java);
        tag.addCourse(db);

        tag.removeCourse(java);

        assertFalse(tag.getCourses().contains(java));
        assertTrue(tag.getCourses().contains(db));
    }
}
