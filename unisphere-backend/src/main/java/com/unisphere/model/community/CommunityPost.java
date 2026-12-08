package com.unisphere.model.community;

import java.util.List;

/**
 * Publication d'entraide ou de question étudiante (UniCommunity).
 */
public class CommunityPost {

    private Integer id;
    private String title;
    private String content;
    private String category;
    private String subject;
    private int authorId;
    private String authorName;
    private String authorMatricule;
    private boolean resolved;
    private int votesCount;
    private int repliesCount;
    private String createdAt;
    private List<CommunityReply> replies;

    public CommunityPost() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public int getAuthorId() { return authorId; }
    public void setAuthorId(int authorId) { this.authorId = authorId; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public String getAuthorMatricule() { return authorMatricule; }
    public void setAuthorMatricule(String authorMatricule) { this.authorMatricule = authorMatricule; }
    public boolean isResolved() { return resolved; }
    public void setResolved(boolean resolved) { this.resolved = resolved; }
    public int getVotesCount() { return votesCount; }
    public void setVotesCount(int votesCount) { this.votesCount = votesCount; }
    public int getRepliesCount() { return repliesCount; }
    public void setRepliesCount(int repliesCount) { this.repliesCount = repliesCount; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public List<CommunityReply> getReplies() { return replies; }
    public void setReplies(List<CommunityReply> replies) { this.replies = replies; }
}
