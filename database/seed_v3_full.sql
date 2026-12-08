-- =============================================================================
-- UniSphere - Jeu de données enrichi V3 (Multi-domaines, Entreprises tunisiennes, UniSkills)
-- 100% idempotent : n'altère ni ne supprime aucune donnée existante.
-- =============================================================================

USE unisphere_db;

-- -----------------------------------------------------------------------------
-- 1. Profils étudiants complémentaires de démonstration (pour UniSkills & Entraide)
-- -----------------------------------------------------------------------------
INSERT INTO students (matricule, first_name, last_name, email, password_hash, major, academic_level, semester, role, active)
SELECT 'UNI-2026-004', 'Amine', 'Gharbi', 'amine.gharbi@unisphere.edu', 'demo_profile_locked', 'Réseaux & Télécommunications', 'ING2', 4, 'STUDENT', TRUE
WHERE NOT EXISTS (SELECT 1 FROM students WHERE matricule = 'UNI-2026-004');

INSERT INTO students (matricule, first_name, last_name, email, password_hash, major, academic_level, semester, role, active)
SELECT 'UNI-2026-005', 'Meriem', 'Jaziri', 'meriem.jaziri@unisphere.edu', 'demo_profile_locked', 'Mathématiques Appliquées & Data', 'M1', 2, 'STUDENT', TRUE
WHERE NOT EXISTS (SELECT 1 FROM students WHERE matricule = 'UNI-2026-005');

INSERT INTO students (matricule, first_name, last_name, email, password_hash, major, academic_level, semester, role, active)
SELECT 'UNI-2026-006', 'Karim', 'Bouazizi', 'karim.bouazizi@unisphere.edu', 'demo_profile_locked', 'Design Numérique & Multimédia', 'L3', 5, 'STUDENT', TRUE
WHERE NOT EXISTS (SELECT 1 FROM students WHERE matricule = 'UNI-2026-006');

INSERT INTO students (matricule, first_name, last_name, email, password_hash, major, academic_level, semester, role, active)
SELECT 'UNI-2026-007', 'Syrine', 'Chaabane', 'syrine.chaabane@unisphere.edu', 'demo_profile_locked', 'Informatique de Gestion', 'L2', 4, 'STUDENT', TRUE
WHERE NOT EXISTS (SELECT 1 FROM students WHERE matricule = 'UNI-2026-007');

INSERT INTO students (matricule, first_name, last_name, email, password_hash, major, academic_level, semester, role, active)
SELECT 'UNI-2026-008', 'Mehdi', 'Ayari', 'mehdi.ayari@unisphere.edu', 'demo_profile_locked', 'Systèmes Embarqués & IoT', 'ING3', 5, 'STUDENT', TRUE
WHERE NOT EXISTS (SELECT 1 FROM students WHERE matricule = 'UNI-2026-008');

-- -----------------------------------------------------------------------------
-- 2. Matières et tâches variées dans UniStudy (Math, Anglais, Réseaux, BDD, Web, Algo, Stats)
-- -----------------------------------------------------------------------------
INSERT INTO courses (code, title, semester, credits, student_id)
SELECT 'MAT-204', 'Probabilités, Statistiques & Analyse de Données', 5, 4, s.id
FROM students s
WHERE s.matricule = 'UNI-2026-001'
  AND NOT EXISTS (SELECT 1 FROM courses WHERE code = 'MAT-204' AND student_id = s.id);

INSERT INTO courses (code, title, semester, credits, student_id)
SELECT 'ANG-301', 'Anglais Professionnel & Préparation TOEIC', 5, 2, s.id
FROM students s
WHERE s.matricule = 'UNI-2026-001'
  AND NOT EXISTS (SELECT 1 FROM courses WHERE code = 'ANG-301' AND student_id = s.id);

INSERT INTO courses (code, title, semester, credits, student_id)
SELECT 'RES-305', 'Réseaux Avancés, Routage & Sécurité IP', 5, 4, s.id
FROM students s
WHERE s.matricule = 'UNI-2026-001'
  AND NOT EXISTS (SELECT 1 FROM courses WHERE code = 'RES-305' AND student_id = s.id);

INSERT INTO courses (code, title, semester, credits, student_id)
SELECT 'ALG-202', 'Algorithmique Avancée & Théorie des Graphes', 5, 4, s.id
FROM students s
WHERE s.matricule = 'UNI-2026-001'
  AND NOT EXISTS (SELECT 1 FROM courses WHERE code = 'ALG-202' AND student_id = s.id);

INSERT INTO study_tasks (title, description, due_date, priority, status, course_id, student_id)
SELECT 'TD Statistiques : tests d''hypothèses et régression',
       'Résoudre les exercices 1 à 5 sur les tests du Chi-2 et intervalles de confiance.',
       DATE_ADD(CURDATE(), INTERVAL 2 DAY), 'HIGH', 'TODO', c.id, s.id
FROM students s
JOIN courses c ON c.student_id = s.id AND c.code = 'MAT-204'
WHERE s.matricule = 'UNI-2026-001'
  AND NOT EXISTS (SELECT 1 FROM study_tasks WHERE title = 'TD Statistiques : tests d''hypothèses et régression' AND student_id = s.id);

INSERT INTO study_tasks (title, description, due_date, priority, status, course_id, student_id)
SELECT 'Oral d''anglais technique : soutenance PFE',
       'Préparer un pitch de 4 minutes et relire le vocabulaire IT & gestion de projet.',
       DATE_ADD(CURDATE(), INTERVAL 4 DAY), 'MEDIUM', 'IN_PROGRESS', c.id, s.id
FROM students s
JOIN courses c ON c.student_id = s.id AND c.code = 'ANG-301'
WHERE s.matricule = 'UNI-2026-001'
  AND NOT EXISTS (SELECT 1 FROM study_tasks WHERE title = 'Oral d''anglais technique : soutenance PFE' AND student_id = s.id);

INSERT INTO study_tasks (title, description, due_date, priority, status, course_id, student_id)
SELECT 'TP Routage OSPF & VLAN sous Cisco Packet Tracer',
       'Configurer l''interconnexion inter-VLAN et tester la redondance.',
       DATE_ADD(CURDATE(), INTERVAL 6 DAY), 'MEDIUM', 'TODO', c.id, s.id
FROM students s
JOIN courses c ON c.student_id = s.id AND c.code = 'RES-305'
WHERE s.matricule = 'UNI-2026-001'
  AND NOT EXISTS (SELECT 1 FROM study_tasks WHERE title = 'TP Routage OSPF & VLAN sous Cisco Packet Tracer' AND student_id = s.id);

INSERT INTO study_tasks (title, description, due_date, priority, status, course_id, student_id)
SELECT 'Implémenter Dijkstra et A* en graphes pondérés',
       'Comparer les temps d''exécution sur graphes clairsemés et denses.',
       DATE_ADD(CURDATE(), INTERVAL 9 DAY), 'LOW', 'TODO', c.id, s.id
FROM students s
JOIN courses c ON c.student_id = s.id AND c.code = 'ALG-202'
WHERE s.matricule = 'UNI-2026-001'
  AND NOT EXISTS (SELECT 1 FROM study_tasks WHERE title = 'Implémenter Dijkstra et A* en graphes pondérés' AND student_id = s.id);

-- -----------------------------------------------------------------------------
-- 3. UniCareer : Enrichissement des offres existantes + Offres démo entreprises tunisiennes
--    Note transparente : is_demo = TRUE pour toutes les offres de démonstration.
-- -----------------------------------------------------------------------------
UPDATE internship_offers
SET offer_category = 'PFE',
    domain = 'Génie Logiciel',
    city = 'Tunis',
    duration_label = '6 mois',
    skills_required = 'Java 17, React, TypeScript, MySQL',
    company_sector = 'Services Numériques (Démo)',
    is_demo = TRUE,
    source_note = 'Offre de démonstration UniSphere (jeu initial)'
WHERE title = 'PFE - Plateforme Microservices Java & React';

UPDATE internship_offers
SET offer_category = 'STAGE_ETE',
    domain = 'Développement Web',
    city = 'Sfax',
    duration_label = '2 mois',
    skills_required = 'TypeScript, React, HTML/CSS, Git',
    company_sector = 'EdTech (Démo)',
    is_demo = TRUE,
    source_note = 'Offre de démonstration UniSphere (jeu initial)'
WHERE title = 'Stage d''été - Développeur Full-Stack TypeScript';

UPDATE internship_offers
SET offer_category = 'PFE',
    domain = 'Systèmes d''Information',
    city = 'Ariana',
    duration_label = '5 à 6 mois',
    skills_required = 'Java, Architecture SI, SQL, APIs',
    company_sector = 'Conseil SI (Démo)',
    is_demo = TRUE,
    source_note = 'Offre de démonstration UniSphere (jeu initial)'
WHERE title = 'PFE - Intégration SI & Flux XML/XSD';

INSERT INTO internship_offers (
    title, company_name, company_sector, company_website, offer_type, offer_category, domain,
    location, city, duration_label, description, skills_required, required_level, deadline, status, is_demo, source_note
)
SELECT 'PFE - Plateforme FinTech & Gestion de Portefeuille Java / React',
       'Vermeg', 'Logiciels Financiers & Bancaires', 'https://www.vermeg.com',
       'PFE', 'PFE', 'FinTech & Génie Logiciel',
       'Tunis — Les Berges du Lac', 'Tunis', '6 mois',
       'Conception d''un module de suivi d''actifs financiers, workflows temps réel et tableau de bord analytique au sein des équipes R&D de Vermeg à Tunis.',
       'Java 17, Spring/Jakarta EE, React, PostgreSQL/MySQL, Tests unitaires',
       'ING3', '2027-02-25', 'OPEN', TRUE,
       'Offre de démonstration UniSphere — Entreprise réelle vérifiée opérant aux Berges du Lac, Tunis'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'PFE - Plateforme FinTech & Gestion de Portefeuille Java / React');

INSERT INTO internship_offers (
    title, company_name, company_sector, company_website, offer_type, offer_category, domain,
       location, city, duration_label, description, skills_required, required_level, deadline, status, is_demo, source_note
)
SELECT 'PFE - Supervision IoT & Systèmes Embarqués Connectés',
       'Telnet Holding', 'Ingénierie R&D, Embarqué & Télécoms', 'https://groupe-telnet.com',
       'PFE', 'PFE', 'Systèmes Embarqués & IoT',
       'Tunis — Technocentre du Lac', 'Tunis', '5 à 6 mois',
       'Développement d''une passerelle de télémétrie IoT sécurisée et tableau de supervision temps réel pour équipements connectés.',
       'C/C++, Python, MQTT, Linux Embarqué, React',
       'ING3', '2027-03-05', 'OPEN', TRUE,
       'Offre de démonstration UniSphere — Entreprise réelle vérifiée opérant à Tunis'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'PFE - Supervision IoT & Systèmes Embarqués Connectés');

INSERT INTO internship_offers (
    title, company_name, company_sector, company_website, offer_type, offer_category, domain,
       location, city, duration_label, description, skills_required, required_level, deadline, status, is_demo, source_note
)
SELECT 'Stage d''été - Développement Portail Digital & APIs Cloud',
       'Sofrecom Tunisie', 'Conseil Télécoms & Transformation Digitale', 'https://www.sofrecom.com',
       'STAGE', 'STAGE_ETE', 'Cloud & Développement Web',
       'Sfax — Technopole de Sfax', 'Sfax', '2 mois',
       'Participation à la création de composants web accessibles, intégration d''APIs et automatisation CI/CD sur les plateformes Sofrecom Tunisie.',
       'TypeScript, React, Java, Docker, GitLab CI',
       'L3', '2027-04-15', 'OPEN', TRUE,
       'Offre de démonstration UniSphere — Entreprise réelle vérifiée opérant à Tunis et Sfax'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'Stage d''été - Développement Portail Digital & APIs Cloud');

INSERT INTO internship_offers (
    title, company_name, company_sector, company_website, offer_type, offer_category, domain,
       location, city, duration_label, description, skills_required, required_level, deadline, status, is_demo, source_note
)
SELECT 'Stage Obligatoire - Analytique Réseau & Qualité de Service Mobile',
       'Ooredoo Tunisie', 'Télécommunications & Services Numériques', 'https://www.ooredoo.tn',
       'STAGE', 'STAGE_OBLIGATOIRE', 'Réseaux & Data Analytics',
       'Tunis — Charguia II', 'Tunis', '3 mois',
       'Analyse d''indicateurs de performance réseau 4G/5G et construction de tableaux de bord de détection d''anomalies.',
       'Python, SQL, Power BI / DataViz, Réseaux Mobiles',
       'ING2', '2027-03-30', 'OPEN', TRUE,
       'Offre de démonstration UniSphere — Opérateur réel vérifié en Tunisie'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'Stage Obligatoire - Analytique Réseau & Qualité de Service Mobile');

INSERT INTO internship_offers (
    title, company_name, company_sector, company_website, offer_type, offer_category, domain,
       location, city, duration_label, description, skills_required, required_level, deadline, status, is_demo, source_note
)
SELECT 'Stage d''Initiation - Support SI & Administration Bases de Données',
       'Tunisie Telecom', 'Opérateur National Télécoms & SI', 'https://www.tunisietelecom.tn',
       'STAGE', 'STAGE_INITIATION', 'Bases de Données & SI',
       'Sousse — Direction Régionale', 'Sousse', '1 mois',
       'Découverte de l''exploitation d''applications métiers, requêtage SQL, automatisation de rapports hebdomadaires et support utilisateur.',
       'SQL, MySQL, Linux, Bureautique avancée',
       'L1', '2027-05-10', 'OPEN', TRUE,
       'Offre de démonstration UniSphere — Entreprise réelle vérifiée opérant en Tunisie'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'Stage d''Initiation - Support SI & Administration Bases de Données');

INSERT INTO internship_offers (
    title, company_name, company_sector, company_website, offer_type, offer_category, domain,
       location, city, duration_label, description, skills_required, required_level, deadline, status, is_demo, source_note
)
SELECT 'PFE - Assistant IA & Fiabilité des Agents Conversationnels',
       'Orange Tunisie', 'Télécoms, Innovation & Orange Digital Center', 'https://www.orange.tn',
       'PFE', 'PFE', 'Intelligence Artificielle & Data',
       'Tunis — Centre Urbain Nord', 'Tunis', '6 mois',
       'Conception d''un pipeline d''évaluation et de sécurisation d''assistants conversationnels orientés service client au sein des équipes digitales.',
       'Python, NLP, API LLM, FastAPI / Java, Évaluation IA',
       'M2', '2027-02-20', 'OPEN', TRUE,
       'Offre de démonstration UniSphere — Entreprise réelle vérifiée opérant en Tunisie'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'PFE - Assistant IA & Fiabilité des Agents Conversationnels');

INSERT INTO internship_offers (
    title, company_name, company_sector, company_website, offer_type, offer_category, domain,
       location, city, duration_label, description, skills_required, required_level, deadline, status, is_demo, source_note
)
SELECT 'Stage Obligatoire - Traçabilité Industrielle & Supervision Web',
       'Sagemcom Tunisie', 'Industrie High-Tech, Énergie & Smart Grids', 'https://www.sagemcom.com',
       'STAGE', 'STAGE_OBLIGATOIRE', 'Développement Logiciel & Industrie 4.0',
       'Ben Arous — Mégrine / Ezzahra', 'Ben Arous', '3 à 4 mois',
       'Développement d''une interface de suivi de production et d''indicateurs qualité pour lignes d''assemblage électroniques.',
       'C# / Java, SQL Server / MySQL, React, REST API',
       'ING2', '2027-03-18', 'OPEN', TRUE,
       'Offre de démonstration UniSphere — Entreprise réelle vérifiée opérant à Ben Arous'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'Stage Obligatoire - Traçabilité Industrielle & Supervision Web');

INSERT INTO internship_offers (
    title, company_name, company_sector, company_website, offer_type, offer_category, domain,
       location, city, duration_label, description, skills_required, required_level, deadline, status, is_demo, source_note
)
SELECT 'PFE - Optimisation par Apprentissage par Renforcement & GPU',
       'InstaDeep', 'Intelligence Artificielle Décisionnelle', 'https://www.instadeep.com',
       'PFE', 'PFE', 'Intelligence Artificielle & Data',
       'Tunis — Lac 1', 'Tunis', '6 mois',
       'Modélisation de problèmes d''optimisation combinatoire et évaluation de performances sur benchmarks académiques.',
       'Python, PyTorch / JAX, Mathématiques Appliquées, Git',
       'ING3', '2027-02-15', 'OPEN', TRUE,
       'Offre de démonstration UniSphere — Entreprise réelle vérifiée née et opérant à Tunis'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'PFE - Optimisation par Apprentissage par Renforcement & GPU');

INSERT INTO internship_offers (
    title, company_name, company_sector, company_website, offer_type, offer_category, domain,
       location, city, duration_label, description, skills_required, required_level, deadline, status, is_demo, source_note
)
SELECT 'Stage d''Observation - Découverte des Métiers Produit SaaS FinTech',
       'Expensya', 'SaaS FinTech & Automatisation des Dépenses', 'https://www.expensya.com',
       'STAGE', 'STAGE_OBSERVATION', 'Produit & FinTech',
       'Ariana — Pôle Technologique El Ghazala', 'Ariana', '1 mois',
       'Immersion auprès des équipes produit, QA et développement web pour découvrir le cycle complet d''une application SaaS internationale.',
       'Culture Web, Bases algorithmiques, Travail en équipe Agile',
       'L2', '2027-05-01', 'OPEN', TRUE,
       'Offre de démonstration UniSphere — Entreprise réelle vérifiée opérant en Tunisie'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'Stage d''Observation - Découverte des Métiers Produit SaaS FinTech');

INSERT INTO internship_offers (
    title, company_name, company_sector, company_website, offer_type, offer_category, domain,
       location, city, duration_label, description, skills_required, required_level, deadline, status, is_demo, source_note
)
SELECT 'Stage d''été - Administration Réseaux & Cybersécurité Périmétrique',
       'Tunisie Telecom', 'Opérateur National Télécoms & SI', 'https://www.tunisietelecom.tn',
       'STAGE', 'STAGE_ETE', 'Cybersécurité & Réseaux',
       'Monastir — Centre Technique Régional', 'Monastir', '2 mois',
       'Audit de configuration pare-feu, analyse de journaux systèmes et mise en place de scénarios de supervision réseau.',
       'Réseaux TCP/IP, Linux, Wireshark, Sécurité',
       'ING1', '2027-04-20', 'OPEN', TRUE,
       'Offre de démonstration UniSphere — Entreprise réelle vérifiée opérant en Tunisie'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'Stage d''été - Administration Réseaux & Cybersécurité Périmétrique');

INSERT INTO internship_offers (
    title, company_name, company_sector, company_website, offer_type, offer_category, domain,
       location, city, duration_label, description, skills_required, required_level, deadline, status, is_demo, source_note
)
SELECT 'Stage d''été - Automatisation QA & Tests End-to-End',
       'Vermeg', 'Logiciels Financiers & Bancaires', 'https://www.vermeg.com',
       'STAGE', 'STAGE_ETE', 'Qualité Logicielle & DevOps',
       'Nabeul — Pôle Digital Cap Bon (Hybride)', 'Nabeul', '2 mois',
       'Écriture de scénarios de tests automatisés, suivi de non-régression et intégration dans les pipelines de livraison.',
       'Java / TypeScript, Playwright / Selenium, JUnit',
       'M1', '2027-04-25', 'OPEN', TRUE,
       'Offre de démonstration UniSphere — Entreprise réelle vérifiée opérant en Tunisie'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'Stage d''été - Automatisation QA & Tests End-to-End');

INSERT INTO internship_offers (
    title, company_name, company_sector, company_website, offer_type, offer_category, domain,
       location, city, duration_label, description, skills_required, required_level, deadline, status, is_demo, source_note
)
SELECT 'Stage Obligatoire - Développement Mobile Android / React Native',
       'Orange Tunisie', 'Télécoms, Innovation & Orange Digital Center', 'https://www.orange.tn',
       'STAGE', 'STAGE_OBLIGATOIRE', 'Développement Mobile',
       'Bizerte — Hub Régional', 'Bizerte', '3 mois',
       'Conception d''écrans mobiles ergonomiques pour services citoyens et suivi de consommation data.',
       'React Native / Kotlin, REST, UI/UX Mobile',
       'L3', '2027-04-10', 'OPEN', TRUE,
       'Offre de démonstration UniSphere — Entreprise réelle vérifiée opérant en Tunisie'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'Stage Obligatoire - Développement Mobile Android / React Native');

INSERT INTO internship_offers (
    title, company_name, company_sector, company_website, offer_type, offer_category, domain,
       location, city, duration_label, description, skills_required, required_level, deadline, status, is_demo, source_note
)
SELECT 'Stage d''été - Analyse de Données Énergétiques & Tableaux BI',
       'Sagemcom Tunisie', 'Industrie High-Tech, Énergie & Smart Grids', 'https://www.sagemcom.com',
       'STAGE', 'STAGE_ETE', 'Intelligence Artificielle & Data',
       'Gabès — Partenariat Industriel Sud', 'Gabès', '2 mois',
       'Traitement de séries temporelles de compteurs intelligents et visualisation des pics de consommation.',
       'Python, Pandas, SQL, Statistiques',
       'ING1', '2027-04-28', 'OPEN', TRUE,
       'Offre de démonstration UniSphere — Entreprise réelle vérifiée opérant en Tunisie'
WHERE NOT EXISTS (SELECT 1 FROM internship_offers WHERE title = 'Stage d''été - Analyse de Données Énergétiques & Tableaux BI');

-- -----------------------------------------------------------------------------
-- 4. UniSkills : Compétences offertes et recherchées + échanges d'exemple
-- -----------------------------------------------------------------------------
INSERT INTO student_skills (student_id, skill_name, category, direction, proficiency_level, availability, description)
SELECT s.id, 'Développement Java & APIs Web', 'INFORMATIQUE', 'OFFER', 'ADVANCED', 'Mardi & Jeudi 16h-18h',
       'J''aide les étudiants à structurer leurs projets Java, concevoir leurs endpoints propres et réussir leurs tests unitaires.'
FROM students s WHERE s.matricule = 'UNI-2026-001'
  AND NOT EXISTS (SELECT 1 FROM student_skills WHERE student_id = s.id AND skill_name = 'Développement Java & APIs Web');

INSERT INTO student_skills (student_id, skill_name, category, direction, proficiency_level, availability, description)
SELECT s.id, 'Design UI/UX sous Figma', 'CREATIVITE', 'WANT', 'BEGINNER', 'Week-end ou fin d''après-midi',
       'Je cherche à apprendre les bases des composants auto-layout et du prototypage Figma pour mes projets PFE.'
FROM students s WHERE s.matricule = 'UNI-2026-001'
  AND NOT EXISTS (SELECT 1 FROM student_skills WHERE student_id = s.id AND skill_name = 'Design UI/UX sous Figma');

INSERT INTO student_skills (student_id, skill_name, category, direction, proficiency_level, availability, description)
SELECT s.id, 'Bases de Données MySQL & Optimisation', 'INFORMATIQUE', 'OFFER', 'ADVANCED', 'Lundi & Mercredi 14h-17h',
       'Modélisation relationnelle, jointures complexes, indexation et correction de schémas pour projets universitaires.'
FROM students s WHERE s.matricule = 'UNI-2026-002'
  AND NOT EXISTS (SELECT 1 FROM student_skills WHERE student_id = s.id AND skill_name = 'Bases de Données MySQL & Optimisation');

INSERT INTO student_skills (student_id, skill_name, category, direction, proficiency_level, availability, description)
SELECT s.id, 'Prise de parole & Pitch en public', 'PERSONNEL', 'WANT', 'INTERMEDIATE', 'Flexible en campus',
       'Je souhaite gagner en aisance orale avant ma soutenance de fin d''année.'
FROM students s WHERE s.matricule = 'UNI-2026-002'
  AND NOT EXISTS (SELECT 1 FROM student_skills WHERE student_id = s.id AND skill_name = 'Prise de parole & Pitch en public');

INSERT INTO student_skills (student_id, skill_name, category, direction, proficiency_level, availability, description)
SELECT s.id, 'Réseaux Cisco, VLAN & Routage IP', 'INFORMATIQUE', 'OFFER', 'ADVANCED', 'Mercredi après-midi & Samedi matin',
       'Accompagnement pratique sur Packet Tracer, adressage IPv4/IPv6, routage dynamique et sécurité de base.'
FROM students s WHERE s.matricule = 'UNI-2026-004'
  AND NOT EXISTS (SELECT 1 FROM student_skills WHERE student_id = s.id AND skill_name = 'Réseaux Cisco, VLAN & Routage IP');

INSERT INTO student_skills (student_id, skill_name, category, direction, proficiency_level, availability, description)
SELECT s.id, 'Anglais B2/C1 & Préparation TOEIC', 'LANGUES', 'OFFER', 'ADVANCED', 'Soirs de semaine en visio',
       'Simulation d''entretiens en anglais, correction de CV anglophone et méthodologie TOEIC Listening & Reading.'
FROM students s WHERE s.matricule = 'UNI-2026-005'
  AND NOT EXISTS (SELECT 1 FROM student_skills WHERE student_id = s.id AND skill_name = 'Anglais B2/C1 & Préparation TOEIC');

INSERT INTO student_skills (student_id, skill_name, category, direction, proficiency_level, availability, description)
SELECT s.id, 'Statistiques, Probabilités & Algèbre Linéaire', 'ACADEMIQUE', 'OFFER', 'ADVANCED', 'Mardi & Vendredi 15h-18h',
       'Séances de révision ciblées pour L1/L2/ING1 : lois de probabilité, tests d''hypothèses et régression.'
FROM students s WHERE s.matricule = 'UNI-2026-005'
  AND NOT EXISTS (SELECT 1 FROM student_skills WHERE student_id = s.id AND skill_name = 'Statistiques, Probabilités & Algèbre Linéaire');

INSERT INTO student_skills (student_id, skill_name, category, direction, proficiency_level, availability, description)
SELECT s.id, 'UI/UX Design, Figma & Identité Visuelle', 'CREATIVITE', 'OFFER', 'ADVANCED', 'Jeudi après-midi & Week-end',
       'Maquettage d''interfaces SaaS modernes, design systems, typographie et montage visuel pour présentations.'
FROM students s WHERE s.matricule = 'UNI-2026-006'
  AND NOT EXISTS (SELECT 1 FROM student_skills WHERE student_id = s.id AND skill_name = 'UI/UX Design, Figma & Identité Visuelle');

INSERT INTO student_skills (student_id, skill_name, category, direction, proficiency_level, availability, description)
SELECT s.id, 'Algorithmique & Structures de Données (C / Python)', 'ACADEMIQUE', 'WANT', 'BEGINNER', 'Matinées ou en ligne',
       'Besoin de consolider la récursivité, les arbres et la complexité algorithmique.'
FROM students s WHERE s.matricule = 'UNI-2026-006'
  AND NOT EXISTS (SELECT 1 FROM student_skills WHERE student_id = s.id AND skill_name = 'Algorithmique & Structures de Données (C / Python)');

INSERT INTO student_skills (student_id, skill_name, category, direction, proficiency_level, availability, description)
SELECT s.id, 'Gestion du temps & Méthodologie de révision', 'PERSONNEL', 'OFFER', 'ADVANCED', 'Sur rendez-vous campus',
       'Méthode Pomodoro, planification par blocs, prise de notes active et préparation anti-stress aux examens.'
FROM students s WHERE s.matricule = 'UNI-2026-007'
  AND NOT EXISTS (SELECT 1 FROM student_skills WHERE student_id = s.id AND skill_name = 'Gestion du temps & Méthodologie de révision');

INSERT INTO student_skills (student_id, skill_name, category, direction, proficiency_level, availability, description)
SELECT s.id, 'React & TypeScript Frontend', 'INFORMATIQUE', 'WANT', 'INTERMEDIATE', 'Samedi après-midi',
       'Envie de progresser sur la gestion d''état React et la consommation propre d''APIs.'
FROM students s WHERE s.matricule = 'UNI-2026-007'
  AND NOT EXISTS (SELECT 1 FROM student_skills WHERE student_id = s.id AND skill_name = 'React & TypeScript Frontend');

INSERT INTO student_skills (student_id, skill_name, category, direction, proficiency_level, availability, description)
SELECT s.id, 'Allemand A2/B1 pour Mobilité & Stages', 'LANGUES', 'OFFER', 'INTERMEDIATE', 'Mercredi soir 18h-20h',
       'Pratique conversationnelle et bases grammaticales pour candidater à une mobilité ou un stage.'
FROM students s WHERE s.matricule = 'UNI-2026-008'
  AND NOT EXISTS (SELECT 1 FROM student_skills WHERE student_id = s.id AND skill_name = 'Allemand A2/B1 pour Mobilité & Stages');

-- Quelques échanges réalistes (dont 1 terminé avec note et avis, 1 en attente pour Salma)
INSERT INTO skill_exchanges (requester_id, provider_id, offered_skill, requested_skill, message, proposed_schedule, status, rating, review)
SELECT s_salma.id, s_meriem.id, 'Développement Java & APIs Web', 'Anglais B2/C1 & Préparation TOEIC',
       'Bonjour Meriem, je peux t''aider sur la structuration de ton projet Java contre deux séances de simulation TOEIC et entretien en anglais.',
       'Mardi 17h en salle collaborative', 'COMPLETED', 5,
       'Échange très structuré ! Les simulations d''entretien en anglais m''ont vraiment mise en confiance.'
FROM students s_salma
JOIN students s_meriem ON s_meriem.matricule = 'UNI-2026-005'
WHERE s_salma.matricule = 'UNI-2026-001'
  AND NOT EXISTS (
      SELECT 1 FROM skill_exchanges
      WHERE requester_id = s_salma.id AND provider_id = s_meriem.id AND requested_skill = 'Anglais B2/C1 & Préparation TOEIC'
  );

INSERT INTO skill_exchanges (requester_id, provider_id, offered_skill, requested_skill, message, proposed_schedule, status)
SELECT s_karim.id, s_salma.id, 'UI/UX Design, Figma & Identité Visuelle', 'Développement Java & APIs Web',
       'Salut Salma ! Je suis dispo jeudi pour un atelier Figma complet si tu peux m''aider à débloquer la partie back-end de mon mini-projet.',
       'Jeudi 15h30 à la bibliothèque', 'PENDING'
FROM students s_karim
JOIN students s_salma ON s_salma.matricule = 'UNI-2026-001'
WHERE s_karim.matricule = 'UNI-2026-006'
  AND NOT EXISTS (
      SELECT 1 FROM skill_exchanges
      WHERE requester_id = s_karim.id AND provider_id = s_salma.id AND offered_skill = 'UI/UX Design, Figma & Identité Visuelle'
  );

-- -----------------------------------------------------------------------------
-- 5. UniCommunity & UniCampus : Discussions et vie étudiante multi-thèmes
-- -----------------------------------------------------------------------------
INSERT INTO community_posts (title, content, category, subject, author_id, resolved, votes_count)
SELECT 'Fiche méthode : réussir les tests d''hypothèses en Statistiques',
       'Beaucoup confondent valeur p et seuil alpha en TD de probabilités. Je partage ma méthode en 4 étapes pour choisir entre test bilatéral, Student et Chi-2.',
       'CONSEIL', 'Mathématiques & Statistiques', s.id, TRUE, 0
FROM students s
WHERE s.matricule = 'UNI-2026-005'
  AND NOT EXISTS (SELECT 1 FROM community_posts WHERE title = 'Fiche méthode : réussir les tests d''hypothèses en Statistiques');

INSERT INTO community_posts (title, content, category, subject, author_id, resolved, votes_count)
SELECT 'Colocation étudiante proche du campus (Ariana / El Ghazala) pour S2',
       'Nous sommes deux étudiants en cycle ingénieur à la recherche d''un troisième colocataire calme à 10 min du pôle universitaire. Loyer partagé raisonnable.',
       'ENTRAIDE', 'Logement & Vie pratique', s.id, FALSE, 0
FROM students s
WHERE s.matricule = 'UNI-2026-004'
  AND NOT EXISTS (SELECT 1 FROM community_posts WHERE title = 'Colocation étudiante proche du campus (Ariana / El Ghazala) pour S2');

INSERT INTO community_posts (title, content, category, subject, author_id, resolved, votes_count)
SELECT 'Rejoindre le Club Robotique & Systèmes Embarqués pour la coupe nationale',
       'Le club recrute des profils dev web, mécanique et embarqué pour préparer notre prototype autonome ce semestre. Aucun prérequis bloquant !',
       'PROJET', 'Clubs & Projets Étudiants', s.id, FALSE, 0
FROM students s
WHERE s.matricule = 'UNI-2026-008'
  AND NOT EXISTS (SELECT 1 FROM community_posts WHERE title = 'Rejoindre le Club Robotique & Systèmes Embarqués pour la coupe nationale');

INSERT INTO community_posts (title, content, category, subject, author_id, resolved, votes_count)
SELECT 'Conseils pour décrocher son stage d''été en Dev Web React / TypeScript ?',
       'Faut-il privilégier deux projets GitHub bien documentés ou un portfolio complet avant d''envoyer ses candidatures aux entreprises tunisiennes ?',
       'QUESTION', 'Développement Web & Carrière', s.id, FALSE, 0
FROM students s
WHERE s.matricule = 'UNI-2026-007'
  AND NOT EXISTS (SELECT 1 FROM community_posts WHERE title = 'Conseils pour décrocher son stage d''été en Dev Web React / TypeScript ?');

INSERT INTO campus_announcements (title, content, category)
SELECT 'Inscriptions aux Clubs Universitaires (Robotique, Enactus, Débat, Photo)',
       'La semaine des associations se tient au hall central : venez rencontrer les présidents de clubs et vous inscrire aux ateliers hebdomadaires.',
       'VIE_ETUDIANTE'
WHERE NOT EXISTS (SELECT 1 FROM campus_announcements WHERE title = 'Inscriptions aux Clubs Universitaires (Robotique, Enactus, Débat, Photo)');

INSERT INTO campus_announcements (title, content, category)
SELECT 'Permanence Logement & Transport Universitaire',
       'Le guichet d''aide au logement étudiant et aux abonnements de transport ouvre de 9h à 15h au Bâtiment B.',
       'VIE_ETUDIANTE'
WHERE NOT EXISTS (SELECT 1 FROM campus_announcements WHERE title = 'Permanence Logement & Transport Universitaire');

INSERT INTO campus_services (name, category, location, hours, contact_email, description)
SELECT 'Cellule Vie Étudiante, Logement & Clubs', 'Vie étudiante', 'Maison de l''Étudiant - RDC', 'Lun-Ven 09:00 - 16:30',
       'vie.etudiante@unisphere.edu', 'Accompagnement logement, création de clubs, activités culturelles et sportives.'
WHERE NOT EXISTS (SELECT 1 FROM campus_services WHERE name = 'Cellule Vie Étudiante, Logement & Clubs');

INSERT INTO campus_services (name, category, location, hours, contact_email, description)
SELECT 'Centre de Langues & Certifications (TOEIC / DELF / Goethe)', 'Langues', 'Bâtiment C - 1er étage', 'Lun-Sam 08:30 - 17:30',
       'langues@unisphere.edu', 'Ateliers de conversation en anglais, français et allemand, et passage des tests blancs.'
WHERE NOT EXISTS (SELECT 1 FROM campus_services WHERE name = 'Centre de Langues & Certifications (TOEIC / DELF / Goethe)');

INSERT INTO campus_events (title, event_date, location, category, capacity, description)
SELECT 'Café Polyglotte : Pratique Anglais, Français & Allemand', '2027-01-20 16:00:00', 'Espace Détente — Maison de l''Étudiant', 'Langues & Culture', 45,
       'Rencontre informelle entre étudiants pour pratiquer les langues étrangères autour d''un café et préparer les entretiens de stage.'
WHERE NOT EXISTS (SELECT 1 FROM campus_events WHERE title = 'Café Polyglotte : Pratique Anglais, Français & Allemand');

INSERT INTO campus_events (title, event_date, location, category, capacity, description)
SELECT 'Hackathon Campus Durable & Logement Intelligent', '2027-02-07 09:00:00', 'Amphithéâtre Innovation', 'Clubs & Innovation', 120,
       '24 heures en équipes pluridisciplinaires (dev, design, gestion, maths) pour imaginer des solutions utiles à la vie étudiante.'
WHERE NOT EXISTS (SELECT 1 FROM campus_events WHERE title = 'Hackathon Campus Durable & Logement Intelligent');
