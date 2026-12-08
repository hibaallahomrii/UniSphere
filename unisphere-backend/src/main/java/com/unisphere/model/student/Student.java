package com.unisphere.model.student;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Représentation d'un étudiant UniSphere exposée par le service SOAP UniStudent.
 * Ne contient volontairement aucun champ passwordHash afin d'éviter toute fuite.
 */
@XmlRootElement(name = "student")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(
        name = "Student",
        propOrder = {
                "id",
                "matricule",
                "firstName",
                "lastName",
                "email",
                "major",
                "academicLevel",
                "semester",
                "role",
                "active",
                "createdAt",
                "updatedAt"
        }
)
public class Student {

    private Integer id;
    private String matricule;
    private String firstName;
    private String lastName;
    private String email;
    private String major;
    private String academicLevel;
    private int semester;
    private String role;
    private boolean active;
    private String createdAt;
    private String updatedAt;

    public Student() {
    }

    public Student(
            Integer id,
            String matricule,
            String firstName,
            String lastName,
            String email,
            String major,
            String academicLevel,
            int semester,
            String role,
            boolean active,
            String createdAt,
            String updatedAt
    ) {
        this.id = id;
        this.matricule = matricule;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.major = major;
        this.academicLevel = academicLevel;
        this.semester = semester;
        this.role = role;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getAcademicLevel() {
        return academicLevel;
    }

    public void setAcademicLevel(String academicLevel) {
        this.academicLevel = academicLevel;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
