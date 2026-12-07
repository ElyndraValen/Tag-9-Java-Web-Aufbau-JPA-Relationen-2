package com.fleetdata.loesung;

import com.fleetdata.model.Course;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;

/** Bonus: JSF-Controller für tags.xhtml. */
@Named
@RequestScoped
public class TagController {

    @Inject
    private TagDAO tagDAO;

    private Long courseId;
    private String tagName;
    private String searchTag;
    private List<Course> searchResult;

    public String add() {
        try {
            Tag tag = tagDAO.addTagToCourse(courseId, tagName);
            message(FacesMessage.SEVERITY_INFO, "Tag „" + tag.getName() + "“ zugeordnet");
            tagName = null;
        } catch (IllegalArgumentException e) {
            message(FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
        return null;
    }

    public String remove(Long courseId, Long tagId) {
        tagDAO.removeTagFromCourse(courseId, tagId);
        return null;
    }

    public String search() {
        searchResult = tagDAO.findCoursesByTag(searchTag);
        return null;
    }

    public List<Tag> getTags() { return tagDAO.findAllWithCourses(); }
    public List<Course> getCourses() { return tagDAO.findAllCourses(); }
    public List<Course> getSearchResult() { return searchResult; }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public String getTagName() { return tagName; }
    public void setTagName(String tagName) { this.tagName = tagName; }

    public String getSearchTag() { return searchTag; }
    public void setSearchTag(String searchTag) { this.searchTag = searchTag; }

    private static void message(FacesMessage.Severity severity, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, text, null));
    }
}
