package com.unisphere.business;

import com.unisphere.dao.AuthDAO;
import com.unisphere.dao.JdbcAuthDAO;
import com.unisphere.dao.JdbcStudentDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.model.student.Student;
import com.unisphere.security.AuthenticatedStudent;
import com.unisphere.security.PasswordHasher;
import com.unisphere.security.TokenService;

import java.util.Locale;

/**
 * Gère l'inscription et la connexion des étudiants uniquement.
 * Aucun compte ADMIN ou TEACHER ne peut s'inscrire ou se connecter ici.
 */
public class AuthBusiness {

    private final AuthDAO authDAO;
    private final StudentDAO studentDAO;
    private final StudentBusiness studentBusiness;

    public AuthBusiness() {
        this(new JdbcAuthDAO(), new JdbcStudentDAO());
    }

    public AuthBusiness(AuthDAO authDAO, StudentDAO studentDAO) {
        this.authDAO = authDAO;
        this.studentDAO = studentDAO;
        this.studentBusiness = new StudentBusiness(studentDAO);
    }

    public record AuthResult(String token, Student student) {
    }

    public AuthResult register(Student input, String rawPassword) {
        if (input == null) {
            throw new BusinessException("Les informations d'inscription sont obligatoires.");
        }
        if (input.getRole() != null && !input.getRole().isBlank()
                && !"STUDENT".equalsIgnoreCase(input.getRole().trim())) {
            throw new BusinessException("Seule l'inscription en tant qu'étudiant (STUDENT) est autorisée.", 403);
        }
        Student created = studentBusiness.addStudent(input, rawPassword);
        String token = TokenService.generateToken(
                created.getId(), created.getMatricule(), created.getEmail(), created.getRole());
        return new AuthResult(token, created);
    }

    public AuthResult login(String email, String rawPassword) {
        if (email == null || email.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new BusinessException("Email et mot de passe obligatoires.", 400);
        }
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        AuthDAO.StoredCredentials creds = authDAO.findActiveCredentialsByEmail(normalizedEmail)
                .orElseThrow(() -> new BusinessException("Identifiants invalides ou compte non autorisé.", 401));

        AuthenticatedStudent principal = creds.student();
        if (!"STUDENT".equalsIgnoreCase(principal.role())
                || !PasswordHasher.verify(rawPassword, creds.passwordHash())) {
            throw new BusinessException("Identifiants invalides ou compte non autorisé.", 401);
        }

        Student student = studentDAO.findStudentById(principal.id())
                .orElseThrow(() -> new BusinessException("Compte étudiant introuvable.", 401));
        String token = TokenService.generateToken(
                student.getId(), student.getMatricule(), student.getEmail(), student.getRole());
        return new AuthResult(token, student);
    }
}
