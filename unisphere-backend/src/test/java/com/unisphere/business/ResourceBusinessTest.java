package com.unisphere.business;

import com.unisphere.dao.ResourceDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.model.resources.PedagogicalResource;
import com.unisphere.model.student.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourceBusinessTest {

    private ResourceBusiness business;

    @BeforeEach
    void setUp() {
        InMemoryResourceDAO resourceDAO = new InMemoryResourceDAO();
        InMemoryStudentDAO studentDAO = new InMemoryStudentDAO();
        studentDAO.put(1);
        studentDAO.put(2);
        business = new ResourceBusiness(resourceDAO, studentDAO);
    }

    @Test
    void shouldCreateExportValidateXsdAndQueryXPathWithOwnershipProtection() {
        PedagogicalResource input = new PedagogicalResource();
        input.setTitle("Cours XML & XPath Avancé");
        input.setDescription("Support complet pour mini-projet SOA");
        input.setResourceType("COURS");
        input.setSubject("SOA");
        input.setSemester(5);
        input.setResourceUrl("https://unisphere.edu/docs/soa-xpath.pdf");

        PedagogicalResource created = business.createResource(1, input);
        assertEquals("UNI-2026-001", created.getAuthorMatricule());

        // Étudiant 2 ne peut pas supprimer la ressource de l'étudiant 1
        assertThrows(BusinessException.class, () -> business.deleteResource(2, created.getId()));

        String exportedXml = business.exportCatalogXml();
        assertTrue(business.validateCatalogXml(exportedXml).isEmpty());

        List<String> titles = business.searchByXPath(exportedXml, "//r:resource[@type='COURS']/r:title");
        assertEquals(List.of("Cours XML & XPath Avancé"), titles);

        // Support des requêtes XPath scalaires (count, string)
        assertEquals(List.of("1"), business.searchByXPath(exportedXml, "count(//r:resource)"));
        assertEquals(List.of("SOA"), business.searchByXPath(exportedXml, "string(//r:resource[1]/r:subject)"));

        // Modification par l'auteur vs refus pour un autre étudiant (403)
        PedagogicalResource updateInput = new PedagogicalResource();
        updateInput.setTitle("Cours XML, XSD & XPath v2");
        updateInput.setDescription("Version enrichie");
        updateInput.setResourceType("COURS");
        updateInput.setSubject("SOA");
        updateInput.setSemester(5);
        updateInput.setResourceUrl("https://unisphere.edu/docs/soa-xpath-v2.pdf");
        PedagogicalResource updated = business.updateResource(1, created.getId(), updateInput);
        assertEquals("Cours XML, XSD & XPath v2", updated.getTitle());

        BusinessException forbiddenEdit = assertThrows(BusinessException.class,
                () -> business.updateResource(2, created.getId(), updateInput));
        assertEquals(403, forbiddenEdit.getStatusCode());

        assertFalse(business.validateCatalogXml("<resourcesCatalog xmlns=\"http://unisphere.com/xml/resources\"><bad/></resourcesCatalog>").isEmpty());
    }

    private static final class InMemoryResourceDAO implements ResourceDAO {
        private final Map<Integer, PedagogicalResource> map = new LinkedHashMap<>();
        private final AtomicInteger seq = new AtomicInteger(1);

        @Override public PedagogicalResource create(PedagogicalResource r) {
            int id = seq.getAndIncrement();
            PedagogicalResource copy = new PedagogicalResource(id, r.getTitle(), r.getDescription(), r.getResourceType(),
                    r.getSubject(), r.getSemester(), r.getResourceUrl(), r.getXmlMetadata(), r.getAuthorId(),
                    r.getAuthorMatricule(), "Salma Benali", null);
            map.put(id, copy);
            return copy;
        }
        @Override public Optional<PedagogicalResource> findById(int id) { return Optional.ofNullable(map.get(id)); }
        @Override public List<PedagogicalResource> findAll(String t, String s, Integer sem, String q) {
            return List.copyOf(map.values());
        }
        @Override public boolean update(PedagogicalResource r) { map.put(r.getId(), r); return true; }
        @Override public boolean delete(int id) { return map.remove(id) != null; }
    }

    private static final class InMemoryStudentDAO implements StudentDAO {
        private final Map<Integer, Student> map = new LinkedHashMap<>();
        void put(int id) {
            map.put(id, new Student(id, "UNI-2026-00" + id, "Salma", "Benali", "s" + id + "@edu",
                    "GL", "ING3", 5, "STUDENT", true, null, null));
        }
        @Override public Student create(Student s, String p) { return s; }
        @Override public Optional<Student> findStudentById(int id) { return Optional.ofNullable(map.get(id)); }
        @Override public Optional<Student> findStudentByMatricule(String m) { return Optional.empty(); }
        @Override public List<Student> findAllStudents(boolean a) { return List.of(); }
        @Override public boolean updateStudent(Student s) { return false; }
        @Override public boolean deactivateStudent(int id) { return false; }
        @Override public boolean existsByMatricule(String m, Integer ex) { return false; }
        @Override public boolean existsByEmail(String e, Integer ex) { return false; }
    }
}
