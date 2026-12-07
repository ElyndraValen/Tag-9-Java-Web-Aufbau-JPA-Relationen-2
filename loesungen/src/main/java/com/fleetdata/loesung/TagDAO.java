package com.fleetdata.loesung;

import com.fleetdata.model.Course;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

@Named
@RequestScoped
@Transactional
public class TagDAO {

    @PersistenceContext
    private EntityManager em;

    /** Hängt einen Tag an einen Kurs; existiert der Name schon (Groß/Klein egal), wird er wiederverwendet. */
    public Tag addTagToCourse(Long courseId, String tagName) {
        String name = tagName == null ? "" : tagName.trim();
        if (name.isEmpty() || name.length() > 50) {
            throw new IllegalArgumentException("Tag-Name muss 1–50 Zeichen haben");
        }
        Course course = courseId == null ? null : em.find(Course.class, courseId);
        if (course == null) {
            throw new IllegalArgumentException("Course not found: " + courseId);
        }
        Tag tag = findByName(name);
        if (tag == null) {
            tag = new Tag(name);
            em.persist(tag);
        }
        tag.addCourse(course);
        return tag;
    }

    public List<Course> findCoursesByTag(String tagName) {
        return em.createQuery(
                "SELECT c FROM Tag t JOIN t.courses c WHERE LOWER(t.name) = LOWER(:name) ORDER BY c.title",
                Course.class)
            .setParameter("name", tagName == null ? "" : tagName.trim())
            .getResultList();
    }

    public void removeTagFromCourse(Long courseId, Long tagId) {
        Tag tag = em.find(Tag.class, tagId);
        Course course = em.find(Course.class, courseId);
        if (tag != null && course != null) {
            tag.removeCourse(course);  // löscht nur die Zeile in course_tags
        }
    }

    public Tag findByName(String name) {
        List<Tag> result = em.createQuery(
                "SELECT t FROM Tag t WHERE LOWER(t.name) = LOWER(:name)", Tag.class)
            .setParameter("name", name)
            .getResultList();
        return result.isEmpty() ? null : result.get(0);
    }

    public List<Tag> findAllWithCourses() {
        return em.createQuery(
                "SELECT DISTINCT t FROM Tag t LEFT JOIN FETCH t.courses ORDER BY t.name", Tag.class)
            .getResultList();
    }

    public List<Course> findAllCourses() {
        return em.createQuery("SELECT c FROM Course c ORDER BY c.id", Course.class).getResultList();
    }
}
