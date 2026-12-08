package com.unisphere.model.community;

/**
 * Réponse d'un étudiant sur une publication UniCommunity.
 */
public class CommunityReply {

    private Integer id;
    private int postId;
    private String content;
    private int authorId;
    private String authorName;
    private String authorMatricule;
    private boolean accepted;
    private String createdAt;

    public CommunityReply() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public int getPostId() { return postId; }
    public void setPostId(int postId) { this.postId = postId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public int getAuthorId() { return authorId; }
    public void setAuthorId(int authorId) { this.authorId = authorId; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public String getAuthorMatricule() { return authorMatricule; }
    public void setAuthorMatricule(String authorMatricule) { this.authorMatricule = authorMatricule; }
    public boolean isAccepted() { return accepted; }
    public void setAccepted(boolean accepted) { this.accepted = accepted; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
