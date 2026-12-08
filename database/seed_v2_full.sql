-- =============================================================================
-- UniSphere - Données initiales V2 pour UniCareer, UniCommunity et UniCampus
-- Utilise INSERT IGNORE / conditions sûres sans supprimer ni altérer seed.sql.
-- =============================================================================

USE unisphere_db;

-- Offres complémentaires UniCareer
INSERT INTO internship_offers (title, company_name, offer_type, location, description, required_level, deadline, status)
SELECT 'PFE - Assistant IA & Recommandation Pédagogique', 'SmartEdu Labs', 'PFE', 'Tunis',
       'Conception d''algorithmes de recommandation et scoring Java/Python pour étudiants.', 'ING3', '2027-03-20', 'OPEN'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'PFE - Assistant IA & Recommandation Pédagogique');

INSERT INTO internship_offers (title, company_name, offer_type, location, description, required_level, deadline, status)
SELECT 'Stage - Architecture Web Services SOAP/REST', 'FinTech Maghreb', 'STAGE', 'Sousse',
       'Intégration de services Jakarta EE, validation XML/XSD et tests automatisés.', 'L3', '2027-04-01', 'OPEN'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'Stage - Architecture Web Services SOAP/REST');

-- Publications UniCommunity (liées par matricule aux étudiants de seed.sql sans dépendre des IDs)
INSERT INTO community_posts (title, content, category, subject, author_id, resolved, votes_count)
SELECT 'Comment gérer un NamespaceContext en XPath Java 17 ?',
       'Mes requêtes XPath sur resources-catalog.xsd renvoient une liste vide sans préfixe. Quelle est la bonne pratique ?',
       'QUESTION', 'SOA', s.id, TRUE, 0
FROM students s
WHERE s.matricule = 'UNI-2026-001'
  AND s.role = 'STUDENT'
  AND NOT EXISTS (SELECT 1 FROM community_posts WHERE title = 'Comment gérer un NamespaceContext en XPath Java 17 ?');

INSERT INTO community_posts (title, content, category, subject, author_id, resolved, votes_count)
SELECT 'Binôme recherché pour révision Jakarta REST & Jersey 3',
       'Je prépare la soutenance SOA cette semaine, disponible en bibliothèque universitaire mardi et jeudi.',
       'ENTRAIDE', 'Jakarta EE', s.id, FALSE, 0
FROM students s
WHERE s.matricule = 'UNI-2026-002'
  AND s.role = 'STUDENT'
  AND NOT EXISTS (SELECT 1 FROM community_posts WHERE title = 'Binôme recherché pour révision Jakarta REST & Jersey 3');

INSERT INTO community_replies (post_id, content, author_id, accepted)
SELECT p.id,
       'Il faut activer factory.setNamespaceAware(true) et enregistrer un MapNamespaceContext liant le préfixe r à http://unisphere.com/xml/resources.',
       s.id, TRUE
FROM community_posts p
JOIN students s ON s.matricule = 'UNI-2026-002' AND s.role = 'STUDENT'
WHERE p.title = 'Comment gérer un NamespaceContext en XPath Java 17 ?'
  AND NOT EXISTS (SELECT 1 FROM community_replies WHERE post_id = p.id);

-- Annonces UniCampus
INSERT INTO campus_announcements (title, content, category)
SELECT 'Calendrier des soutenances de mini-projets SOA 2026-2027',
       'Les dépôts des rapports PDF et vidéos de démonstration sont ouverts sur l''espace pédagogique jusqu''à la date limite.',
       'ACADEMIQUE'
WHERE NOT EXISTS (SELECT 1 FROM campus_announcements WHERE title = 'Calendrier des soutenances de mini-projets SOA 2026-2027');

INSERT INTO campus_announcements (title, content, category)
SELECT 'Ouverture des candidatures Bourse Mobilité PFE',
       'Les étudiants de dernière année (ING3 / M2) peuvent déposer leur dossier auprès du service des stages.',
       'BOURSE'
WHERE NOT EXISTS (SELECT 1 FROM campus_announcements WHERE title = 'Ouverture des candidatures Bourse Mobilité PFE');

INSERT INTO campus_announcements (title, content, category)
SELECT 'Session d''examens S1 : affichage des salles',
       'Consultez votre espace UniStudy pour planifier vos révisions et vérifier les créneaux.',
       'EXAMEN'
WHERE NOT EXISTS (SELECT 1 FROM campus_announcements WHERE title = 'Session d''examens S1 : affichage des salles');

-- Services universitaires UniCampus
INSERT INTO campus_services (name, category, location, hours, contact_email, description)
SELECT 'Bibliothèque Centrale & Espace Numérique', 'Ressources', 'Bâtiment A - Rez-de-chaussée', 'Lun-Sam 08:00 - 19:00',
       'biblio@unisphere.edu', 'Prêt d''ouvrages, salles de travail collaboratif et accès aux bases scientifiques.'
WHERE NOT EXISTS (SELECT 1 FROM campus_services WHERE name = 'Bibliothèque Centrale & Espace Numérique');

INSERT INTO campus_services (name, category, location, hours, contact_email, description)
SELECT 'Bureau des Stages & PFE (Career Center)', 'Orientation', 'Bâtiment B - Bureau 204', 'Lun-Ven 08:30 - 16:30',
       'stages@unisphere.edu', 'Validation des conventions, relecture de CV et mise en relation entreprises.'
WHERE NOT EXISTS (SELECT 1 FROM campus_services WHERE name = 'Bureau des Stages & PFE (Career Center)');

INSERT INTO campus_services (name, category, location, hours, contact_email, description)
SELECT 'Service Scolarité & Attestations', 'Administratif', 'Bloc Administratif - Guichet 2', 'Lun-Ven 08:30 - 15:30',
       'scolarite@unisphere.edu', 'Délivrance des attestations de présence, relevés et cartes étudiantes.'
WHERE NOT EXISTS (SELECT 1 FROM campus_services WHERE name = 'Service Scolarité & Attestations');

-- Événements UniCampus
INSERT INTO campus_events (title, event_date, location, category, capacity, description)
SELECT 'Forum Entreprises & Journée PFE 2027', '2027-01-15 09:30:00', 'Grand Hall Universitaire', 'Carrière', 200,
       'Rencontrez plus de 30 entreprises partenaires proposant des stages et sujets PFE.'
WHERE NOT EXISTS (SELECT 1 FROM campus_events WHERE title = 'Forum Entreprises & Journée PFE 2027');

INSERT INTO campus_events (title, event_date, location, category, capacity, description)
SELECT 'Atelier Pratique : Architectures SOA & IA Appliquée', '2026-12-22 14:00:00', 'Salle Conférence C1', 'Tech & IA', 80,
       'Démonstration d''intégration SOAP/REST et moteur de recommandation pour étudiants.'
WHERE NOT EXISTS (SELECT 1 FROM campus_events WHERE title = 'Atelier Pratique : Architectures SOA & IA Appliquée');
