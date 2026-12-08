package com.unisphere.model.career;

/**
 * Offre de stage ou de PFE dans le module UniCareer.
 */
public class InternshipOffer {

    private Integer id;
    private String title;
    private String companyName;
    private String companySector;
    private String companyWebsite;
    private String offerType;
    private String offerCategory;
    private String domain;
    private String location;
    private String city;
    private String durationLabel;
    private String description;
    private String skillsRequired;
    private String requiredLevel;
    private String deadline;
    private String status;
    private boolean demo = true;
    private String sourceNote;
    private String createdAt;

    public InternshipOffer() {
    }

    public InternshipOffer(
            Integer id,
            String title,
            String companyName,
            String offerType,
            String location,
            String description,
            String requiredLevel,
            String deadline,
            String status,
            String createdAt
    ) {
        this.id = id;
        this.title = title;
        this.companyName = companyName;
        this.offerType = offerType;
        this.offerCategory = offerType;
        this.domain = "Génie Logiciel";
        this.location = location;
        this.city = location;
        this.durationLabel = "PFE".equalsIgnoreCase(offerType) ? "5 à 6 mois" : "2 à 3 mois";
        this.description = description;
        this.skillsRequired = "";
        this.requiredLevel = requiredLevel;
        this.deadline = deadline;
        this.status = status;
        this.demo = true;
        this.sourceNote = "Offre de démonstration UniSphere";
        this.createdAt = createdAt;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getCompanySector() { return companySector; }
    public void setCompanySector(String companySector) { this.companySector = companySector; }
    public String getCompanyWebsite() { return companyWebsite; }
    public void setCompanyWebsite(String companyWebsite) { this.companyWebsite = companyWebsite; }
    public String getOfferType() { return offerType; }
    public void setOfferType(String offerType) { this.offerType = offerType; }
    public String getOfferCategory() { return offerCategory; }
    public void setOfferCategory(String offerCategory) { this.offerCategory = offerCategory; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getDurationLabel() { return durationLabel; }
    public void setDurationLabel(String durationLabel) { this.durationLabel = durationLabel; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSkillsRequired() { return skillsRequired; }
    public void setSkillsRequired(String skillsRequired) { this.skillsRequired = skillsRequired; }
    public String getRequiredLevel() { return requiredLevel; }
    public void setRequiredLevel(String requiredLevel) { this.requiredLevel = requiredLevel; }
    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isDemo() { return demo; }
    public void setDemo(boolean demo) { this.demo = demo; }
    public String getSourceNote() { return sourceNote; }
    public void setSourceNote(String sourceNote) { this.sourceNote = sourceNote; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
