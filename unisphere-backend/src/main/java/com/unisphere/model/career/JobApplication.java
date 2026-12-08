package com.unisphere.model.career;

/**
 * Candidature d'un étudiant à une offre de stage ou de PFE (UniCareer).
 */
public class JobApplication {

    private Integer id;
    private int studentId;
    private int offerId;
    private String offerTitle;
    private String companyName;
    private String offerType;
    private String status;
    private String motivationNote;
    private String appliedAt;

    public JobApplication() {
    }

    public JobApplication(
            Integer id,
            int studentId,
            int offerId,
            String offerTitle,
            String companyName,
            String offerType,
            String status,
            String motivationNote,
            String appliedAt
    ) {
        this.id = id;
        this.studentId = studentId;
        this.offerId = offerId;
        this.offerTitle = offerTitle;
        this.companyName = companyName;
        this.offerType = offerType;
        this.status = status;
        this.motivationNote = motivationNote;
        this.appliedAt = appliedAt;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public int getOfferId() { return offerId; }
    public void setOfferId(int offerId) { this.offerId = offerId; }
    public String getOfferTitle() { return offerTitle; }
    public void setOfferTitle(String offerTitle) { this.offerTitle = offerTitle; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getOfferType() { return offerType; }
    public void setOfferType(String offerType) { this.offerType = offerType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMotivationNote() { return motivationNote; }
    public void setMotivationNote(String motivationNote) { this.motivationNote = motivationNote; }
    public String getAppliedAt() { return appliedAt; }
    public void setAppliedAt(String appliedAt) { this.appliedAt = appliedAt; }
}
