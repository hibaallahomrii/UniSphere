package com.unisphere.business;

import com.unisphere.dao.CommunityDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.model.community.CommunityPost;
import com.unisphere.model.community.CommunityReply;
import com.unisphere.model.student.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommunityBusinessTest {

    private CommunityBusiness communityBusiness;

    @BeforeEach
    void setUp() {
        InMemoryCommunityDAO dao = new InMemoryCommunityDAO();
        StudentDAO studentDAO = new StudentDAO() {
            @Override public Student create(Student s, String p) { return s; }
            @Override public Optional<Student> findStudentById(int id) {
                if (id != 1 && id != 2) return Optional.empty();
                return Optional.of(new Student(id, "UNI-2026-00" + id, "Student", "#" + id, "s" + id + "@edu",
                        "GL", "ING3", 5, "STUDENT", true, null, null));
            }
            @Override public Optional<Student> findStudentByMatricule(String m) { return Optional.empty(); }
            @Override public List<Student> findAllStudents(boolean a) { return List.of(); }
            @Override public boolean updateStudent(Student s) { return false; }
            @Override public boolean deactivateStudent(int id) { return false; }
            @Override public boolean existsByMatricule(String m, Integer ex) { return false; }
            @Override public boolean existsByEmail(String e, Integer ex) { return false; }
        };
        communityBusiness = new CommunityBusiness(dao, studentDAO);
    }

    @Test
    void shouldCreateReplyVoteAndRestrictResolveToAuthor() {
        CommunityPost input = new CommunityPost();
        input.setTitle("Aide sur JAXB et XSD");
        input.setContent("Comment annoter @XmlAccessorType proprement ?");
        input.setSubject("SOA");
        input.setCategory("QUESTION");

        CommunityPost created = communityBusiness.createPost(1, input);
        CommunityReply reply = communityBusiness.addReply(2, created.getId(), "Utilise XmlAccessType.FIELD.");
        assertEquals(created.getId(), reply.getPostId());

        assertEquals(1, communityBusiness.toggleVote(2, created.getId()));
        assertEquals(0, communityBusiness.toggleVote(2, created.getId()));

        assertThrows(BusinessException.class, () -> communityBusiness.markResolved(2, created.getId(), true));
        assertTrue(communityBusiness.markResolved(1, created.getId(), true).isResolved());

        // Seul l'auteur peut supprimer sa publication
        BusinessException forbiddenDel = assertThrows(BusinessException.class,
                () -> communityBusiness.deletePost(2, created.getId()));
        assertEquals(403, forbiddenDel.getStatusCode());

        communityBusiness.deletePost(1, created.getId());
        BusinessException notFound = assertThrows(BusinessException.class,
                () -> communityBusiness.getPostWithReplies(created.getId()));
        assertEquals(404, notFound.getStatusCode());
    }

    private static final class InMemoryCommunityDAO implements CommunityDAO {
        private final Map<Integer, CommunityPost> posts = new LinkedHashMap<>();
        private final Map<Integer, List<CommunityReply>> replies = new LinkedHashMap<>();
        private final Set<String> votes = new HashSet<>();
        private final AtomicInteger seq = new AtomicInteger(1);

        @Override public List<CommunityPost> findAllPosts(String c, String q) { return List.copyOf(posts.values()); }
        @Override public Optional<CommunityPost> findPostById(int id) {
            CommunityPost p = posts.get(id);
            if (p != null) p.setReplies(findRepliesByPostId(id));
            return Optional.ofNullable(p);
        }
        @Override public List<CommunityReply> findRepliesByPostId(int postId) {
            return replies.getOrDefault(postId, List.of());
        }
        @Override public CommunityPost createPost(CommunityPost p) {
            p.setId(seq.getAndIncrement());
            posts.put(p.getId(), p);
            replies.put(p.getId(), new java.util.ArrayList<>());
            return p;
        }
        @Override public CommunityReply createReply(int postId, int authorId, String content) {
            CommunityReply r = new CommunityReply();
            r.setId(seq.getAndIncrement());
            r.setPostId(postId);
            r.setAuthorId(authorId);
            r.setContent(content);
            replies.get(postId).add(r);
            return r;
        }
        @Override public int toggleVote(int postId, int studentId) {
            String key = postId + ":" + studentId;
            CommunityPost p = posts.get(postId);
            if (votes.remove(key)) {
                p.setVotesCount(Math.max(0, p.getVotesCount() - 1));
            } else {
                votes.add(key);
                p.setVotesCount(p.getVotesCount() + 1);
            }
            return p.getVotesCount();
        }
        @Override public boolean markResolved(int postId, int authorId, boolean resolved) {
            CommunityPost p = posts.get(postId);
            if (p == null || p.getAuthorId() != authorId) return false;
            p.setResolved(resolved);
            return true;
        }
        @Override public boolean deletePost(int id) { return posts.remove(id) != null; }
    }
}
