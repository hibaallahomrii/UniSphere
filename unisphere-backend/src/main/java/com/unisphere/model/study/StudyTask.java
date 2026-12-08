package com.unisphere.model.study;

/**
 * Représente une tâche ou révision d'un étudiant dans le module UniStudy.
 */
public class StudyTask {

    private Integer id;
    private String title;
    private String description;
    private String dueDate;
    private String priority;
    private String status;
    private Integer courseId;
    private int studentId;
    private String createdAt;
    private String updatedAt;

    public StudyTask() {
    }

    public StudyTask(
            Integer id,
            String title,
            String description,
            String dueDate,
            String priority,
            String status,
            Integer courseId,
            int studentId,
            String createdAt,
            String updatedAt
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = status;
        this.courseId = courseId;
        this.studentId = studentId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
