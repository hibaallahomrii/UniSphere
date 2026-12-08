package com.unisphere.model.skills;

/**
 * Proposition et suivi d'échange de compétences entre deux étudiants dans UniSkills.
 */
public class SkillExchange {

    private Integer id;
    private int requesterId;
    private String requesterName;
    private String requesterMatricule;
    private int providerId;
    private String providerName;
    private String providerMatricule;
    private String offeredSkill;
    private String requestedSkill;
    private String message;
    private String proposedSchedule;
    private String status;
    private Integer rating;
    private String review;
    private String createdAt;
    private String updatedAt;

    public SkillExchange() {
    }

    public SkillExchange(
            Integer id,
            int requesterId,
            String requesterName,
            String requesterMatricule,
            int providerId,
            String providerName,
            String providerMatricule,
            String offeredSkill,
            String requestedSkill,
            String message,
            String proposedSchedule,
            String status,
            Integer rating,
            String review,
            String createdAt,
            String updatedAt
    ) {
        this.id = id;
        this.requesterId = requesterId;
        this.requesterName = requesterName;
        this.requesterMatricule = requesterMatricule;
        this.providerId = providerId;
        this.providerName = providerName;
        this.providerMatricule = providerMatricule;
        this.offeredSkill = offeredSkill;
        this.requestedSkill = requestedSkill;
        this.message = message;
        this.proposedSchedule = proposedSchedule;
        this.status = status;
        this.rating = rating;
        this.review = review;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public int getRequesterId() { return requesterId; }
    public void setRequesterId(int requesterId) { this.requesterId = requesterId; }
    public String getRequesterName() { return requesterName; }
    public void setRequesterName(String requesterName) { this.requesterName = requesterName; }
    public String getRequesterMatricule() { return requesterMatricule; }
    public void setRequesterMatricule(String requesterMatricule) { this.requesterMatricule = requesterMatricule; }
    public int getProviderId() { return providerId; }
    public void setProviderId(int providerId) { this.providerId = providerId; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public String getProviderMatricule() { return providerMatricule; }
    public void setProviderMatricule(String providerMatricule) { this.providerMatricule = providerMatricule; }
    public String getOfferedSkill() { return offeredSkill; }
    public void setOfferedSkill(String offeredSkill) { this.offeredSkill = offeredSkill; }
    public String getRequestedSkill() { return requestedSkill; }
    public void setRequestedSkill(String requestedSkill) { this.requestedSkill = requestedSkill; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getProposedSchedule() { return proposedSchedule; }
    public void setProposedSchedule(String proposedSchedule) { this.proposedSchedule = proposedSchedule; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getReview() { return review; }
    public void setReview(String review) { this.review = review; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
