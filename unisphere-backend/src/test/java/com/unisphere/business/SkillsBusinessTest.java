package com.unisphere.business;

import com.unisphere.dao.SkillsDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.model.skills.SkillExchange;
import com.unisphere.model.skills.StudentSkill;
import com.unisphere.model.student.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkillsBusinessTest {

    private SkillsBusiness skillsBusiness;

    @BeforeEach
    void setUp() {
        SkillsDAO skillsDAO = new SkillsDAO() {
            final Map<Integer, StudentSkill> skills = new LinkedHashMap<>();
            final Map<Integer, SkillExchange> exchanges = new LinkedHashMap<>();
            final AtomicInteger skillSeq = new AtomicInteger(1);
            final AtomicInteger exchangeSeq = new AtomicInteger(1);

            @Override
            public List<StudentSkill> findSkills(String category, String direction, String level,
                                                 String availability, String query, Integer studentId) {
                return skills.values().stream()
                        .filter(s -> category == null || category.equalsIgnoreCase(s.getCategory()))
                        .filter(s -> direction == null || direction.equalsIgnoreCase(s.getDirection()))
                        .filter(s -> level == null || level.equalsIgnoreCase(s.getProficiencyLevel()))
                        .filter(s -> studentId == null || s.getStudentId() == studentId)
                        .filter(s -> query == null || query.isBlank()
                                || s.getSkillName().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))
                        .toList();
            }

            @Override
            public Optional<StudentSkill> findSkillById(int id) {
                return Optional.ofNullable(skills.get(id));
            }

            @Override
            public StudentSkill createSkill(StudentSkill skill) {
                int id = skillSeq.getAndIncrement();
                skill.setId(id);
                skills.put(id, skill);
                return skill;
            }

            @Override
            public boolean deleteSkill(int id) {
                return skills.remove(id) != null;
            }

            @Override
            public List<SkillExchange> findExchangesForStudent(int studentId) {
                return exchanges.values().stream()
                        .filter(e -> e.getRequesterId() == studentId || e.getProviderId() == studentId)
                        .toList();
            }

            @Override
            public Optional<SkillExchange> findExchangeById(int id) {
                return Optional.ofNullable(exchanges.get(id));
            }

            @Override
            public SkillExchange createExchange(SkillExchange exchange) {
                int id = exchangeSeq.getAndIncrement();
                exchange.setId(id);
                exchange.setStatus("PENDING");
                exchanges.put(id, exchange);
                return exchange;
            }

            @Override
            public boolean updateExchangeStatus(int id, String status) {
                SkillExchange ex = exchanges.get(id);
                if (ex == null) return false;
                ex.setStatus(status);
                return true;
            }

            @Override
            public boolean addExchangeReview(int id, int rating, String review) {
                SkillExchange ex = exchanges.get(id);
                if (ex == null) return false;
                ex.setRating(rating);
                ex.setReview(review);
                return true;
            }
        };

        StudentDAO studentDAO = new StudentDAO() {
            @Override public Student create(Student s, String p) { return s; }
            @Override public Optional<Student> findStudentById(int id) {
                if (id == 1) {
                    return Optional.of(new Student(1, "UNI-2026-001", "Salma", "Benali", "salma@edu",
                            "Génie Logiciel", "ING3", 5, "STUDENT", true, null, null));
                }
                if (id == 2) {
                    return Optional.of(new Student(2, "UNI-2026-002", "Youssef", "Khelifi", "youssef@edu",
                            "Design", "L3", 5, "STUDENT", true, null, null));
                }
                return Optional.empty();
            }
            @Override public Optional<Student> findStudentByMatricule(String m) { return Optional.empty(); }
            @Override public List<Student> findAllStudents(boolean a) { return List.of(); }
            @Override public boolean updateStudent(Student s) { return false; }
            @Override public boolean deactivateStudent(int id) { return false; }
            @Override public boolean existsByMatricule(String m, Integer ex) { return false; }
            @Override public boolean existsByEmail(String e, Integer ex) { return false; }
        };

        skillsBusiness = new SkillsBusiness(skillsDAO, studentDAO);
    }

    @Test
    void shouldPublishFilterExchangeAndReviewSkillsSafely() {
        StudentSkill javaSkill = new StudentSkill();
        javaSkill.setSkillName("Développement Java");
        javaSkill.setCategory("INFORMATIQUE");
        javaSkill.setDirection("OFFER");
        javaSkill.setProficiencyLevel("ADVANCED");
        javaSkill.setAvailability("Mardi 16h");
        StudentSkill created1 = skillsBusiness.createSkill(1, javaSkill);

        StudentSkill figmaSkill = new StudentSkill();
        figmaSkill.setSkillName("Prototypage Figma");
        figmaSkill.setCategory("CREATIVITE");
        figmaSkill.setDirection("OFFER");
        figmaSkill.setProficiencyLevel("ADVANCED");
        figmaSkill.setAvailability("Jeudi 14h");
        skillsBusiness.createSkill(2, figmaSkill);

        assertEquals(1, skillsBusiness.listSkills(1, "CREATIVITE", "OFFER", null, null, null).size());
        assertThrows(BusinessException.class, () -> skillsBusiness.deleteSkill(2, created1.getId()));

        assertThrows(BusinessException.class, () -> skillsBusiness.createExchange(
                1, 1, "Java", "Figma", "Auto-échange interdit test", "Demain"));

        SkillExchange ex = skillsBusiness.createExchange(
                1, 2, "Développement Java", "Prototypage Figma",
                "Bonjour Youssef, intéressée par un atelier Figma !", "Jeudi 15h"
        );
        assertEquals("PENDING", ex.getStatus());

        assertThrows(BusinessException.class,
                () -> skillsBusiness.updateExchangeStatus(1, ex.getId(), "ACCEPTED"));
        assertThrows(BusinessException.class,
                () -> skillsBusiness.reviewExchange(1, ex.getId(), 5, "Pas encore fini"));

        SkillExchange accepted = skillsBusiness.updateExchangeStatus(2, ex.getId(), "ACCEPTED");
        assertEquals("ACCEPTED", accepted.getStatus());

        SkillExchange completed = skillsBusiness.updateExchangeStatus(1, ex.getId(), "COMPLETED");
        assertEquals("COMPLETED", completed.getStatus());

        SkillExchange reviewed = skillsBusiness.reviewExchange(1, ex.getId(), 5, "Excellent accompagnement Figma !");
        assertEquals(5, reviewed.getRating());

        assertThrows(BusinessException.class,
                () -> skillsBusiness.reviewExchange(1, ex.getId(), 4, "Double avis interdit"));

        Map<String, Object> peerProfile = skillsBusiness.getPeerProfile(1, 2);
        assertEquals("Youssef", peerProfile.get("firstName"));
        assertTrue((double) peerProfile.get("averageRating") >= 5.0);
    }
}
