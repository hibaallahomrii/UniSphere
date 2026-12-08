package com.unisphere.model.skills;

/**
 * Compétence proposée ou recherchée par un étudiant dans le module UniSkills.
 */
public class StudentSkill {

    private Integer id;
    private int studentId;
    private String studentName;
    private String studentMatricule;
    private String studentMajor;
    private String studentLevel;
    private String skillName;
    private String category;
    private String direction;
    private String proficiencyLevel;
    private String availability;
    private String description;
    private String createdAt;

    public StudentSkill() {
    }

    public StudentSkill(
            Integer id,
            int studentId,
            String studentName,
            String studentMatricule,
            String studentMajor,
            String studentLevel,
            String skillName,
            String category,
            String direction,
            String proficiencyLevel,
            String availability,
            String description,
            String createdAt
    ) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentMatricule = studentMatricule;
        this.studentMajor = studentMajor;
        this.studentLevel = studentLevel;
        this.skillName = skillName;
        this.category = category;
        this.direction = direction;
        this.proficiencyLevel = proficiencyLevel;
        this.availability = availability;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getStudentMatricule() { return studentMatricule; }
    public void setStudentMatricule(String studentMatricule) { this.studentMatricule = studentMatricule; }
    public String getStudentMajor() { return studentMajor; }
    public void setStudentMajor(String studentMajor) { this.studentMajor = studentMajor; }
    public String getStudentLevel() { return studentLevel; }
    public void setStudentLevel(String studentLevel) { this.studentLevel = studentLevel; }
    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }
    public String getProficiencyLevel() { return proficiencyLevel; }
    public void setProficiencyLevel(String proficiencyLevel) { this.proficiencyLevel = proficiencyLevel; }
    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
