package com.unisphere.service.soap;

import com.unisphere.business.StudentBusiness;
import com.unisphere.dao.StudentDAO;
import com.unisphere.model.student.Student;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UniStudentServiceTest {

    private UniStudentService soapService;

    @BeforeEach
    void setUp() {
        SoapTestStore store = new SoapTestStore();
        store.seedAdmin(100, "UNI-2026-999", "root-admin@unisphere.edu");
        soapService = new UniStudentServiceImpl(new StudentBusiness(store));
    }

    @Test
    void soapCrudFlowShouldWorkAndNeverExposePasswordHashInXml() throws Exception {
        Student input = new Student();
        input.setMatricule("UNI-2026-201");
        input.setFirstName("Rania");
        input.setLastName("Ayari");
        input.setEmail("rania.ayari@unisphere.edu");
        input.setMajor("Systèmes Distribués");
        input.setAcademicLevel("L3");
        input.setSemester(5);

        Student created = soapService.addStudent(input, "MonMotDePasse2026");
        assertEquals("STUDENT", created.getRole());

        // Vérifie la sérialisation JAXB produite pour SOAP : aucune trace de password_hash
        JAXBContext context = JAXBContext.newInstance(Student.class);
        Marshaller marshaller = context.createMarshaller();
        StringWriter writer = new StringWriter();
        marshaller.marshal(created, writer);
        String xmlOutput = writer.toString();

        assertFalse(xmlOutput.contains("password_hash"));
        assertFalse(xmlOutput.contains("passwordHash"));
        assertFalse(xmlOutput.contains("MonMotDePasse2026"));

        Student fetched = soapService.getStudentByMatricule("UNI-2026-201");
        assertEquals(created.getId(), fetched.getId());

        fetched.setSemester(6);
        Student updated = soapService.updateStudent(fetched);
        assertEquals(6, updated.getSemester());

        assertTrue(soapService.deactivateStudent(updated.getId()));
        assertTrue(soapService.listStudents(true).isEmpty());
        assertEquals(1, soapService.listStudents(false).size());
    }

    @Test
    void soapServiceShouldExcludeAdminAndThrowFaultOnInvalidOperations() {
        assertThrows(UniStudentFault.class, () -> soapService.getStudentById(100));
        assertThrows(UniStudentFault.class, () -> soapService.getStudentByMatricule("UNI-2026-999"));
        assertTrue(soapService.listStudents(false).isEmpty());
    }

    private static final class SoapTestStore implements StudentDAO {
        private final Map<Integer, Student> rows = new LinkedHashMap<>();
        private final AtomicInteger sequence = new AtomicInteger(1);

        void seedAdmin(int id, String matricule, String email) {
            rows.put(id, new Student(id, matricule, "Admin", "UniSphere", email,
                    "Admin", "ING3", 1, "ADMIN", true, null, null));
        }

        @Override
        public Student create(Student student, String passwordHash) {
            int id = sequence.getAndIncrement();
            Student copy = copy(student, id);
            rows.put(id, copy);
            return copy(copy, id);
        }

        @Override
        public Optional<Student> findStudentById(int id) {
            Student found = rows.get(id);
            if (found == null || !"STUDENT".equals(found.getRole())) {
                return Optional.empty();
            }
            return Optional.of(copy(found, found.getId()));
        }

        @Override
        public Optional<Student> findStudentByMatricule(String matricule) {
            return rows.values().stream()
                    .filter(s -> "STUDENT".equals(s.getRole()) && s.getMatricule().equals(matricule))
                    .map(s -> copy(s, s.getId()))
                    .findFirst();
        }

        @Override
        public List<Student> findAllStudents(boolean activeOnly) {
            List<Student> result = new ArrayList<>();
            for (Student s : rows.values()) {
                if ("STUDENT".equals(s.getRole()) && (!activeOnly || s.isActive())) {
                    result.add(copy(s, s.getId()));
                }
            }
            return result;
        }

        @Override
        public boolean updateStudent(Student student) {
            Student existing = rows.get(student.getId());
            if (existing == null || !"STUDENT".equals(existing.getRole())) {
                return false;
            }
            rows.put(student.getId(), copy(student, student.getId()));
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

        private Student copy(Student s, int id) {
            return new Student(id, s.getMatricule(), s.getFirstName(), s.getLastName(),
                    s.getEmail(), s.getMajor(), s.getAcademicLevel(), s.getSemester(),
                    s.getRole(), s.isActive(), s.getCreatedAt(), s.getUpdatedAt());
        }
    }
}
