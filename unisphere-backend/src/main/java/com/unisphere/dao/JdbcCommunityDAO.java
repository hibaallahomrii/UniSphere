package com.unisphere.dao;

import com.unisphere.model.community.CommunityPost;
import com.unisphere.model.community.CommunityReply;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcCommunityDAO extends BaseDAO implements CommunityDAO {

    private static final String POST_SELECT =
            "SELECT p.id, p.title, p.content, p.category, p.subject, p.author_id, p.resolved, p.votes_count, p.created_at, "
                    + "CONCAT(s.first_name, ' ', s.last_name) AS author_name, s.matricule AS author_matricule, "
                    + "(SELECT COUNT(*) FROM community_replies cr JOIN students sr ON cr.author_id = sr.id "
                    + "WHERE cr.post_id = p.id AND sr.role = 'STUDENT') AS replies_count "
                    + "FROM community_posts p "
                    + "JOIN students s ON p.author_id = s.id AND s.role = 'STUDENT' ";

    @Override
    public List<CommunityPost> findAllPosts(String category, String query) {
        StringBuilder sql = new StringBuilder(POST_SELECT).append("WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (category != null && !category.isBlank()) {
            sql.append(" AND p.category = ?");
            params.add(category);
        }
        if (query != null && !query.isBlank()) {
            String like = "%" + query.trim().toLowerCase() + "%";
            sql.append(" AND (LOWER(p.title) LIKE ? OR LOWER(p.content) LIKE ? OR LOWER(p.subject) LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY p.created_at DESC, p.id DESC");

        List<CommunityPost> posts = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    posts.add(mapPost(rs));
                }
            }
            return posts;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors du listage UniCommunity.", e);
        }
    }

    @Override
    public Optional<CommunityPost> findPostById(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(POST_SELECT + "WHERE p.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                CommunityPost post = mapPost(rs);
                post.setReplies(findRepliesByPostId(post.getId()));
                return Optional.of(post);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la lecture de la publication.", e);
        }
    }

    @Override
    public List<CommunityReply> findRepliesByPostId(int postId) {
        String sql = "SELECT r.id, r.post_id, r.content, r.author_id, r.accepted, r.created_at, "
                + "CONCAT(s.first_name, ' ', s.last_name) AS author_name, s.matricule AS author_matricule "
                + "FROM community_replies r JOIN students s ON r.author_id = s.id AND s.role = 'STUDENT' "
                + "WHERE r.post_id = ? ORDER BY r.created_at ASC, r.id ASC";
        List<CommunityReply> replies = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    replies.add(mapReply(rs));
                }
            }
            return replies;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la lecture des réponses.", e);
        }
    }

    @Override
    public CommunityPost createPost(CommunityPost post) {
        String sql = "INSERT INTO community_posts (title, content, category, subject, author_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, post.getTitle());
            ps.setString(2, post.getContent());
            ps.setString(3, post.getCategory());
            ps.setString(4, post.getSubject());
            ps.setInt(5, post.getAuthorId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return findPostById(keys.getInt(1))
                            .orElseThrow(() -> new IllegalStateException("Publication créée introuvable."));
                }
            }
            throw new IllegalStateException("Impossible de récupérer l'identifiant de la publication.");
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la création de la publication.", e);
        }
    }

    @Override
    public CommunityReply createReply(int postId, int authorId, String content) {
        String sql = "INSERT INTO community_replies (post_id, content, author_id) VALUES (?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, postId);
            ps.setString(2, content);
            ps.setInt(3, authorId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int replyId = keys.getInt(1);
                    return findRepliesByPostId(postId).stream()
                            .filter(r -> r.getId() == replyId)
                            .findFirst()
                            .orElseThrow(() -> new IllegalStateException("Réponse créée introuvable."));
                }
            }
            throw new IllegalStateException("Impossible de récupérer l'identifiant de la réponse.");
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de l'ajout de réponse.", e);
        }
    }

    @Override
    public int toggleVote(int postId, int studentId) {
        try (Connection connection = getConnection()) {
            boolean exists;
            try (PreparedStatement check = connection.prepareStatement(
                    "SELECT 1 FROM community_votes WHERE post_id = ? AND student_id = ?")) {
                check.setInt(1, postId);
                check.setInt(2, studentId);
                try (ResultSet rs = check.executeQuery()) {
                    exists = rs.next();
                }
            }

            if (exists) {
                try (PreparedStatement del = connection.prepareStatement(
                        "DELETE FROM community_votes WHERE post_id = ? AND student_id = ?")) {
                    del.setInt(1, postId);
                    del.setInt(2, studentId);
                    del.executeUpdate();
                }
                try (PreparedStatement upd = connection.prepareStatement(
                        "UPDATE community_posts SET votes_count = GREATEST(votes_count - 1, 0) WHERE id = ?")) {
                    upd.setInt(1, postId);
                    upd.executeUpdate();
                }
            } else {
                try (PreparedStatement ins = connection.prepareStatement(
                        "INSERT INTO community_votes (post_id, student_id) VALUES (?, ?)")) {
                    ins.setInt(1, postId);
                    ins.setInt(2, studentId);
                    ins.executeUpdate();
                }
                try (PreparedStatement upd = connection.prepareStatement(
                        "UPDATE community_posts SET votes_count = votes_count + 1 WHERE id = ?")) {
                    upd.setInt(1, postId);
                    upd.executeUpdate();
                }
            }

            try (PreparedStatement countPs = connection.prepareStatement(
                    "SELECT votes_count FROM community_posts WHERE id = ?")) {
                countPs.setInt(1, postId);
                try (ResultSet rs = countPs.executeQuery()) {
                    return rs.next() ? rs.getInt("votes_count") : 0;
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors du vote.", e);
        }
    }

    @Override
    public boolean markResolved(int postId, int authorId, boolean resolved) {
        String sql = "UPDATE community_posts SET resolved = ? WHERE id = ? AND author_id = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setBoolean(1, resolved);
            ps.setInt(2, postId);
            ps.setInt(3, authorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la mise à jour du statut résolu.", e);
        }
    }

    @Override
    public boolean deletePost(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement("DELETE FROM community_posts WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la suppression de la publication.", e);
        }
    }

    private CommunityPost mapPost(ResultSet rs) throws SQLException {
        CommunityPost post = new CommunityPost();
        post.setId(rs.getInt("id"));
        post.setTitle(rs.getString("title"));
        post.setContent(rs.getString("content"));
        post.setCategory(rs.getString("category"));
        post.setSubject(rs.getString("subject"));
        post.setAuthorId(rs.getInt("author_id"));
        post.setAuthorName(rs.getString("author_name"));
        post.setAuthorMatricule(rs.getString("author_matricule"));
        post.setResolved(rs.getBoolean("resolved"));
        post.setVotesCount(rs.getInt("votes_count"));
        post.setRepliesCount(rs.getInt("replies_count"));
        Timestamp ts = rs.getTimestamp("created_at");
        post.setCreatedAt(ts == null ? null : ts.toInstant().toString());
        return post;
    }

    private CommunityReply mapReply(ResultSet rs) throws SQLException {
        CommunityReply reply = new CommunityReply();
        reply.setId(rs.getInt("id"));
        reply.setPostId(rs.getInt("post_id"));
        reply.setContent(rs.getString("content"));
        reply.setAuthorId(rs.getInt("author_id"));
        reply.setAuthorName(rs.getString("author_name"));
        reply.setAuthorMatricule(rs.getString("author_matricule"));
        reply.setAccepted(rs.getBoolean("accepted"));
        Timestamp ts = rs.getTimestamp("created_at");
        reply.setCreatedAt(ts == null ? null : ts.toInstant().toString());
        return reply;
    }
}
