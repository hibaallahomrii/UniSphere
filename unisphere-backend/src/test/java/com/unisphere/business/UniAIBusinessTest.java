package com.unisphere.business;

import com.unisphere.ai.OpenRouterClient;
import com.unisphere.dao.CourseDAO;
import com.unisphere.dao.OfferDAO;
import com.unisphere.dao.ResourceDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.dao.StudyTaskDAO;
import com.unisphere.model.ai.AiAssistantResponse;
import com.unisphere.model.ai.AiRecommendation;
import com.unisphere.model.ai.AiStudyPlanItem;
import com.unisphere.model.ai.ContextualAiResponse;
import com.unisphere.model.career.InternshipOffer;
import com.unisphere.model.resources.PedagogicalResource;
import com.unisphere.model.student.Student;
import com.unisphere.model.study.Course;
import com.unisphere.model.study.StudyTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UniAIBusinessTest {

    private StudentDAO studentDAO;
    private CourseDAO courseDAO;
    private StudyTaskDAO taskDAO;
    private ResourceDAO resourceDAO;
    private OfferDAO offerDAO;
    private UniAIBusiness uniAI;

    @BeforeEach
    void setUp() {
        studentDAO = new StudentDAO() {
            @Override public Student create(Student s, String p) { return s; }
            @Override public Optional<Student> findStudentById(int id) {
                return id == 1
                        ? Optional.of(new Student(1, "UNI-2026-001", "Salma", "Benali", "salma@edu",
                        "Génie Logiciel", "ING3", 5, "STUDENT", true, null, null))
                        : Optional.empty();
            }
            @Override public Optional<Student> findStudentByMatricule(String m) { return Optional.empty(); }
            @Override public List<Student> findAllStudents(boolean a) { return List.of(); }
            @Override public boolean updateStudent(Student s) { return false; }
            @Override public boolean deactivateStudent(int id) { return false; }
            @Override public boolean existsByMatricule(String m, Integer ex) { return false; }
            @Override public boolean existsByEmail(String e, Integer ex) { return false; }
        };

        courseDAO = new CourseDAO() {
            @Override public Course create(Course c) { return c; }
            @Override public Optional<Course> findById(int id) { return Optional.empty(); }
            @Override public List<Course> findByStudentId(int sId) {
                return List.of(new Course(1, "SOA-301", "Architecture SOA XML SOAP REST", 5, 4, 1, null));
            }
            @Override public boolean update(Course c) { return false; }
            @Override public boolean delete(int id) { return false; }
        };

        taskDAO = new StudyTaskDAO() {
            @Override public StudyTask create(StudyTask t) { return t; }
            @Override public Optional<StudyTask> findById(int id) { return Optional.empty(); }
            @Override public List<StudyTask> findByStudentId(int sId, String s, String p, Integer c) {
                return List.of(
                        new StudyTask(1, "Réviser XPath et SOAP", "XML XSD",
                                LocalDate.now().plusDays(1).toString(), "HIGH", "IN_PROGRESS", 1, 1, null, null),
                        new StudyTask(2, "Lecture optionnelle", "Notes",
                                LocalDate.now().plusDays(15).toString(), "LOW", "TODO", 1, 1, null, null)
                );
            }
            @Override public boolean update(StudyTask t) { return false; }
            @Override public boolean updateStatus(int id, int sId, String st) { return false; }
            @Override public boolean delete(int id) { return false; }
        };

        resourceDAO = new ResourceDAO() {
            @Override public PedagogicalResource create(PedagogicalResource r) { return r; }
            @Override public Optional<PedagogicalResource> findById(int id) { return Optional.empty(); }
            @Override public List<PedagogicalResource> findAll(String t, String s, Integer sem, String q) {
                return List.of(new PedagogicalResource(1, "Guide XML XPath SOAP", "Cours SOA",
                        "COURS", "SOA", 5, "https://unisphere.edu/1", null, 1, "UNI-2026-001", "Salma", null));
            }
            @Override public boolean update(PedagogicalResource r) { return false; }
            @Override public boolean delete(int id) { return false; }
        };

        offerDAO = new OfferDAO() {
            @Override public List<InternshipOffer> findAll(String t, String s, String q) {
                return List.of(new InternshipOffer(1, "PFE SOA Java & XML", "TechNova",
                        "PFE", "Tunis", "Architecture SOA REST SOAP", "ING3", "2027-02-28", "OPEN", null));
            }
            @Override public Optional<InternshipOffer> findById(int id) { return Optional.empty(); }
        };

        uniAI = buildWithClient(new OpenRouterClient("", OpenRouterClient.DEFAULT_MODEL,
                OpenRouterClient.DEFAULT_BASE_URL, java.time.Duration.ofSeconds(10)));
    }

    private UniAIBusiness buildWithClient(OpenRouterClient client) {
        return new UniAIBusiness(studentDAO, courseDAO, taskDAO, resourceDAO, offerDAO, null, client);
    }

    @Test
    void shouldScoreStudyPlanRecommendationsAndAnswerQuestions() {
        List<AiStudyPlanItem> plan = uniAI.buildStudyPlan(1);
        assertEquals(2, plan.size());
        assertEquals("Réviser XPath et SOAP", plan.get(0).title());
        assertTrue(plan.get(0).urgencyScore() > plan.get(1).urgencyScore());

        List<AiRecommendation> recs = uniAI.getRecommendations(1);
        assertFalse(recs.isEmpty());
        assertTrue(recs.get(0).score() >= 50);

        AiAssistantResponse careerReply = uniAI.askAssistant(1, "Quels PFE ou stages me recommandes-tu ?");
        assertTrue(careerReply.answer().contains("Salma"));
        assertFalse(careerReply.highlights().isEmpty());

        AiAssistantResponse resReply = uniAI.askAssistant(1, "Quelles ressources XML ou cours réviser ?");
        assertTrue(resReply.answer().contains("Salma"));
        assertFalse(resReply.highlights().isEmpty());

        AiAssistantResponse planReply = uniAI.askAssistant(1, "Quel est mon plan du jour ?");
        assertTrue(planReply.answer().contains("Salma"));
        assertFalse(planReply.highlights().isEmpty());
    }

    @Test
    void contextualAssistantShouldBeTransparentWhenOpenRouterIsUnconfiguredAndReturnRealOutputWhenStubbed() {
        ContextualAiResponse unconfigured = uniAI.askContextualAssistant(1, "career", "Offre Vermeg", "Aide-moi sur mon CV");
        assertFalse(unconfigured.aiConfigured());
        assertFalse(unconfigured.modelAvailable());
        assertEquals("unconfigured", unconfigured.provider());
        assertEquals("", unconfigured.answer());
        assertNotNull(unconfigured.notice());
        assertTrue(unconfigured.notice().contains("OpenRouter"));
        assertTrue(unconfigured.notice().contains("n'est pas encore configuré"));

        OpenRouterClient stubClient = new OpenRouterClient("sk-test", "anthropic/claude-3.5-sonnet",
                OpenRouterClient.DEFAULT_BASE_URL, java.time.Duration.ofSeconds(10)) {
            @Override
            public CompletionResult askClaude(String systemPrompt, String userPrompt) {
                return new CompletionResult(true, true, getModel(),
                        "Mets en avant tes projets Java et React dès le premier paragraphe.", null);
            }
        };
        UniAIBusiness configuredAi = buildWithClient(stubClient);

        ContextualAiResponse configured = configuredAi.askContextualAssistant(1, "career", "PFE Vermeg", "Conseils candidature");
        assertTrue(configured.aiConfigured());
        assertTrue(configured.modelAvailable());
        assertEquals("openrouter", configured.provider());
        assertTrue(configured.answer().contains("Java et React"));

        OpenRouterClient unavailableStub = new OpenRouterClient("sk-test", "anthropic/claude-3.5-sonnet",
                OpenRouterClient.DEFAULT_BASE_URL, java.time.Duration.ofSeconds(10)) {
            @Override
            public CompletionResult askClaude(String systemPrompt, String userPrompt) {
                return new CompletionResult(true, false, getModel(), null,
                        "Le service OpenRouter est momentanément indisponible (code 503).");
            }
        };
        UniAIBusiness unavailableAi = buildWithClient(unavailableStub);
        ContextualAiResponse unavailable = unavailableAi.askContextualAssistant(1, "career", "PFE Vermeg", "Conseils");
        assertTrue(unavailable.aiConfigured());
        assertFalse(unavailable.modelAvailable());
        assertEquals("unavailable", unavailable.provider());
        assertEquals("", unavailable.answer());
        assertNotNull(unavailable.notice());
        assertTrue(unavailable.notice().contains("indisponible"));
    }
}
