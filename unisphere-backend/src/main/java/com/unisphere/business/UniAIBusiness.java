package com.unisphere.business;

import com.unisphere.ai.OpenRouterClient;
import com.unisphere.dao.CourseDAO;
import com.unisphere.dao.JdbcCourseDAO;
import com.unisphere.dao.JdbcOfferDAO;
import com.unisphere.dao.JdbcResourceDAO;
import com.unisphere.dao.JdbcSkillsDAO;
import com.unisphere.dao.JdbcStudentDAO;
import com.unisphere.dao.JdbcStudyTaskDAO;
import com.unisphere.dao.OfferDAO;
import com.unisphere.dao.ResourceDAO;
import com.unisphere.dao.SkillsDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.dao.StudyTaskDAO;
import com.unisphere.model.ai.AiAssistantResponse;
import com.unisphere.model.ai.AiRecommendation;
import com.unisphere.model.ai.AiStudyPlanItem;
import com.unisphere.model.ai.ContextualAiResponse;
import com.unisphere.model.career.InternshipOffer;
import com.unisphere.model.resources.PedagogicalResource;
import com.unisphere.model.skills.StudentSkill;
import com.unisphere.model.student.Student;
import com.unisphere.model.study.Course;
import com.unisphere.model.study.StudyTask;

import java.text.Normalizer;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Moteur d'intelligence artificielle et d'assistance contextuelle UniSphere.
 * Combine scoring local déterministe (planification d'étude, recommandations)
 * et passerelle OpenRouter/Claude strictement contextualisée par module.
 */
public class UniAIBusiness {

    private static final Set<String> STOP_WORDS = Set.of(
            "de", "du", "des", "le", "la", "les", "un", "une", "et", "en", "pour", "avec", "sur", "dans", "par", "au"
    );
    private static final int RATE_LIMIT_MAX_REQUESTS = 20;
    private static final long RATE_LIMIT_WINDOW_SECONDS = 300;

    private final StudentDAO studentDAO;
    private final CourseDAO courseDAO;
    private final StudyTaskDAO taskDAO;
    private final ResourceDAO resourceDAO;
    private final OfferDAO offerDAO;
    private final SkillsDAO skillsDAO;
    private final OpenRouterClient openRouterClient;
    private final Map<Integer, Deque<Instant>> rateLimitWindows = new ConcurrentHashMap<>();

    public UniAIBusiness() {
        this(new JdbcStudentDAO(), new JdbcCourseDAO(), new JdbcStudyTaskDAO(),
                new JdbcResourceDAO(), new JdbcOfferDAO(), new JdbcSkillsDAO(), new OpenRouterClient());
    }

    public UniAIBusiness(
            StudentDAO studentDAO,
            CourseDAO courseDAO,
            StudyTaskDAO taskDAO,
            ResourceDAO resourceDAO,
            OfferDAO offerDAO
    ) {
        this(studentDAO, courseDAO, taskDAO, resourceDAO, offerDAO, null, new OpenRouterClient());
    }

    public UniAIBusiness(
            StudentDAO studentDAO,
            CourseDAO courseDAO,
            StudyTaskDAO taskDAO,
            ResourceDAO resourceDAO,
            OfferDAO offerDAO,
            SkillsDAO skillsDAO,
            OpenRouterClient openRouterClient
    ) {
        this.studentDAO = studentDAO;
        this.courseDAO = courseDAO;
        this.taskDAO = taskDAO;
        this.resourceDAO = resourceDAO;
        this.offerDAO = offerDAO;
        this.skillsDAO = skillsDAO;
        this.openRouterClient = openRouterClient == null ? new OpenRouterClient() : openRouterClient;
    }

    public List<AiRecommendation> getRecommendations(int studentId) {
        Student student = requireActiveStudent(studentId);
        List<Course> courses = courseDAO.findByStudentId(studentId);
        List<StudyTask> tasks = taskDAO.findByStudentId(studentId, null, null, null);
        List<PedagogicalResource> resources = resourceDAO.findAll(null, null, null, null);
        List<InternshipOffer> offers = offerDAO.findAll(null, "OPEN", null);

        StringBuilder profileCorpus = new StringBuilder();
        profileCorpus.append(student.getMajor()).append(' ')
                .append(student.getAcademicLevel()).append(' ');
        for (Course c : courses) {
            profileCorpus.append(c.getTitle()).append(' ').append(c.getCode()).append(' ');
        }
        for (StudyTask t : tasks) {
            if (!"DONE".equals(t.getStatus())) {
                profileCorpus.append(t.getTitle()).append(' ').append(t.getDescription()).append(' ');
            }
        }
        Map<String, Double> profileVec = toTfVector(profileCorpus.toString());

        List<AiRecommendation> recommendations = new ArrayList<>();

        for (PedagogicalResource res : resources) {
            double sim = cosineSimilarity(profileVec, toTfVector(
                    res.getTitle() + " " + res.getSubject() + " " + res.getDescription() + " " + res.getResourceType()));
            int semesterBonus = res.getSemester() == student.getSemester() ? 20 : 0;
            int score = Math.min(99, Math.max(25, (int) Math.round(sim * 80) + semesterBonus));
            String reason = res.getSemester() == student.getSemester()
                    ? "Adapté à votre semestre S" + student.getSemester() + " et à vos matières."
                    : "Pertinent par similarité sémantique avec vos cours.";
            recommendations.add(new AiRecommendation(
                    "RESOURCE",
                    res.getId() == null ? 0 : res.getId(),
                    res.getTitle(),
                    res.getResourceType() + " • " + res.getSubject() + " (S" + res.getSemester() + ")",
                    score,
                    reason
            ));
        }

        for (InternshipOffer offer : offers) {
            double sim = cosineSimilarity(profileVec, toTfVector(
                    offer.getTitle() + " " + offer.getDescription() + " " + offer.getOfferType() + " " + offer.getRequiredLevel()));
            int levelBonus = student.getAcademicLevel().equalsIgnoreCase(offer.getRequiredLevel()) ? 30 : 5;
            int score = Math.min(99, Math.max(30, (int) Math.round(sim * 70) + levelBonus));
            String reason = student.getAcademicLevel().equalsIgnoreCase(offer.getRequiredLevel())
                    ? "Correspond directement à votre niveau (" + student.getAcademicLevel() + ")."
                    : "Offre alignée avec votre spécialité " + student.getMajor() + ".";
            recommendations.add(new AiRecommendation(
                    "OFFER",
                    offer.getId() == null ? 0 : offer.getId(),
                    offer.getTitle(),
                    offer.getOfferType() + " • " + offer.getCompanyName() + " (" + offer.getRequiredLevel() + ")",
                    score,
                    reason
            ));
        }

        recommendations.sort(Comparator.comparingInt(AiRecommendation::score).reversed());
        return recommendations.size() > 8 ? recommendations.subList(0, 8) : recommendations;
    }

    public List<AiStudyPlanItem> buildStudyPlan(int studentId) {
        requireActiveStudent(studentId);
        List<StudyTask> tasks = taskDAO.findByStudentId(studentId, null, null, null);
        LocalDate today = LocalDate.now();
        List<AiStudyPlanItem> plan = new ArrayList<>();

        for (StudyTask task : tasks) {
            if ("DONE".equalsIgnoreCase(task.getStatus())) {
                continue;
            }
            int score = switch (task.getPriority() == null ? "MEDIUM" : task.getPriority()) {
                case "HIGH" -> 50;
                case "MEDIUM" -> 30;
                default -> 15;
            };
            if ("IN_PROGRESS".equalsIgnoreCase(task.getStatus())) {
                score += 15;
            }
            String action = "Planifier un créneau de 45 min aujourd'hui.";
            if (task.getDueDate() != null && !task.getDueDate().isBlank()) {
                long daysLeft = ChronoUnit.DAYS.between(today, LocalDate.parse(task.getDueDate()));
                if (daysLeft <= 0) {
                    score += 35;
                    action = "Échéance immédiate : à traiter en priorité absolue.";
                } else if (daysLeft <= 3) {
                    score += 25;
                    action = "Échéance dans " + daysLeft + " jour(s) : finaliser rapidement.";
                } else if (daysLeft <= 7) {
                    score += 15;
                    action = "À avancer cette semaine (" + daysLeft + " jours restants).";
                }
            }
            score = Math.min(100, score);
            plan.add(new AiStudyPlanItem(
                    task.getId() == null ? 0 : task.getId(),
                    task.getTitle(),
                    task.getPriority(),
                    task.getStatus(),
                    task.getDueDate(),
                    score,
                    action
            ));
        }

        plan.sort(Comparator.comparingInt(AiStudyPlanItem::urgencyScore).reversed());
        return plan;
    }

    public AiAssistantResponse askAssistant(int studentId, String question) {
        Student student = requireActiveStudent(studentId);
        if (question == null || question.isBlank()) {
            throw new BusinessException("Veuillez poser une question à l'assistant.");
        }
        String normalized = normalize(question);
        List<AiStudyPlanItem> plan = buildStudyPlan(studentId);
        List<AiRecommendation> recs = getRecommendations(studentId);

        if (normalized.contains("stage") || normalized.contains("pfe") || normalized.contains("carriere")) {
            List<String> offerHighlights = recs.stream()
                    .filter(r -> "OFFER".equals(r.type()))
                    .limit(3)
                    .map(r -> r.title() + " (" + r.score() + "% — " + r.subtitle() + ")")
                    .toList();
            String answer = "Bonjour " + student.getFirstName() + ", pour votre niveau "
                    + student.getAcademicLevel() + " en " + student.getMajor()
                    + ", voici les meilleures opportunités Stage/PFE identifiées par scoring.";
            return new AiAssistantResponse(answer, offerHighlights, "Ouvrir l'onglet UniCareer pour postuler.");
        }

        if (normalized.contains("ressource") || normalized.contains("cours")
                || normalized.contains("xml") || normalized.contains("xpath")) {
            List<String> resHighlights = recs.stream()
                    .filter(r -> "RESOURCE".equals(r.type()))
                    .limit(3)
                    .map(r -> r.title() + " (" + r.score() + "% — " + r.subtitle() + ")")
                    .toList();
            String answer = "Bonjour " + student.getFirstName()
                    + ", voici les supports académiques les plus pertinents pour votre semestre S"
                    + student.getSemester() + " et vos révisions en cours.";
            return new AiAssistantResponse(answer, resHighlights, "Organiser vos révisions dans UniStudy.");
        }

        List<String> taskHighlights = plan.stream()
                .limit(3)
                .map(p -> p.title() + " [Score urgence " + p.urgencyScore() + "/100] — " + p.recommendedAction())
                .toList();
        String answer = plan.isEmpty()
                ? "Bravo " + student.getFirstName() + " ! Toutes vos tâches UniStudy sont terminées."
                : "Bonjour " + student.getFirstName()
                + ", voici votre plan d'action prioritaire basé sur vos priorités et échéances ("
                + plan.size() + " tâche(s) en attente).";
        return new AiAssistantResponse(answer, taskHighlights, "Suivre l'ordre de priorité dans UniStudy.");
    }

    public Map<String, Object> getAiStatus(int studentId) {
        requireActiveStudent(studentId);
        return Map.of(
                "configured", openRouterClient.isConfigured(),
                "provider", openRouterClient.isConfigured() ? "openrouter" : "unconfigured",
                "model", openRouterClient.getModel()
        );
    }

    public ContextualAiResponse askContextualAssistant(int studentId, String module, String contextSummary, String prompt) {
        Student student = requireActiveStudent(studentId);
        if (prompt == null || prompt.isBlank()) {
            throw new BusinessException("Veuillez saisir votre demande pour l'assistant.");
        }
        String trimmedPrompt = prompt.trim();
        if (trimmedPrompt.length() > 1500) {
            throw new BusinessException("La demande est trop longue (maximum 1500 caractères).");
        }
        enforceRateLimit(studentId);

        String cleanModule = (module == null || module.isBlank()) ? "dashboard" : module.trim().toLowerCase(Locale.ROOT);
        List<String> localContextHighlights = collectSafeContextHighlights(student, cleanModule);

        if (!openRouterClient.isConfigured()) {
            return new ContextualAiResponse(
                    false,
                    false,
                    "unconfigured",
                    openRouterClient.getModel(),
                    cleanModule,
                    "",
                    localContextHighlights,
                    suggestedActionForModule(cleanModule),
                    "L'assistant IA conversationnel (OpenRouter / Claude) n'est pas encore configuré sur ce serveur. "
                            + "Vos données UniSphere restent pleinement accessibles ci-dessous."
            );
        }

        String systemPrompt = buildSystemPrompt(cleanModule);
        String userPrompt = buildSafeUserPrompt(student, cleanModule, contextSummary, localContextHighlights, trimmedPrompt);
        OpenRouterClient.CompletionResult result = openRouterClient.askClaude(systemPrompt, userPrompt);

        if (!result.success()) {
            return new ContextualAiResponse(
                    true,
                    false,
                    "unavailable",
                    result.model(),
                    cleanModule,
                    "",
                    localContextHighlights,
                    suggestedActionForModule(cleanModule),
                    result.errorReason() != null
                            ? result.errorReason()
                            : "Le modèle IA est momentanément indisponible. Vous pouvez continuer à utiliser la plateforme normalement."
            );
        }

        return new ContextualAiResponse(
                true,
                true,
                "openrouter",
                result.model(),
                cleanModule,
                result.content(),
                localContextHighlights,
                suggestedActionForModule(cleanModule),
                null
        );
    }

    private void enforceRateLimit(int studentId) {
        Instant now = Instant.now();
        Deque<Instant> window = rateLimitWindows.computeIfAbsent(studentId, k -> new ArrayDeque<>());
        synchronized (window) {
            Instant cutoff = now.minusSeconds(RATE_LIMIT_WINDOW_SECONDS);
            while (!window.isEmpty() && window.peekFirst().isBefore(cutoff)) {
                window.pollFirst();
            }
            if (window.size() >= RATE_LIMIT_MAX_REQUESTS) {
                throw new BusinessException("Limite temporaire de requêtes atteinte pour l'assistant. Réessayez dans quelques minutes.", 429);
            }
            window.addLast(now);
        }
    }

    private List<String> collectSafeContextHighlights(Student student, String module) {
        List<String> highlights = new ArrayList<>();
        switch (module) {
            case "study", "dashboard" -> {
                for (AiStudyPlanItem item : buildStudyPlan(student.getId()).stream().limit(3).toList()) {
                    highlights.add(item.title() + " (" + item.priority() + (item.dueDate() != null ? ", échéance " + item.dueDate() : "") + ")");
                }
            }
            case "career" -> {
                for (InternshipOffer o : offerDAO.findAll(null, "OPEN", null).stream().limit(3).toList()) {
                    highlights.add(o.getTitle() + " — " + o.getCompanyName() + " (" + o.getRequiredLevel() + ")");
                }
            }
            case "skills" -> {
                if (skillsDAO != null) {
                    for (StudentSkill sk : skillsDAO.findSkills(null, "OFFER", null, null, null, null).stream().limit(3).toList()) {
                        highlights.add(sk.getSkillName() + " (" + sk.getCategory() + ")");
                    }
                }
            }
            default -> highlights.add("Filière : " + student.getMajor() + " (" + student.getAcademicLevel() + " - S" + student.getSemester() + ")");
        }
        return highlights;
    }

    private String buildSystemPrompt(String module) {
        String roleFocus = switch (module) {
            case "study" -> "Tu aides un étudiant à structurer ses révisions, prioriser ses devoirs et adopter une méthode efficace.";
            case "career" -> "Tu aides un étudiant tunisien ou francophone à préparer sa candidature de stage ou PFE (CV, note de motivation, entretien). Ne prétends jamais qu'une offre de démonstration est une vraie offre publiée.";
            case "community" -> "Tu aides un étudiant à formuler une question claire et constructive ou à expliquer une notion académique pas à pas.";
            case "campus" -> "Tu aides un étudiant à s'orienter dans les services du campus, les démarches et la vie associative.";
            case "skills" -> "Tu aides un étudiant à formuler une proposition d'échange de compétences claire, bienveillante et structurée.";
            case "profile" -> "Tu aides un étudiant à mieux organiser son semestre et ses objectifs académiques.";
            default -> "Tu es l'assistant académique bienveillant d'UniSphere. Réponds en français clair, concis et sans jargon technique inutile.";
        };
        return roleFocus + " Réponds uniquement en français structuré (maximum 180 mots).";
    }

    private String buildSafeUserPrompt(
            Student student,
            String module,
            String contextSummary,
            List<String> highlights,
            String question
    ) {
        StringBuilder sb = new StringBuilder();
        sb.append("Profil académique (anonymisé) : ")
                .append(student.getMajor())
                .append(", niveau ").append(student.getAcademicLevel())
                .append(", semestre ").append(student.getSemester()).append(".\n");
        sb.append("Espace actif : ").append(module).append(".\n");
        if (contextSummary != null && !contextSummary.isBlank()) {
            String safeSummary = contextSummary.trim();
            if (safeSummary.length() > 400) {
                safeSummary = safeSummary.substring(0, 400);
            }
            sb.append("Contexte affiché : ").append(safeSummary).append("\n");
        }
        if (!highlights.isEmpty()) {
            sb.append("Éléments repères : ").append(String.join(" ; ", highlights)).append("\n");
        }
        sb.append("Question de l'étudiant : ").append(question);
        return sb.toString();
    }

    private String suggestedActionForModule(String module) {
        return switch (module) {
            case "study" -> "Planifiez un bloc de révision de 45 min dans votre agenda UniStudy.";
            case "career" -> "Adaptez votre note de motivation aux compétences clés de l'offre.";
            case "community" -> "Précisez votre matière et ce que vous avez déjà essayé dans votre message.";
            case "campus" -> "Consultez les horaires du service concerné avant de vous déplacer.";
            case "skills" -> "Proposez un créneau concret dans votre demande d'échange UniSkills.";
            default -> "Poursuivez votre organisation directement depuis votre tableau de bord.";
        };
    }

    private Student requireActiveStudent(int studentId) {
        Student student = studentDAO.findStudentById(studentId)
                .orElseThrow(() -> new BusinessException("Étudiant introuvable ou non autorisé.", 403));
        if (!student.isActive() || !"STUDENT".equalsIgnoreCase(student.getRole())) {
            throw new BusinessException("Accès réservé aux étudiants actifs.", 403);
        }
        return student;
    }

    private Map<String, Double> toTfVector(String text) {
        Map<String, Double> counts = new HashMap<>();
        String normalized = normalize(text);
        for (String token : normalized.split("[^a-z0-9]+")) {
            if (token.length() >= 2 && !STOP_WORDS.contains(token)) {
                counts.merge(token, 1.0, Double::sum);
            }
        }
        return counts;
    }

    private double cosineSimilarity(Map<String, Double> v1, Map<String, Double> v2) {
        if (v1.isEmpty() || v2.isEmpty()) {
            return 0.0;
        }
        Set<String> common = new HashSet<>(v1.keySet());
        common.retainAll(v2.keySet());
        double dot = 0.0;
        for (String key : common) {
            dot += v1.get(key) * v2.get(key);
        }
        double norm1 = Math.sqrt(v1.values().stream().mapToDouble(x -> x * x).sum());
        double norm2 = Math.sqrt(v2.values().stream().mapToDouble(x -> x * x).sum());
        if (norm1 == 0.0 || norm2 == 0.0) {
            return 0.0;
        }
        return dot / (norm1 * norm2);
    }

    private String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String nfd = Normalizer.normalize(raw, Normalizer.Form.NFD);
        return nfd.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
