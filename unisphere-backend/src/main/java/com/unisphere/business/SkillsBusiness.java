package com.unisphere.business;

import com.unisphere.dao.JdbcSkillsDAO;
import com.unisphere.dao.JdbcStudentDAO;
import com.unisphere.dao.SkillsDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.model.skills.SkillExchange;
import com.unisphere.model.skills.StudentSkill;
import com.unisphere.model.student.Student;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Couche métier du module UniSkills (Échange de compétences entre étudiants).
 */
public class SkillsBusiness {

    private static final Set<String> ALLOWED_CATEGORIES = Set.of(
            "INFORMATIQUE", "CREATIVITE", "LANGUES", "ACADEMIQUE", "PERSONNEL"
    );
    private static final Set<String> ALLOWED_DIRECTIONS = Set.of("OFFER", "WANT");
    private static final Set<String> ALLOWED_LEVELS = Set.of("BEGINNER", "INTERMEDIATE", "ADVANCED");
    private static final Set<String> ALLOWED_ACTIONS = Set.of("ACCEPTED", "REJECTED", "CANCELLED", "COMPLETED");

    private final SkillsDAO skillsDAO;
    private final StudentDAO studentDAO;

    public SkillsBusiness() {
        this(new JdbcSkillsDAO(), new JdbcStudentDAO());
    }

    public SkillsBusiness(SkillsDAO skillsDAO, StudentDAO studentDAO) {
        this.skillsDAO = skillsDAO;
        this.studentDAO = studentDAO;
    }

    public List<StudentSkill> listSkills(
            int authenticatedStudentId,
            String category,
            String direction,
            String level,
            String availability,
            String query
    ) {
        requireActiveStudent(authenticatedStudentId);
        String normCat = normalizeOptionalEnum(category, ALLOWED_CATEGORIES, "Catégorie");
        String normDir = normalizeOptionalEnum(direction, ALLOWED_DIRECTIONS, "Type");
        String normLevel = normalizeOptionalEnum(level, ALLOWED_LEVELS, "Niveau");
        return skillsDAO.findSkills(normCat, normDir, normLevel, availability, query, null);
    }

    public List<StudentSkill> listMySkills(int authenticatedStudentId) {
        requireActiveStudent(authenticatedStudentId);
        return skillsDAO.findSkills(null, null, null, null, null, authenticatedStudentId);
    }

    public Map<String, Object> getPeerProfile(int authenticatedStudentId, int targetStudentId) {
        requireActiveStudent(authenticatedStudentId);
        Student peer = studentDAO.findStudentById(targetStudentId)
                .filter(s -> s.isActive() && "STUDENT".equalsIgnoreCase(s.getRole()))
                .orElseThrow(() -> new BusinessException("Profil étudiant introuvable.", 404));

        List<StudentSkill> peerSkills = skillsDAO.findSkills(null, null, null, null, null, targetStudentId);
        List<SkillExchange> exchanges = skillsDAO.findExchangesForStudent(targetStudentId).stream()
                .filter(ex -> "COMPLETED".equalsIgnoreCase(ex.getStatus()) && ex.getRating() != null)
                .toList();

        double avgRating = exchanges.isEmpty()
                ? 0.0
                : exchanges.stream().mapToInt(SkillExchange::getRating).average().orElse(0.0);

        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("id", peer.getId());
        profile.put("firstName", peer.getFirstName());
        profile.put("lastName", peer.getLastName());
        profile.put("matricule", peer.getMatricule());
        profile.put("major", peer.getMajor());
        profile.put("academicLevel", peer.getAcademicLevel());
        profile.put("semester", peer.getSemester());
        profile.put("offeredSkills", peerSkills.stream().filter(s -> "OFFER".equals(s.getDirection())).toList());
        profile.put("wantedSkills", peerSkills.stream().filter(s -> "WANT".equals(s.getDirection())).toList());
        profile.put("completedReviewsCount", exchanges.size());
        profile.put("averageRating", Math.round(avgRating * 10.0) / 10.0);
        return profile;
    }

    public StudentSkill createSkill(int authenticatedStudentId, StudentSkill input) {
        requireActiveStudent(authenticatedStudentId);
        if (input == null) {
            throw new BusinessException("Les informations de compétence sont obligatoires.");
        }
        String name = requireRange(input.getSkillName(), "Le nom de la compétence", 2, 120);
        String category = requireEnum(input.getCategory(), ALLOWED_CATEGORIES, "Catégorie");
        String direction = input.getDirection() == null || input.getDirection().isBlank()
                ? "OFFER"
                : requireEnum(input.getDirection(), ALLOWED_DIRECTIONS, "Type");
        String level = input.getProficiencyLevel() == null || input.getProficiencyLevel().isBlank()
                ? "INTERMEDIATE"
                : requireEnum(input.getProficiencyLevel(), ALLOWED_LEVELS, "Niveau");
        String availability = input.getAvailability() == null || input.getAvailability().isBlank()
                ? "Flexible en semaine"
                : requireRange(input.getAvailability(), "La disponibilité", 2, 120);
        String description = input.getDescription() == null ? "" : input.getDescription().trim();

        StudentSkill skill = new StudentSkill();
        skill.setStudentId(authenticatedStudentId);
        skill.setSkillName(name);
        skill.setCategory(category);
        skill.setDirection(direction);
        skill.setProficiencyLevel(level);
        skill.setAvailability(availability);
        skill.setDescription(description);
        return skillsDAO.createSkill(skill);
    }

    public void deleteSkill(int authenticatedStudentId, int skillId) {
        requireActiveStudent(authenticatedStudentId);
        StudentSkill existing = skillsDAO.findSkillById(skillId)
                .orElseThrow(() -> new BusinessException("Compétence introuvable.", 404));
        if (existing.getStudentId() != authenticatedStudentId) {
            throw new BusinessException("Vous ne pouvez supprimer que vos propres compétences.", 403);
        }
        if (!skillsDAO.deleteSkill(skillId)) {
            throw new BusinessException("Compétence introuvable.", 404);
        }
    }

    public List<SkillExchange> listMyExchanges(int authenticatedStudentId) {
        requireActiveStudent(authenticatedStudentId);
        return skillsDAO.findExchangesForStudent(authenticatedStudentId);
    }

    public SkillExchange createExchange(
            int requesterId,
            int providerId,
            String offeredSkill,
            String requestedSkill,
            String message,
            String proposedSchedule
    ) {
        requireActiveStudent(requesterId);
        if (requesterId == providerId) {
            throw new BusinessException("Vous ne pouvez pas proposer un échange avec vous-même.", 400);
        }
        Student provider = studentDAO.findStudentById(providerId)
                .orElseThrow(() -> new BusinessException("Étudiant destinataire introuvable.", 404));
        if (!provider.isActive() || !"STUDENT".equalsIgnoreCase(provider.getRole())) {
            throw new BusinessException("L'échange est réservé aux comptes étudiants actifs.", 403);
        }

        String offered = requireRange(offeredSkill, "La compétence proposée", 2, 120);
        String requested = requireRange(requestedSkill, "La compétence souhaitée", 2, 120);
        String msg = requireRange(message, "Le message d'accompagnement", 8, 1000);
        String schedule = proposedSchedule == null || proposedSchedule.isBlank()
                ? "À convenir ensemble"
                : requireRange(proposedSchedule, "Le créneau proposé", 2, 140);

        SkillExchange exchange = new SkillExchange();
        exchange.setRequesterId(requesterId);
        exchange.setProviderId(providerId);
        exchange.setOfferedSkill(offered);
        exchange.setRequestedSkill(requested);
        exchange.setMessage(msg);
        exchange.setProposedSchedule(schedule);
        return skillsDAO.createExchange(exchange);
    }

    public SkillExchange updateExchangeStatus(int studentId, int exchangeId, String nextStatus) {
        requireActiveStudent(studentId);
        SkillExchange existing = skillsDAO.findExchangeById(exchangeId)
                .orElseThrow(() -> new BusinessException("Échange introuvable.", 404));
        String target = requireEnum(nextStatus, ALLOWED_ACTIONS, "Statut d'échange");

        boolean isRequester = existing.getRequesterId() == studentId;
        boolean isProvider = existing.getProviderId() == studentId;
        if (!isRequester && !isProvider) {
            throw new BusinessException("Accès interdit à cet échange.", 403);
        }

        String current = existing.getStatus();
        switch (target) {
            case "ACCEPTED", "REJECTED" -> {
                if (!isProvider) {
                    throw new BusinessException("Seul l'étudiant destinataire peut accepter ou refuser la proposition.", 403);
                }
                if (!"PENDING".equals(current)) {
                    throw new BusinessException("Cette proposition a déjà été traitée.", 409);
                }
            }
            case "CANCELLED" -> {
                if (!isRequester) {
                    throw new BusinessException("Seul l'étudiant demandeur peut annuler sa demande.", 403);
                }
                if (!"PENDING".equals(current) && !"ACCEPTED".equals(current)) {
                    throw new BusinessException("Impossible d'annuler un échange déjà terminé ou clôturé.", 409);
                }
            }
            case "COMPLETED" -> {
                if (!"ACCEPTED".equals(current)) {
                    throw new BusinessException("Seul un échange accepté peut être marqué comme terminé.", 409);
                }
            }
            default -> throw new BusinessException("Action invalide.");
        }

        skillsDAO.updateExchangeStatus(exchangeId, target);
        return skillsDAO.findExchangeById(exchangeId).orElse(existing);
    }

    public SkillExchange reviewExchange(int studentId, int exchangeId, Integer rating, String review) {
        requireActiveStudent(studentId);
        SkillExchange existing = skillsDAO.findExchangeById(exchangeId)
                .orElseThrow(() -> new BusinessException("Échange introuvable.", 404));

        if (existing.getRequesterId() != studentId && existing.getProviderId() != studentId) {
            throw new BusinessException("Accès interdit à cet échange.", 403);
        }
        if (!"COMPLETED".equalsIgnoreCase(existing.getStatus())) {
            throw new BusinessException("Vous pouvez évaluer uniquement un échange terminé.", 409);
        }
        if (existing.getRating() != null) {
            throw new BusinessException("Cet échange a déjà reçu une évaluation.", 409);
        }
        if (rating == null || rating < 1 || rating > 5) {
            throw new BusinessException("La note doit être comprise entre 1 et 5 étoiles.");
        }
        String validReview = requireRange(review, "L'avis", 4, 1000);

        skillsDAO.addExchangeReview(exchangeId, rating, validReview);
        return skillsDAO.findExchangeById(exchangeId).orElse(existing);
    }

    private Student requireActiveStudent(int studentId) {
        Student student = studentDAO.findStudentById(studentId)
                .orElseThrow(() -> new BusinessException("Étudiant introuvable ou non autorisé.", 403));
        if (!student.isActive() || !"STUDENT".equalsIgnoreCase(student.getRole())) {
            throw new BusinessException("Accès réservé aux étudiants actifs.", 403);
        }
        return student;
    }

    private String requireRange(String val, String label, int min, int max) {
        if (val == null || val.isBlank()) {
            throw new BusinessException(label + " est obligatoire.");
        }
        String trimmed = val.trim();
        if (trimmed.length() < min || trimmed.length() > max) {
            throw new BusinessException(label + " doit contenir entre " + min + " et " + max + " caractères.");
        }
        return trimmed;
    }

    private String requireEnum(String val, Set<String> allowed, String label) {
        if (val == null || val.isBlank()) {
            throw new BusinessException(label + " est obligatoire.");
        }
        String upper = val.trim().toUpperCase(Locale.ROOT);
        if (!allowed.contains(upper)) {
            throw new BusinessException(label + " invalide. Valeurs autorisées : " + allowed);
        }
        return upper;
    }

    private String normalizeOptionalEnum(String val, Set<String> allowed, String label) {
        if (val == null || val.isBlank()) {
            return null;
        }
        return requireEnum(val, allowed, label);
    }
}
