package com.unisphere.business;

import com.unisphere.dao.JdbcResourceDAO;
import com.unisphere.dao.JdbcStudentDAO;
import com.unisphere.dao.ResourceDAO;
import com.unisphere.dao.StudentDAO;
import com.unisphere.model.resources.PedagogicalResource;
import com.unisphere.model.student.Student;
import com.unisphere.xml.XPathHelper;
import com.unisphere.xml.XmlValidator;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Couche métier du module UniResources.
 * Gère le partage pédagogique, le contrôle de propriété auteur,
 * la génération/validation XML-XSD du catalogue et les requêtes XPath.
 */
public class ResourceBusiness {

    private static final String RESOURCES_XSD = "xsd/resources-catalog.xsd";
    private static final String RESOURCES_NS = "http://unisphere.com/xml/resources";
    private static final Set<String> ALLOWED_TYPES = Set.of("COURS", "TD", "TP", "EXAMEN", "RESUME");

    private final ResourceDAO resourceDAO;
    private final StudentDAO studentDAO;

    public ResourceBusiness() {
        this(new JdbcResourceDAO(), new JdbcStudentDAO());
    }

    public ResourceBusiness(ResourceDAO resourceDAO, StudentDAO studentDAO) {
        this.resourceDAO = resourceDAO;
        this.studentDAO = studentDAO;
    }

    public List<PedagogicalResource> searchResources(String type, String subject, Integer semester, String query) {
        String normalizedType = null;
        if (type != null && !type.isBlank()) {
            normalizedType = type.trim().toUpperCase(Locale.ROOT);
            if (!ALLOWED_TYPES.contains(normalizedType)) {
                throw new BusinessException("Type de ressource invalide : " + normalizedType);
            }
        }
        if (semester != null && (semester < 1 || semester > 10)) {
            throw new BusinessException("Le semestre doit être compris entre 1 et 10.");
        }
        return resourceDAO.findAll(normalizedType, subject, semester, query);
    }

    public PedagogicalResource getById(int id) {
        return resourceDAO.findById(id)
                .orElseThrow(() -> new BusinessException("Ressource introuvable.", 404));
    }

    public PedagogicalResource createResource(int authenticatedStudentId, PedagogicalResource input) {
        Student author = requireActiveStudent(authenticatedStudentId);
        PedagogicalResource sanitized = validateInput(authenticatedStudentId, input);
        sanitized.setAuthorMatricule(author.getMatricule());
        return resourceDAO.create(sanitized);
    }

    public PedagogicalResource updateResource(int authenticatedStudentId, int id, PedagogicalResource input) {
        requireActiveStudent(authenticatedStudentId);
        PedagogicalResource existing = getById(id);
        if (existing.getAuthorId() != authenticatedStudentId) {
            throw new BusinessException("Seul l'étudiant auteur peut modifier cette ressource.", 403);
        }
        PedagogicalResource sanitized = validateInput(authenticatedStudentId, input);
        sanitized.setId(existing.getId());
        resourceDAO.update(sanitized);
        return getById(existing.getId());
    }

    public void deleteResource(int authenticatedStudentId, int id) {
        requireActiveStudent(authenticatedStudentId);
        PedagogicalResource existing = getById(id);
        if (existing.getAuthorId() != authenticatedStudentId) {
            throw new BusinessException("Seul l'étudiant auteur peut supprimer cette ressource.", 403);
        }
        if (!resourceDAO.delete(existing.getId())) {
            throw new BusinessException("Ressource introuvable.", 404);
        }
    }

    public String exportCatalogXml() {
        List<PedagogicalResource> all = resourceDAO.findAll(null, null, null, null);
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<resourcesCatalog xmlns=\"").append(RESOURCES_NS).append("\" version=\"1.0\">\n");
        for (PedagogicalResource res : all) {
            xml.append("    <resource id=\"").append(res.getId() == null ? 0 : res.getId())
                    .append("\" type=\"").append(escapeXml(res.getResourceType()))
                    .append("\" semester=\"").append(res.getSemester()).append("\">\n");
            xml.append("        <title>").append(escapeXml(res.getTitle())).append("</title>\n");
            if (res.getDescription() != null && !res.getDescription().isBlank()) {
                xml.append("        <description>").append(escapeXml(res.getDescription())).append("</description>\n");
            }
            xml.append("        <subject>").append(escapeXml(res.getSubject())).append("</subject>\n");
            xml.append("        <resourceUrl>").append(escapeXml(res.getResourceUrl())).append("</resourceUrl>\n");
            String matricule = res.getAuthorMatricule() == null ? "UNI-2026-000" : res.getAuthorMatricule();
            xml.append("        <authorMatricule>").append(escapeXml(matricule)).append("</authorMatricule>\n");
            xml.append("    </resource>\n");
        }
        xml.append("</resourcesCatalog>\n");
        String result = xml.toString();
        XmlValidator.validate(result, RESOURCES_XSD);
        return result;
    }

    public List<String> validateCatalogXml(String xmlContent) {
        try {
            return XmlValidator.validateAllErrors(xmlContent, RESOURCES_XSD);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), 400);
        }
    }

    public List<String> searchByXPath(String xmlOrNull, String expression) {
        if (expression == null || expression.isBlank()) {
            throw new BusinessException("L'expression XPath est obligatoire.");
        }
        String xml = (xmlOrNull == null || xmlOrNull.isBlank()) ? exportCatalogXml() : xmlOrNull;
        try {
            return XPathHelper.evaluateFlexible(xml, expression.trim(), Map.of("r", RESOURCES_NS));
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), 400);
        }
    }

    private Student requireActiveStudent(int studentId) {
        Student student = studentDAO.findStudentById(studentId)
                .orElseThrow(() -> new BusinessException("Étudiant introuvable ou non autorisé.", 403));
        if (!student.isActive() || !"STUDENT".equalsIgnoreCase(student.getRole())) {
            throw new BusinessException("Accès réservé aux étudiants actifs.", 403);
        }
        return student;
    }

    private PedagogicalResource validateInput(int authorId, PedagogicalResource input) {
        if (input == null) {
            throw new BusinessException("Les informations de la ressource sont obligatoires.");
        }
        String title = requireRange(input.getTitle(), "Le titre", 2, 180);
        String subject = requireRange(input.getSubject(), "La matière", 2, 100);
        String url = requireRange(input.getResourceUrl(), "L'URL de la ressource", 5, 500);
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            throw new BusinessException("L'URL doit commencer par http:// ou https://.");
        }
        if (input.getResourceType() == null || input.getResourceType().isBlank()) {
            throw new BusinessException("Le type de ressource est obligatoire.");
        }
        String type = input.getResourceType().trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_TYPES.contains(type)) {
            throw new BusinessException("Type invalide. Valeurs autorisées : " + ALLOWED_TYPES);
        }
        if (input.getSemester() < 1 || input.getSemester() > 10) {
            throw new BusinessException("Le semestre doit être compris entre 1 et 10.");
        }

        String description = input.getDescription() == null ? "" : input.getDescription().trim();
        String xmlMeta = input.getXmlMetadata();
        if (xmlMeta == null || xmlMeta.isBlank()) {
            xmlMeta = "<resource type=\"" + escapeXml(type) + "\" semester=\"" + input.getSemester()
                    + "\"><subject>" + escapeXml(subject) + "</subject></resource>";
        }

        PedagogicalResource res = new PedagogicalResource();
        res.setTitle(title);
        res.setDescription(description);
        res.setResourceType(type);
        res.setSubject(subject);
        res.setSemester(input.getSemester());
        res.setResourceUrl(url);
        res.setXmlMetadata(xmlMeta);
        res.setAuthorId(authorId);
        return res;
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

    private String escapeXml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
