package com.unisphere.business;

import com.unisphere.dao.JdbcStudentDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.model.student.Student;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Couche métier du module UniStudent.
 * Applique la validation des données, l'unicité matricule/email,
 * l'exclusion stricte des comptes ADMIN et le hachage sécurisé du mot de passe.
 */
public class StudentBusiness {

    public static final String ROLE_STUDENT = "STUDENT";

    private static final Set<String> ALLOWED_LEVELS = Set.of(
            "L1", "L2", "L3", "M1", "M2", "ING1", "ING2", "ING3"
    );
    private static final Pattern MATRICULE_PATTERN = Pattern.compile("^UNI-[0-9]{4}-[0-9]{3,5}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int PBKDF2_ITERATIONS = 65536;
    private static final int PBKDF2_KEY_LENGTH = 256;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final StudentDAO studentDAO;

    public StudentBusiness() {
        this(new JdbcStudentDAO());
    }

    public StudentBusiness(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    public Student addStudent(Student input, String rawPassword) {
        if (input == null) {
            throw new BusinessException("Les informations de l'étudiant sont obligatoires.");
        }
        ensureNoAdminRoleRequested(input.getRole());
        validatePassword(rawPassword);

        Student normalized = normalizeAndValidateFields(input, false);

        if (studentDAO.existsByMatricule(normalized.getMatricule(), null)) {
            throw new BusinessException("Un compte utilise déjà le matricule : " + normalized.getMatricule(), 409);
        }
        if (studentDAO.existsByEmail(normalized.getEmail(), null)) {
            throw new BusinessException("Un compte utilise déjà l'email : " + normalized.getEmail(), 409);
        }

        normalized.setRole(ROLE_STUDENT);
        normalized.setActive(true);

        String passwordHash = hashPassword(rawPassword);
        return studentDAO.create(normalized, passwordHash);
    }

    public Student getStudentById(int id) {
        if (id <= 0) {
            throw new BusinessException("L'identifiant étudiant doit être strictement positif.");
        }
        return studentDAO.findStudentById(id)
                .filter(this::isStudentAccount)
                .orElseThrow(() -> new BusinessException("Étudiant introuvable pour l'id : " + id, 404));
    }

    public Student getStudentByMatricule(String matricule) {
        String normalizedMatricule = requireNonBlank(matricule, "Le matricule est obligatoire.")
                .toUpperCase(Locale.ROOT);
        return studentDAO.findStudentByMatricule(normalizedMatricule)
                .filter(this::isStudentAccount)
                .orElseThrow(() -> new BusinessException("Étudiant introuvable pour le matricule : " + normalizedMatricule, 404));
    }

    public List<Student> listStudents(boolean activeOnly) {
        return studentDAO.findAllStudents(activeOnly).stream()
                .filter(this::isStudentAccount)
                .toList();
    }

    public Student updateStudent(Student input) {
        if (input == null || input.getId() == null || input.getId() <= 0) {
            throw new BusinessException("L'identifiant de l'étudiant à modifier est obligatoire.");
        }
        ensureNoAdminRoleRequested(input.getRole());

        Student existing = getStudentById(input.getId());
        Student normalized = normalizeAndValidateFields(input, true);

        if (studentDAO.existsByMatricule(normalized.getMatricule(), existing.getId())) {
            throw new BusinessException("Un autre compte utilise déjà le matricule : " + normalized.getMatricule(), 409);
        }
        if (studentDAO.existsByEmail(normalized.getEmail(), existing.getId())) {
            throw new BusinessException("Un autre compte utilise déjà l'email : " + normalized.getEmail(), 409);
        }

        normalized.setId(existing.getId());
        normalized.setRole(ROLE_STUDENT);
        normalized.setActive(existing.isActive());

        boolean updated = studentDAO.updateStudent(normalized);
        if (!updated) {
            throw new BusinessException("Impossible de mettre à jour l'étudiant id : " + existing.getId(), 404);
        }
        return getStudentById(existing.getId());
    }

    public boolean deactivateStudent(int id) {
        Student existing = getStudentById(id);
        if (!existing.isActive()) {
            return true;
        }
        return studentDAO.deactivateStudent(existing.getId());
    }

    private void ensureNoAdminRoleRequested(String requestedRole) {
        if (requestedRole != null && !requestedRole.isBlank()
                && !ROLE_STUDENT.equalsIgnoreCase(requestedRole.trim())) {
            throw new BusinessException("Seul le rôle STUDENT est autorisé dans UniStudent.", 403);
        }
    }

    private boolean isStudentAccount(Student student) {
        return student != null && ROLE_STUDENT.equalsIgnoreCase(student.getRole());
    }

    private Student normalizeAndValidateFields(Student input, boolean requireId) {
        String matricule = requireNonBlank(input.getMatricule(), "Le matricule est obligatoire.")
                .toUpperCase(Locale.ROOT);
        if (!MATRICULE_PATTERN.matcher(matricule).matches()) {
            throw new BusinessException("Format de matricule invalide (attendu : UNI-AAAA-NNN, ex: UNI-2026-001).");
        }

        String firstName = requireMinLength(input.getFirstName(), "Le prénom", 2, 80);
        String lastName = requireMinLength(input.getLastName(), "Le nom", 2, 80);

        String email = requireNonBlank(input.getEmail(), "L'email est obligatoire.")
                .toLowerCase(Locale.ROOT);
        if (email.length() > 150 || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new BusinessException("Format d'email invalide.");
        }

        String major = requireMinLength(input.getMajor(), "La filière", 2, 100);

        String academicLevel = requireNonBlank(input.getAcademicLevel(), "Le niveau académique est obligatoire.")
                .toUpperCase(Locale.ROOT);
        if (!ALLOWED_LEVELS.contains(academicLevel)) {
            throw new BusinessException("Niveau académique invalide. Valeurs autorisées : " + ALLOWED_LEVELS);
        }

        int semester = input.getSemester();
        if (semester < 1 || semester > 10) {
            throw new BusinessException("Le semestre doit être compris entre 1 et 10.");
        }

        Student sanitized = new Student();
        if (requireId) {
            sanitized.setId(input.getId());
        }
        sanitized.setMatricule(matricule);
        sanitized.setFirstName(firstName);
        sanitized.setLastName(lastName);
        sanitized.setEmail(email);
        sanitized.setMajor(major);
        sanitized.setAcademicLevel(academicLevel);
        sanitized.setSemester(semester);
        sanitized.setRole(ROLE_STUDENT);
        sanitized.setActive(input.isActive());
        return sanitized;
    }

    private void validatePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank() || rawPassword.length() < 6) {
            throw new BusinessException("Le mot de passe doit contenir au moins 6 caractères.");
        }
    }

    private String requireNonBlank(String value, String errorMessage) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(errorMessage);
        }
        return value.trim();
    }

    private String requireMinLength(String value, String label, int min, int max) {
        String trimmed = requireNonBlank(value, label + " est obligatoire.");
        if (trimmed.length() < min || trimmed.length() > max) {
            throw new BusinessException(label + " doit contenir entre " + min + " et " + max + " caractères.");
        }
        return trimmed;
    }

    private String hashPassword(String rawPassword) {
        byte[] salt = new byte[16];
        SECURE_RANDOM.nextBytes(salt);
        try {
            PBEKeySpec spec = new PBEKeySpec(rawPassword.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Erreur lors du chiffrement du mot de passe.", e);
        }
    }
}
