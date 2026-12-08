package com.unisphere.business;

import com.unisphere.dao.CampusDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.model.campus.CampusAnnouncement;
import com.unisphere.model.campus.CampusEvent;
import com.unisphere.model.campus.CampusServiceItem;
import com.unisphere.model.student.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CampusBusinessTest {

    private CampusBusiness campusBusiness;
    private InMemoryCampusDAO campusDAO;

    @BeforeEach
    void setUp() {
        campusDAO = new InMemoryCampusDAO();
        InMemoryStudentDAO studentDAO = new InMemoryStudentDAO();
        studentDAO.put(1, "STUDENT", true);
        studentDAO.put(2, "STUDENT", true);
        studentDAO.put(3, "STUDENT", false);
        studentDAO.put(99, "ADMIN", true);
        campusBusiness = new CampusBusiness(campusDAO, studentDAO);
    }

    @Test
    void shouldListAnnouncementsServicesAndManageEventRegistrationCapacity() {
        assertEquals(1, campusBusiness.listAnnouncements(1).size());
        assertEquals(1, campusBusiness.listServices(1).size());

        List<CampusEvent> events = campusBusiness.listEvents(1);
        assertEquals(2, events.size());

        CampusEvent registered = campusBusiness.registerForEvent(1, 1);
        assertTrue(registered.registeredByMe());
        assertEquals(1, registered.registeredCount());

        // Idempotence si déjà inscrit
        CampusEvent idempotent = campusBusiness.registerForEvent(1, 1);
        assertEquals(1, idempotent.registeredCount());

        // Capacité = 1 sur l'événement 1 : un 2e étudiant doit recevoir 409
        BusinessException fullEx = assertThrows(BusinessException.class,
                () -> campusBusiness.registerForEvent(2, 1));
        assertEquals(409, fullEx.getStatusCode());

        // Désinscription libère la place
        CampusEvent unregistered = campusBusiness.unregisterFromEvent(1, 1);
        assertFalse(unregistered.registeredByMe());
        assertEquals(0, unregistered.registeredCount());

        CampusEvent nowRegistered = campusBusiness.registerForEvent(2, 1);
        assertTrue(nowRegistered.registeredByMe());
        assertEquals(1, nowRegistered.registeredCount());
    }

    @Test
    void shouldRejectNonExistentEventAndInactiveOrAdminStudents() {
        BusinessException notFound = assertThrows(BusinessException.class,
                () -> campusBusiness.registerForEvent(1, 999));
        assertEquals(404, notFound.getStatusCode());

        BusinessException inactiveEx = assertThrows(BusinessException.class,
                () -> campusBusiness.listEvents(3));
        assertEquals(403, inactiveEx.getStatusCode());

        BusinessException adminEx = assertThrows(BusinessException.class,
                () -> campusBusiness.listAnnouncements(99));
        assertEquals(403, adminEx.getStatusCode());
    }

    private static final class InMemoryCampusDAO implements CampusDAO {
        private final List<CampusAnnouncement> announcements = List.of(
                new CampusAnnouncement(1, "Soutenance SOA", "Planning publié.", "ACADEMIQUE", "2026-12-01T10:00:00Z")
        );
        private final List<CampusServiceItem> services = List.of(
                new CampusServiceItem(1, "Bibliothèque", "Ressources", "Bât A", "08:00-19:00", "biblio@edu", "Prêt")
        );
        private final Map<Integer, CampusEvent> baseEvents = Map.of(
                1, new CampusEvent(1, "Atelier IA", "2026-12-22T14:00:00Z", "Salle C1", "Tech", 1, "Atelier", 0, false),
                2, new CampusEvent(2, "Forum PFE", "2027-01-15T09:30:00Z", "Hall", "Carrière", 50, "Forum", 0, false)
        );
        private final Map<Integer, Set<Integer>> registrations = new LinkedHashMap<>();

        @Override public List<CampusAnnouncement> findAllAnnouncements() { return announcements; }
        @Override public List<CampusServiceItem> findAllServices() { return services; }
        @Override public List<CampusEvent> findAllEvents(int studentId) {
            return baseEvents.keySet().stream().sorted()
                    .map(id -> findEventById(id, studentId).orElseThrow())
                    .toList();
        }
        @Override public Optional<CampusEvent> findEventById(int eventId, int studentId) {
            CampusEvent base = baseEvents.get(eventId);
            if (base == null) return Optional.empty();
            Set<Integer> regs = registrations.getOrDefault(eventId, Set.of());
            return Optional.of(new CampusEvent(base.id(), base.title(), base.eventDate(), base.location(),
                    base.category(), base.capacity(), base.description(), regs.size(), regs.contains(studentId)));
        }
        @Override public boolean registerForEvent(int eventId, int studentId) {
            return registrations.computeIfAbsent(eventId, k -> new LinkedHashSet<>()).add(studentId);
        }
        @Override public boolean unregisterFromEvent(int eventId, int studentId) {
            return registrations.getOrDefault(eventId, Set.of()).remove(studentId);
        }
    }

    private static final class InMemoryStudentDAO implements StudentDAO {
        private final Map<Integer, Student> map = new LinkedHashMap<>();
        void put(int id, String role, boolean active) {
            map.put(id, new Student(id, "UNI-2026-00" + id, "User", "#" + id, "u" + id + "@edu",
                    "GL", "ING3", 5, role, active, null, null));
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
