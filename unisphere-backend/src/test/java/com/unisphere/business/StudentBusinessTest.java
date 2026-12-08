package com.unisphere.business;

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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentBusinessTest {

    private LocalStudentStore store;
    private StudentBusiness business;

    @BeforeEach
    void setUp() {
        store = new LocalStudentStore();
        // Simule un compte ADMIN préexistant en base (comme dans seed.sql)
        store.seedAdmin(99, "UNI-2026-000", "admin@unisphere.edu");
        business = new StudentBusiness(store);
    }

    @Test
    void addStudentShouldPersistStudentWithHashedPasswordAndNeverExposeAdmin() {
        Student created = business.addStudent(buildStudent(null, "UNI-2026-101", "amel@unisphere.edu"), "secret123");

        assertNotNull(created.getId());
        assertEquals("STUDENT", created.getRole());
        assertTrue(created.isActive());
        assertNotNull(store.lastStoredHash);
        assertNotEquals("secret123", store.lastStoredHash);
        assertTrue(store.lastStoredHash.contains(":"));
    }

    @Test
    void addStudentShouldRejectAdminRoleRequest() {
        Student adminAttempt = buildStudent(null, "UNI-2026-102", "fakeadmin@unisphere.edu");
        adminAttempt.setRole("ADMIN");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> business.addStudent(adminAttempt, "secret123"));
        assertEquals(403, ex.getStatusCode());
    }

    @Test
    void addStudentShouldRejectDuplicateMatriculeOrEmailEvenAgainstExistingAdmin() {
        business.addStudent(buildStudent(null, "UNI-2026-101", "amel@unisphere.edu"), "secret123");

        assertThrows(BusinessException.class, () ->
                business.addStudent(buildStudent(null, "UNI-2026-101", "autre@unisphere.edu"), "secret123"));
        assertThrows(BusinessException.class, () ->
                business.addStudent(buildStudent(null, "UNI-2026-102", "amel@unisphere.edu"), "secret123"));
        assertThrows(BusinessException.class, () ->
                business.addStudent(buildStudent(null, "UNI-2026-103", "admin@unisphere.edu"), "secret123"));
    }

    @Test
    void consultationsShouldExcludeAdminAccounts() {
        Student s1 = business.addStudent(buildStudent(null, "UNI-2026-101", "amel@unisphere.edu"), "secret123");

        List<Student> all = business.listStudents(false);
        assertEquals(1, all.size());
        assertEquals(s1.getId(), all.get(0).getId());

        assertThrows(BusinessException.class, () -> business.getStudentById(99));
        assertThrows(BusinessException.class, () -> business.getStudentByMatricule("UNI-2026-000"));
    }

    @Test
    void updateStudentShouldAllowKeepingOwnEmailAndRejectCollisionWithOtherStudent() {
        Student s1 = business.addStudent(buildStudent(null, "UNI-2026-101", "amel@unisphere.edu"), "secret123");
        Student s2 = business.addStudent(buildStudent(null, "UNI-2026-102", "karim@unisphere.edu"), "secret123");

        // Conserve son propre matricule et email -> autorisé
        s1.setMajor("Cloud Computing");
        s1.setSemester(6);
        Student updated = business.updateStudent(s1);
        assertEquals("Cloud Computing", updated.getMajor());
        assertEquals(6, updated.getSemester());

        // Tente d'utiliser l'email de s2 -> rejeté
        s1.setEmail(s2.getEmail());
        assertThrows(BusinessException.class, () -> business.updateStudent(s1));

        // Tente d'utiliser le matricule de l'ADMIN -> rejeté
        s1.setEmail("amel@unisphere.edu");
        s1.setMatricule("UNI-2026-000");
        assertThrows(BusinessException.class, () -> business.updateStudent(s1));
    }

    @Test
    void deactivateStudentShouldMarkInactiveAndHideFromActiveList() {
        Student s1 = business.addStudent(buildStudent(null, "UNI-2026-101", "amel@unisphere.edu"), "secret123");
        assertTrue(business.deactivateStudent(s1.getId()));

        assertTrue(business.listStudents(true).isEmpty());
        assertEquals(1, business.listStudents(false).size());
        assertFalse(business.getStudentById(s1.getId()).isActive());
        assertThrows(BusinessException.class, () -> business.deactivateStudent(99));
    }

    private Student buildStudent(Integer id, String matricule, String email) {
        Student student = new Student();
        student.setId(id);
        student.setMatricule(matricule);
        student.setFirstName("Amel");
        student.setLastName("Gharbi");
        student.setEmail(email);
        student.setMajor("Génie Logiciel");
        student.setAcademicLevel("ING3");
        student.setSemester(5);
        return student;
    }

    private static final class LocalStudentStore implements StudentDAO {
        private final Map<Integer, Student> rows = new LinkedHashMap<>();
        private final AtomicInteger sequence = new AtomicInteger(1);
        private String lastStoredHash;

        void seedAdmin(int id, String matricule, String email) {
            rows.put(id, new Student(id, matricule, "Admin", "System", email,
                    "Administration", "ING3", 1, "ADMIN", true, null, null));
        }

        @Override
        public Student create(Student student, String passwordHash) {
            this.lastStoredHash = passwordHash;
            int id = sequence.getAndIncrement();
            Student saved = copyWithId(student, id);
            rows.put(id, saved);
            return copyWithId(saved, id);
        }

        @Override
        public Optional<Student> findStudentById(int id) {
            Student found = rows.get(id);
            if (found == null || !"STUDENT".equals(found.getRole())) {
                return Optional.empty();
            }
            return Optional.of(copyWithId(found, found.getId()));
        }

        @Override
        public Optional<Student> findStudentByMatricule(String matricule) {
            return rows.values().stream()
                    .filter(s -> "STUDENT".equals(s.getRole()) && s.getMatricule().equals(matricule))
                    .map(s -> copyWithId(s, s.getId()))
                    .findFirst();
        }

        @Override
        public List<Student> findAllStudents(boolean activeOnly) {
            List<Student> list = new ArrayList<>();
            for (Student s : rows.values()) {
                if ("STUDENT".equals(s.getRole()) && (!activeOnly || s.isActive())) {
                    list.add(copyWithId(s, s.getId()));
                }
            }
            return list;
        }

        @Override
        public boolean updateStudent(Student student) {
            Student existing = rows.get(student.getId());
            if (existing == null || !"STUDENT".equals(existing.getRole())) {
                return false;
            }
            rows.put(student.getId(), copyWithId(student, student.getId()));
            return true;
        }

        @Override
        public boolean deactivateStudent(int id) {
            Student existing = rows.get(id);
            if (existing == null || !"STUDENT".equals(existing.getRole())) {
                return false;
            }
            existing.setActive(false);
            return true;
        }

        @Override
        public boolean existsByMatricule(String matricule, Integer excludeId) {
            return rows.values().stream().anyMatch(s ->
                    s.getMatricule().equalsIgnoreCase(matricule)
                            && (excludeId == null || !excludeId.equals(s.getId())));
        }

        @Override
        public boolean existsByEmail(String email, Integer excludeId) {
            return rows.values().stream().anyMatch(s ->
                    s.getEmail().equalsIgnoreCase(email)
                            && (excludeId == null || !excludeId.equals(s.getId())));
        }

        private Student copyWithId(Student source, int id) {
            return new Student(
                    id,
                    source.getMatricule(),
                    source.getFirstName(),
                    source.getLastName(),
                    source.getEmail(),
                    source.getMajor(),
                    source.getAcademicLevel(),
                    source.getSemester(),
                    source.getRole(),
                    source.isActive(),
                    source.getCreatedAt(),
                    source.getUpdatedAt()
            );
        }
    }
}
