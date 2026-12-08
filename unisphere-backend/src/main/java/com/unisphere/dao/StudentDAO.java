package com.unisphere.dao;

import com.unisphere.model.student.Student;

import java.util.List;
import java.util.Optional;

/**
 * Contrat d'accès aux données pour le module UniStudent.
 * Les opérations de consultation, mise à jour et désactivation ciblent
 * exclusivement les comptes de rôle STUDENT.
 */
public interface StudentDAO {

    Student create(Student student, String passwordHash);

    Optional<Student> findStudentById(int id);

    Optional<Student> findStudentByMatricule(String matricule);

    List<Student> findAllStudents(boolean activeOnly);

    boolean updateStudent(Student student);

    boolean deactivateStudent(int id);

    boolean existsByMatricule(String matricule, Integer excludeId);

    boolean existsByEmail(String email, Integer excludeId);
}
