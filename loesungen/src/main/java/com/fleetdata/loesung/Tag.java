package com.fleetdata.loesung;

import com.fleetdata.model.Course;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Mini-Challenge Tag 9: Tag ↔ Course als @ManyToMany.
 * Tag ist die Owning Side (Join Table course_tags), die Relation ist unidirektional,
 * damit Course aus dem Beitrag unverändert bleibt.
 * Bidirektional ginge mit "@ManyToMany(mappedBy = "courses") Set<Tag> tags" in Course.
 */
@Entity
@Table(name = "tags")
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Bonus: keine doppelten Tags – Unique Constraint + Suche vor dem Anlegen (TagDAO)
    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @ManyToMany
    @JoinTable(
        name = "course_tags",
        joinColumns = @JoinColumn(name = "tag_id"),
        inverseJoinColumns = @JoinColumn(name = "course_id")
    )
    private Set<Course> courses = new HashSet<>();

    public Tag() {}

    public Tag(String name) {
        this.name = name;
    }

    public void addCourse(Course course) {
        courses.add(course);
    }

    public void removeCourse(Course course) {
        courses.remove(course);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Set<Course> getCourses() { return courses; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tag)) return false;
        Tag tag = (Tag) o;
        return id != null && id.equals(tag.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
