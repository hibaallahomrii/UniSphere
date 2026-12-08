package com.unisphere.business;

import com.unisphere.dao.CommunityDAO;
import com.unisphere.dao.JdbcCommunityDAO;
import com.unisphere.dao.JdbcStudentDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.model.community.CommunityPost;
import com.unisphere.model.community.CommunityReply;
import com.unisphere.model.student.Student;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Couche métier du module UniCommunity (entraide entre étudiants).
 */
public class CommunityBusiness {

    private static final Set<String> ALLOWED_CATEGORIES = Set.of("QUESTION", "ENTRAIDE", "PROJET", "CONSEIL");

    private final CommunityDAO communityDAO;
    private final StudentDAO studentDAO;

    public CommunityBusiness() {
        this(new JdbcCommunityDAO(), new JdbcStudentDAO());
    }

    public CommunityBusiness(CommunityDAO communityDAO, StudentDAO studentDAO) {
        this.communityDAO = communityDAO;
        this.studentDAO = studentDAO;
    }

    public List<CommunityPost> listPosts(String category, String query) {
        String normalizedCategory = null;
        if (category != null && !category.isBlank()) {
            normalizedCategory = category.trim().toUpperCase(Locale.ROOT);
            if (!ALLOWED_CATEGORIES.contains(normalizedCategory)) {
                throw new BusinessException("Catégorie invalide : " + normalizedCategory);
            }
        }
        return communityDAO.findAllPosts(normalizedCategory, query);
    }

    public CommunityPost getPostWithReplies(int postId) {
        return communityDAO.findPostById(postId)
                .orElseThrow(() -> new BusinessException("Publication introuvable.", 404));
    }

    public CommunityPost createPost(int authenticatedStudentId, CommunityPost input) {
        requireActiveStudent(authenticatedStudentId);
        if (input == null) {
            throw new BusinessException("Les données de la publication sont obligatoires.");
        }
        String title = requireRange(input.getTitle(), "Le titre", 4, 180);
        String content = requireRange(input.getContent(), "Le contenu", 8, 4000);
        String subject = requireRange(input.getSubject(), "La matière", 2, 100);
        String category = input.getCategory() == null || input.getCategory().isBlank()
                ? "QUESTION"
                : input.getCategory().trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_CATEGORIES.contains(category)) {
            throw new BusinessException("Catégorie invalide. Valeurs autorisées : " + ALLOWED_CATEGORIES);
        }

        CommunityPost post = new CommunityPost();
        post.setTitle(title);
        post.setContent(content);
        post.setSubject(subject);
        post.setCategory(category);
        post.setAuthorId(authenticatedStudentId);
        return communityDAO.createPost(post);
    }

    public CommunityReply addReply(int authenticatedStudentId, int postId, String content) {
        requireActiveStudent(authenticatedStudentId);
        getPostWithReplies(postId);
        String validContent = requireRange(content, "La réponse", 2, 2000);
        return communityDAO.createReply(postId, authenticatedStudentId, validContent);
    }

    public int toggleVote(int authenticatedStudentId, int postId) {
        requireActiveStudent(authenticatedStudentId);
        getPostWithReplies(postId);
        return communityDAO.toggleVote(postId, authenticatedStudentId);
    }

    public CommunityPost markResolved(int authenticatedStudentId, int postId, boolean resolved) {
        requireActiveStudent(authenticatedStudentId);
        CommunityPost post = getPostWithReplies(postId);
        if (post.getAuthorId() != authenticatedStudentId) {
            throw new BusinessException("Seul l'auteur peut marquer cette discussion comme résolue.", 403);
        }
        communityDAO.markResolved(postId, authenticatedStudentId, resolved);
        return getPostWithReplies(postId);
    }

    public void deletePost(int authenticatedStudentId, int postId) {
        requireActiveStudent(authenticatedStudentId);
        CommunityPost post = getPostWithReplies(postId);
        if (post.getAuthorId() != authenticatedStudentId) {
            throw new BusinessException("Seul l'auteur peut supprimer cette publication.", 403);
        }
        if (!communityDAO.deletePost(postId)) {
            throw new BusinessException("Publication introuvable.", 404);
        }
    }

    private void requireActiveStudent(int studentId) {
        Student student = studentDAO.findStudentById(studentId)
                .orElseThrow(() -> new BusinessException("Étudiant introuvable ou non autorisé.", 403));
        if (!student.isActive() || !"STUDENT".equalsIgnoreCase(student.getRole())) {
            throw new BusinessException("Accès réservé aux étudiants actifs.", 403);
        }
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
}
