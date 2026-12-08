package com.unisphere.business;

import com.unisphere.dao.ApplicationDAO;
import com.unisphere.dao.OfferDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.model.career.InternshipOffer;
import com.unisphere.model.career.JobApplication;
import com.unisphere.model.student.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CareerBusinessTest {

    private CareerBusiness careerBusiness;

    @BeforeEach
    void setUp() {
        OfferDAO offerDAO = new OfferDAO() {
            final InternshipOffer openOffer = new InternshipOffer(1, "PFE Java & React", "TechNova",
                    "PFE", "Tunis", "Desc", "ING3", "2027-02-28", "OPEN", null);
            final InternshipOffer closedOffer = new InternshipOffer(2, "Stage fermé", "OldCorp",
                    "STAGE", "Sfax", "Desc", "L3", "2025-01-01", "CLOSED", null);

            @Override public List<InternshipOffer> findAll(String t, String s, String q) { return List.of(openOffer, closedOffer); }
            @Override public Optional<InternshipOffer> findById(int id) {
                return id == 1 ? Optional.of(openOffer) : (id == 2 ? Optional.of(closedOffer) : Optional.empty());
            }
        };

        ApplicationDAO appDAO = new ApplicationDAO() {
            final Map<Integer, JobApplication> map = new LinkedHashMap<>();
            final AtomicInteger seq = new AtomicInteger(1);

            @Override public JobApplication create(int studentId, int offerId, String status, String note) {
                int id = seq.getAndIncrement();
                JobApplication app = new JobApplication(id, studentId, offerId, "PFE Java & React",
                        "TechNova", "PFE", status, note, null);
                map.put(id, app);
                return app;
            }
            @Override public Optional<JobApplication> findById(int id) { return Optional.ofNullable(map.get(id)); }
            @Override public List<JobApplication> findByStudentId(int sId) {
                return map.values().stream().filter(a -> a.getStudentId() == sId).toList();
            }
            @Override public boolean existsByStudentAndOffer(int sId, int oId) {
                return map.values().stream().anyMatch(a -> a.getStudentId() == sId && a.getOfferId() == oId);
            }
            @Override public boolean delete(int id) { return map.remove(id) != null; }
        };

        StudentDAO studentDAO = new StudentDAO() {
            @Override public Student create(Student s, String p) { return s; }
            @Override public Optional<Student> findStudentById(int id) {
                if (id != 1 && id != 2) return Optional.empty();
                return Optional.of(new Student(id, "UNI-2026-00" + id, "Salma", "Benali", "s" + id + "@edu",
                        "GL", "ING3", 5, "STUDENT", true, null, null));
            }
            @Override public Optional<Student> findStudentByMatricule(String m) { return Optional.empty(); }
            @Override public List<Student> findAllStudents(boolean a) { return List.of(); }
            @Override public boolean updateStudent(Student s) { return false; }
            @Override public boolean deactivateStudent(int id) { return false; }
            @Override public boolean existsByMatricule(String m, Integer ex) { return false; }
            @Override public boolean existsByEmail(String e, Integer ex) { return false; }
        };

        careerBusiness = new CareerBusiness(offerDAO, appDAO, studentDAO);
    }

    @Test
    void shouldFilterOffersByMultipleCriteria() {
        List<InternshipOffer> tunisPfe = careerBusiness.listOffers(
                1, "PFE", "PFE", null, "Tunis", "ING3", "Tech", "OPEN", null, "company_asc"
        );
        assertEquals(1, tunisPfe.size());
        assertEquals("TechNova", tunisPfe.get(0).getCompanyName());

        List<InternshipOffer> none = careerBusiness.listOffers(
                1, null, null, null, "Sousse", null, null, null, null, null
        );
        assertEquals(0, none.size());
    }

    @Test
    void shouldApplyAndPreventDuplicateClosedAndOtherStudentWithdrawal() {
        JobApplication app = careerBusiness.apply(1, 1, "Très motivée par ce sujet PFE SOA.");
        assertEquals("VALIDATED", app.getStatus());

        assertThrows(BusinessException.class, () -> careerBusiness.apply(1, 1, "Doublon de candidature."));
        assertThrows(BusinessException.class, () -> careerBusiness.apply(1, 2, "Offre fermée test."));
        assertThrows(BusinessException.class, () -> careerBusiness.withdrawApplication(2, app.getId()));

        careerBusiness.withdrawApplication(1, app.getId());
        assertEquals(0, careerBusiness.listMyApplications(1).size());
    }
}
