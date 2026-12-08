package com.unisphere.model.resources;

/**
 * Représente une ressource pédagogique partagée dans UniResources.
 */
public class PedagogicalResource {

    private Integer id;
    private String title;
    private String description;
    private String resourceType;
    private String subject;
    private int semester;
    private String resourceUrl;
    private String xmlMetadata;
    private int authorId;
    private String authorMatricule;
    private String authorName;
    private String createdAt;

    public PedagogicalResource() {
    }

    public PedagogicalResource(
            Integer id,
            String title,
            String description,
            String resourceType,
            String subject,
            int semester,
            String resourceUrl,
            String xmlMetadata,
            int authorId,
            String authorMatricule,
            String authorName,
            String createdAt
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.resourceType = resourceType;
        this.subject = subject;
        this.semester = semester;
        this.resourceUrl = resourceUrl;
        this.xmlMetadata = xmlMetadata;
        this.authorId = authorId;
        this.authorMatricule = authorMatricule;
        this.authorName = authorName;
        this.createdAt = createdAt;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    public String getResourceUrl() { return resourceUrl; }
    public void setResourceUrl(String resourceUrl) { this.resourceUrl = resourceUrl; }
    public String getXmlMetadata() { return xmlMetadata; }
    public void setXmlMetadata(String xmlMetadata) { this.xmlMetadata = xmlMetadata; }
    public int getAuthorId() { return authorId; }
    public void setAuthorId(int authorId) { this.authorId = authorId; }
    public String getAuthorMatricule() { return authorMatricule; }
    public void setAuthorMatricule(String authorMatricule) { this.authorMatricule = authorMatricule; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
