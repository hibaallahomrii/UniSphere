package com.unisphere.business;

import com.unisphere.dao.ApplicationDAO;
import com.unisphere.dao.JdbcApplicationDAO;
import com.unisphere.dao.JdbcOfferDAO;
import com.unisphere.dao.JdbcStudentDAO;
import com.unisphere.dao.OfferDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.model.career.InternshipOffer;
import com.unisphere.model.career.JobApplication;
import com.unisphere.model.student.Student;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Couche métier du module UniCareer.
 * Contrôle l'éligibilité étudiante, les filtres multi-critères, l'absence de doublon de candidature
 * et l'isolement des candidatures.
 */
public class CareerBusiness {

    private static final Set<String> ALLOWED_TYPES = Set.of("STAGE", "PFE");
    private static final Set<String> ALLOWED_CATEGORIES = Set.of(
            "STAGE", "PFE", "STAGE_ETE", "STAGE_INITIATION", "STAGE_OBLIGATOIRE", "STAGE_OBSERVATION"
    );
    private static final Set<String> ALLOWED_STATUSES = Set.of("OPEN", "CLOSED");

    private final OfferDAO offerDAO;
    private final ApplicationDAO applicationDAO;
    private final StudentDAO studentDAO;

    public CareerBusiness() {
        this(new JdbcOfferDAO(), new JdbcApplicationDAO(), new JdbcStudentDAO());
    }

    public CareerBusiness(OfferDAO offerDAO, ApplicationDAO applicationDAO, StudentDAO studentDAO) {
        this.offerDAO = offerDAO;
        this.applicationDAO = applicationDAO;
        this.studentDAO = studentDAO;
    }

    public List<InternshipOffer> listOffers(String type, String status, String query) {
        return listOffers(null, type, null, null, null, null, null, status, query, null);
    }

    public List<InternshipOffer> listOffers(
            Integer authenticatedStudentId,
            String type,
            String category,
            String domain,
            String city,
            String requiredLevel,
            String company,
            String status,
            String query,
            String sort
    ) {
        String normalizedType = null;
        if (type != null && !type.isBlank()) {
            normalizedType = type.trim().toUpperCase(Locale.ROOT);
            if (!ALLOWED_TYPES.contains(normalizedType)) {
                throw new BusinessException("Type d'offre invalide : " + normalizedType);
            }
        }
        String normalizedCategory = null;
        if (category != null && !category.isBlank()) {
            normalizedCategory = category.trim().toUpperCase(Locale.ROOT);
            if (!ALLOWED_CATEGORIES.contains(normalizedCategory)) {
                throw new BusinessException("Catégorie de stage invalide : " + normalizedCategory);
            }
        }
        String normalizedStatus = null;
        if (status != null && !status.isBlank()) {
            normalizedStatus = status.trim().toUpperCase(Locale.ROOT);
            if (!ALLOWED_STATUSES.contains(normalizedStatus)) {
                throw new BusinessException("Statut d'offre invalide : " + normalizedStatus);
            }
        }

        OfferDAO.SearchCriteria criteria = new OfferDAO.SearchCriteria(
                normalizedType,
                normalizedCategory,
                domain,
                city,
                requiredLevel,
                company,
                normalizedStatus,
                query,
                sort
        );

        List<InternshipOffer> offers = new ArrayList<>(offerDAO.findFiltered(criteria));
        if ("relevance".equalsIgnoreCase(sort) && authenticatedStudentId != null) {
            Student student = studentDAO.findStudentById(authenticatedStudentId).orElse(null);
            if (student != null) {
                offers.sort(Comparator.comparingInt((InternshipOffer o) -> relevanceScore(student, o)).reversed());
            }
        } else if ("company_asc".equalsIgnoreCase(sort)) {
            offers.sort(Comparator.comparing(o -> o.getCompanyName() == null ? "" : o.getCompanyName(),
                    String.CASE_INSENSITIVE_ORDER));
        } else if ("company_desc".equalsIgnoreCase(sort)) {
            offers.sort(Comparator.comparing((InternshipOffer o) -> o.getCompanyName() == null ? "" : o.getCompanyName(),
                    String.CASE_INSENSITIVE_ORDER).reversed());
        } else if ("deadline_desc".equalsIgnoreCase(sort)) {
            offers.sort(Comparator.comparing((InternshipOffer o) -> o.getDeadline() == null ? "" : o.getDeadline())
                    .reversed());
        }
        return offers;
    }

    public List<JobApplication> listMyApplications(int authenticatedStudentId) {
        requireActiveStudent(authenticatedStudentId);
        return applicationDAO.findByStudentId(authenticatedStudentId);
    }

    public JobApplication apply(int authenticatedStudentId, int offerId, String motivationNote) {
        Student student = requireActiveStudent(authenticatedStudentId);
        InternshipOffer offer = offerDAO.findById(offerId)
                .orElseThrow(() -> new BusinessException("Offre introuvable.", 404));

        if (!"OPEN".equalsIgnoreCase(offer.getStatus())) {
            throw new BusinessException("Cette offre n'est plus ouverte aux candidatures.", 400);
        }
        if (applicationDAO.existsByStudentAndOffer(student.getId(), offerId)) {
            throw new BusinessException("Vous avez déjà postulé à cette offre.", 409);
        }

        String note = motivationNote == null ? "" : motivationNote.trim();
        if (note.length() < 10) {
            throw new BusinessException("Veuillez rédiger une note de motivation d'au moins 10 caractères.");
        }

        String initialStatus = student.getAcademicLevel().equalsIgnoreCase(offer.getRequiredLevel())
                ? "VALIDATED"
                : "PENDING";
        return applicationDAO.create(student.getId(), offerId, initialStatus, note);
    }

    public void withdrawApplication(int authenticatedStudentId, int applicationId) {
        requireActiveStudent(authenticatedStudentId);
        JobApplication existing = applicationDAO.findById(applicationId)
                .orElseThrow(() -> new BusinessException("Candidature introuvable.", 404));
        if (existing.getStudentId() != authenticatedStudentId) {
            throw new BusinessException("Accès interdit à une candidature d'un autre étudiant.", 403);
        }
        if (!applicationDAO.delete(existing.getId())) {
            throw new BusinessException("Candidature introuvable.", 404);
        }
    }

    private int relevanceScore(Student student, InternshipOffer offer) {
        int score = "OPEN".equalsIgnoreCase(offer.getStatus()) ? 20 : 0;
        if (student.getAcademicLevel() != null && student.getAcademicLevel().equalsIgnoreCase(offer.getRequiredLevel())) {
            score += 50;
        }
        String major = student.getMajor() == null ? "" : student.getMajor().toLowerCase(Locale.ROOT);
        String combined = ((offer.getTitle() == null ? "" : offer.getTitle()) + " "
                + (offer.getDomain() == null ? "" : offer.getDomain()) + " "
                + (offer.getSkillsRequired() == null ? "" : offer.getSkillsRequired())).toLowerCase(Locale.ROOT);
        for (String token : major.split("\\s+")) {
            if (token.length() > 3 && combined.contains(token)) {
                score += 15;
            }
        }
        return score;
    }

    private Student requireActiveStudent(int studentId) {
        Student student = studentDAO.findStudentById(studentId)
                .orElseThrow(() -> new BusinessException("Étudiant introuvable ou non autorisé.", 403));
        if (!student.isActive() || !"STUDENT".equalsIgnoreCase(student.getRole())) {
            throw new BusinessException("Accès réservé aux étudiants actifs.", 403);
        }
        return student;
    }
}
