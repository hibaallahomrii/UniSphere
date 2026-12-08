-- =============================================================================
-- UniSphere - Jeu de données initial pour tests et démonstration (Phase 1)
-- =============================================================================

USE unisphere_db;

INSERT INTO students (matricule, first_name, last_name, email, password_hash, major, academic_level, semester, role, active)
VALUES
    ('UNI-2026-001', 'Salma', 'Benali', 'salma.benali@unisphere.edu', 'demo_hash_salma', 'Génie Logiciel', 'ING3', 5, 'STUDENT', TRUE),
    ('UNI-2026-002', 'Youssef', 'Khelifi', 'youssef.khelifi@unisphere.edu', 'demo_hash_youssef', 'Systèmes Distribués', 'L3', 5, 'STUDENT', TRUE),
    ('UNI-ADMIN-01', 'Nadia', 'Mansouri', 'admin@unisphere.edu', 'demo_hash_admin', 'Administration', 'STAFF', 1, 'ADMIN', TRUE);

INSERT INTO courses (code, title, semester, credits, student_id)
VALUES
    ('SOA-301', 'Architecture Orientée Services (SOA)', 5, 4, 1),
    ('JEE-302', 'Développement Jakarta EE & Web Services', 5, 4, 1),
    ('BDD-303', 'Bases de Données Avancées', 5, 3, 2);

INSERT INTO study_tasks (title, description, due_date, priority, status, course_id, student_id)
VALUES
    ('Rédiger le schéma XSD étudiant', 'Définir les éléments complexes et restrictions XSD', '2026-12-12', 'HIGH', 'IN_PROGRESS', 1, 1),
    ('Tester le WSDL avec SoapUI', 'Vérifier les opérations CRUD de UniStudentService', '2026-12-15', 'HIGH', 'TODO', 1, 1),
    ('Réviser Jersey JAX-RS', 'Préparer les endpoints REST JSON et XML', '2026-12-18', 'MEDIUM', 'TODO', 2, 1),
    ('Optimiser les index MySQL', 'Ajouter les index sur les clés étrangères', '2026-12-20', 'LOW', 'DONE', 3, 2);

INSERT INTO resources (title, description, resource_type, subject, semester, resource_url, xml_metadata, author_id)
VALUES
    (
        'Support complet XML, XSD et XPath',
        'Cours détaillé avec exemples de validation XSD et expressions XPath',
        'COURS',
        'SOA',
        5,
        'https://unisphere.edu/docs/soa-xml-xsd-xpath.pdf',
        '<resource type="COURS" semester="5"><subject>SOA</subject><language>FR</language></resource>',
        1
    ),
    (
        'TD1 - Création d''un service SOAP avec JAX-WS',
        'Série d''exercices pratiques sur @WebService et JAXB',
        'TD',
        'SOA',
        5,
        'https://unisphere.edu/docs/td1-jaxws-soap.pdf',
        '<resource type="TD" semester="5"><subject>SOA</subject><language>FR</language></resource>',
        1
    ),
    (
        'Fiche révision Jakarta REST (Jersey 3.1)',
        'Résumé des annotations @Path, @GET, @POST, @PUT, @DELETE',
        'RESUME',
        'Jakarta EE',
        5,
        'https://unisphere.edu/docs/fiche-jersey-3.pdf',
        '<resource type="RESUME" semester="5"><subject>Jakarta EE</subject><language>FR</language></resource>',
        2
    );

INSERT INTO internship_offers (title, company_name, offer_type, location, description, required_level, deadline, status)
VALUES
    (
        'PFE - Plateforme Microservices Java & React',
        'TechNova Solutions',
        'PFE',
        'Tunis',
        'Conception et développement d''une plateforme SOA hybride SOAP/REST avec Java 17 et React.',
        'ING3',
        '2027-02-28',
        'OPEN'
    ),
    (
        'Stage d''été - Développeur Full-Stack TypeScript',
        'CloudCampus Lab',
        'STAGE',
        'Sfax',
        'Participation au développement d''une interface pédagogique React + API REST.',
        'L3',
        '2027-03-15',
        'OPEN'
    ),
    (
        'PFE - Intégration SI & Flux XML/XSD',
        'DataBridge Consulting',
        'PFE',
        'Télétravail',
        'Validation de flux métiers XML, schémas XSD et interopérabilité SOAP.',
        'M2',
        '2027-01-31',
        'OPEN'
    );

INSERT INTO applications (student_id, offer_id, status, motivation_note)
VALUES
    (1, 1, 'PENDING', 'Très motivée par l''architecture SOA Java 17 et React TypeScript.');
