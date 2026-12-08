package com.unisphere.model.study;

/**
 * Représente une matière suivie par un étudiant dans le module UniStudy.
 */
public class Course {

    private Integer id;
    private String code;
    private String title;
    private int semester;
    private int credits;
    private int studentId;
    private String createdAt;

    public Course() {
    }

    public Course(Integer id, String code, String title, int semester, int credits, int studentId, String createdAt) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.semester = semester;
        this.credits = credits;
        this.studentId = studentId;
        this.createdAt = createdAt;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
