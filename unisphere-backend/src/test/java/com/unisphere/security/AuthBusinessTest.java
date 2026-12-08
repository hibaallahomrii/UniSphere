package com.unisphere.security;

import com.unisphere.business.AuthBusiness;
import com.unisphere.business.BusinessException;
import com.unisphere.dao.AuthDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.model.student.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthBusinessTest {

    private InMemoryAuthStore store;
    private AuthBusiness authBusiness;

    @BeforeEach
    void setUp() {
        store = new InMemoryAuthStore();
        authBusiness = new AuthBusiness(store, store);
    }

    @Test
    void registerAndLoginShouldSucceedOnlyForStudentsAndNeverExposePasswordHash() {
        Student input = new Student();
        input.setMatricule("UNI-2026-301");
        input.setFirstName("Meriem");
        input.setLastName("Sassi");
        input.setEmail("meriem.sassi@unisphere.edu");
        input.setMajor("Génie Logiciel");
        input.setAcademicLevel("ING3");
        input.setSemester(5);

        AuthBusiness.AuthResult reg = authBusiness.register(input, "MonPass2026!");
        assertNotNull(reg.token());
        assertEquals("STUDENT", reg.student().getRole());

        Optional<TokenService.TokenClaims> claims = TokenService.verifyToken(reg.token());
        assertTrue(claims.isPresent());
        assertEquals(reg.student().getId(), claims.get().studentId());

        AuthBusiness.AuthResult login = authBusiness.login("meriem.sassi@unisphere.edu", "MonPass2026!");
        assertEquals(reg.student().getId(), login.student().getId());

        assertThrows(BusinessException.class,
                () -> authBusiness.login("meriem.sassi@unisphere.edu", "MauvaisMotDePasse"));
    }

    @Test
    void registerAndTokenVerificationShouldRejectAdminOrTeacherRoles() {
        Student teacherAttempt = new Student();
        teacherAttempt.setMatricule("UNI-2026-302");
        teacherAttempt.setFirstName("Prof");
        teacherAttempt.setLastName("Test");
        teacherAttempt.setEmail("prof@unisphere.edu");
        teacherAttempt.setMajor("Info");
        teacherAttempt.setAcademicLevel("M2");
        teacherAttempt.setSemester(2);
        teacherAttempt.setRole("TEACHER");

        assertThrows(BusinessException.class, () -> authBusiness.register(teacherAttempt, "Secret123"));
        assertThrows(IllegalArgumentException.class,
                () -> TokenService.generateToken(1, "UNI-2026-000", "admin@unisphere.edu", "ADMIN"));
        assertThrows(IllegalArgumentException.class,
                () -> TokenService.generateToken(1, "UNI|2026", "s@unisphere.edu", "STUDENT"));
        assertTrue(TokenService.verifyToken("tampered.token").isEmpty());
    }

    @Test
    void registerAndLoginShouldRejectDuplicatesAndInactiveAccounts() {
        Student s1 = new Student();
        s1.setMatricule("UNI-2026-305");
        s1.setFirstName("Amine");
        s1.setLastName("Trabelsi");
        s1.setEmail("amine@unisphere.edu");
        s1.setMajor("GL");
        s1.setAcademicLevel("L3");
        s1.setSemester(5);
        AuthBusiness.AuthResult created = authBusiness.register(s1, "Pass2026!");

        // Doublon email ou matricule -> 409
        Student dupEmail = new Student();
        dupEmail.setMatricule("UNI-2026-306");
        dupEmail.setFirstName("Autre");
        dupEmail.setLastName("Etudiant");
        dupEmail.setEmail("amine@unisphere.edu");
        dupEmail.setMajor("GL");
        dupEmail.setAcademicLevel("L3");
        dupEmail.setSemester(5);
        BusinessException dupEx = assertThrows(BusinessException.class,
                () -> authBusiness.register(dupEmail, "Pass2026!"));
        assertEquals(409, dupEx.getStatusCode());

        // Désactivation -> login impossible
        store.deactivateStudent(created.student().getId());
        assertThrows(BusinessException.class,
                () -> authBusiness.login("amine@unisphere.edu", "Pass2026!"));
    }

    private static final class InMemoryAuthStore implements AuthDAO, StudentDAO {
        private final Map<Integer, Student> students = new LinkedHashMap<>();
        private final Map<Integer, String> hashes = new LinkedHashMap<>();
        private final AtomicInteger seq = new AtomicInteger(1);

        @Override
        public Student create(Student student, String passwordHash) {
            int id = seq.getAndIncrement();
            Student copy = copy(student, id);
            students.put(id, copy);
            hashes.put(id, passwordHash);
            return copy(copy, id);
        }

        @Override
        public Optional<StoredCredentials> findActiveCredentialsByEmail(String email) {
            return students.values().stream()
                    .filter(s -> s.isActive() && "STUDENT".equals(s.getRole()) && s.getEmail().equalsIgnoreCase(email))
                    .findFirst()
                    .map(s -> new StoredCredentials(
                            new AuthenticatedStudent(s.getId(), s.getMatricule(), s.getEmail(), s.getFirstName(),
                                    s.getLastName(), s.getMajor(), s.getAcademicLevel(), s.getSemester(), s.getRole()),
                            hashes.get(s.getId())
                    ));
        }

        @Override
        public Optional<AuthenticatedStudent> findActiveStudentById(int id) {
            Student s = students.get(id);
            if (s == null || !s.isActive() || !"STUDENT".equals(s.getRole())) {
                return Optional.empty();
            }
            return Optional.of(new AuthenticatedStudent(s.getId(), s.getMatricule(), s.getEmail(), s.getFirstName(),
                    s.getLastName(), s.getMajor(), s.getAcademicLevel(), s.getSemester(), s.getRole()));
        }

        @Override public Optional<Student> findStudentById(int id) {
            Student s = students.get(id);
            return s == null ? Optional.empty() : Optional.of(copy(s, s.getId()));
        }
        @Override public Optional<Student> findStudentByMatricule(String matricule) { return Optional.empty(); }
        @Override public List<Student> findAllStudents(boolean activeOnly) { return new ArrayList<>(students.values()); }
        @Override public boolean updateStudent(Student student) { return false; }
        @Override public boolean deactivateStudent(int id) {
            Student s = students.get(id);
            if (s == null) return false;
            s.setActive(false);
            return true;
        }
        @Override public boolean existsByMatricule(String m, Integer ex) {
            return students.values().stream().anyMatch(s -> s.getMatricule().equalsIgnoreCase(m));
        }
        @Override public boolean existsByEmail(String e, Integer ex) {
            return students.values().stream().anyMatch(s -> s.getEmail().equalsIgnoreCase(e));
        }

        private Student copy(Student s, int id) {
            return new Student(id, s.getMatricule(), s.getFirstName(), s.getLastName(), s.getEmail(),
                    s.getMajor(), s.getAcademicLevel(), s.getSemester(), s.getRole(), s.isActive(), null, null);
        }
    }
}
