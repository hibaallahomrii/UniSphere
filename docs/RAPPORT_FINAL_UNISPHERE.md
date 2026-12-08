# Rapport Technique Final — Plateforme UniSphere

> **Slogan :** *One Platform. Every Student Need.*  
> **Cadre académique :** Mini-projet Architecture Orientée Services (SOA) — 2026-2027

---

## 1. Présentation du sujet et objectifs

**UniSphere** est une plateforme universitaire distribuée centralisant l'ensemble des besoins numériques de l'étudiant : gestion académique, organisation des révisions, partage de ressources pédagogiques structurées en XML, recherche de stages/PFE, entraide communautaire, vie de campus et accompagnement intelligent par scoring/IA.

L'accès à la plateforme est **strictement réservé aux étudiants** (`role = 'STUDENT'`) : aucune fonctionnalité `ADMIN` ou `TEACHER` n'est exposée, et chaque donnée personnelle (cours, tâches, candidatures, profil) est protégée par une authentification par jeton signé et un contrôle d'appartenance côté serveur.

---

## 2. Architecture globale et lien entre services web et applications réparties

### 2.1 Principe des applications réparties et SOA
Dans une architecture orientée services (SOA), les fonctionnalités sont découpées en **services métier autonomes et interopérables** exposés via des contrats normalisés :
- **Contrats formels SOAP/WSDL/XSD** pour le référentiel étudiant (`UniStudentService`, `HealthSoapService`), permettant à tout client hétérogène (Java, .NET, SoapUI) d'invoquer les opérations avec un typage fort garanti par **JAXB**.
- **Services REST/JSON (et XML)** pour les interactions web rapides consommées par l'application répartie **React + TypeScript** (`UniStudy`, `UniResources`, `UniCareer`, `UniCommunity`, `UniCampus`, `UniAI`).
- **Couche d'abstraction stricte (`Model → DAO → Business → Service`)** déployée dans un conteneur unique **Apache Tomcat 10.1** (`unisphere.war`) s'appuyant sur **MySQL 8.4**.

```mermaid
flowchart TB
    React["Frontend Réparti : React 18 + TypeScript (Vite :5173)"]
    SoapUI["Client Externe / SoapUI"]

    subgraph Tomcat["Apache Tomcat 10.1 (unisphere.war - :8080/unisphere)"]
        subgraph Security["Sécurité & Filtres Jersey"]
            CORS["CorsFilter (@PreMatching)"]
            Auth["AuthFilter (Bearer HMAC, STUDENT uniquement)"]
            ExMap["BusinessExceptionMapper + GenericExceptionMapper"]
        end

        subgraph Services["Couche Service (SOA)"]
            SOAP["Metro JAX-WS (/ws/*) : HealthSoapService, UniStudentService"]
            REST["Jersey 3.1 (/api/*) : Auth, Students, Study, Resources, Career, Community, Campus, UniAI"]
        end

        subgraph Business["Couche Business & XML"]
            Biz["StudentBusiness, AuthBusiness, StudyBusiness, ResourceBusiness, CareerBusiness, CommunityBusiness, CampusBusiness"]
            AI["UniAIBusiness (Similarité Cosinus TF + Scoring d'urgence)"]
            XML["XmlValidator (XSD) + XPathHelper + JAXB"]
        end

        subgraph DAO["Couche DAO (JDBC PreparedStatement)"]
            DAOs["StudentDAO, AuthDAO, CourseDAO, StudyTaskDAO, ResourceDAO, OfferDAO, ApplicationDAO, CommunityDAO, CampusDAO"]
        end
    end

    MySQL[("MySQL 8.4 : unisphere_db (13 tables)")]

    React -- "HTTP JSON + Bearer Token" --> CORS
    CORS --> Auth --> REST
    SoapUI -- "Enveloppes SOAP/XML" --> SOAP
    REST --> Biz
    REST --> AI
    SOAP --> Biz
    Biz --> XML
    Biz --> DAOs
    AI --> DAOs
    DAOs -- "JDBC" --> MySQL
```

---

## 3. Choix technologiques

| Composant | Technologie retenue | Justification |
| :--- | :--- | :--- |
| **Langage & Build** | Java 17 LTS + Maven 3.10.2 | Stabilité LTS, compatibilité native Jakarta EE 10. |
| **Serveur d'applications** | Apache Tomcat 10.1.62 (Servlet 6.0) | Déploiement unifié via `unisphere.war` (`/ws/*` + `/api/*`). |
| **Services SOAP** | Jakarta XML Web Services 4.0.2 (`jaxws-rt`) + JAXB 4.0.5 | Contrat WSDL fort, sérialisation XML stricte. |
| **Services REST** | Eclipse Jersey 3.1.10 (`jersey-container-servlet`, Jackson) | Standard Jakarta REST 3.1 performant pour SPA React. |
| **XML / XSD / XPath** | JAXP (`SchemaFactory`, `XPathFactory`) sécurisé | Validation structurelle XSD + interrogation XPath avec `NamespaceContext`. |
| **Base de données** | MySQL 8.4.13 + `mysql-connector-j:8.4.0` | Intégrité relationnelle, clés étrangères, index et requêtes `PreparedStatement`. |
| **Frontend** | React 18.3 + TypeScript 5.6 + Vite 6 | Interface réactive, typage strict, animations CSS fluides. |

---

## 4. Description des services SOAP et REST

### 4.1 Services SOAP (`/ws/*`)
- **`HealthSoapService`** (`/ws/health?wsdl`) : `ping()`, `getPlatformInfo()`.
- **`UniStudentService`** (`/ws/students?wsdl`) : `addStudent`, `getStudentById`, `getStudentByMatricule`, `listStudents`, `updateStudent`, `deactivateStudent`. Exclut systématiquement les comptes `ADMIN`, ne retourne jamais `password_hash`, lève `UniStudentFault`.

### 4.2 Services REST (`/api/*`)
- **`AuthResource`** (`/api/auth/register`, `/login`, `/me`) : inscription/connexion strictement `STUDENT`, hachage PBKDF2WithHmacSHA256, jeton Bearer HMAC-SHA256.
- **`StudentProfileResource`** (`/api/students/me`) : lecture et mise à jour du profil personnel connecté via REST (interface React « Mon Profil », s'appuyant sur la même couche `StudentBusiness` que le service SOAP `UniStudentService`).
- **`UniStudyResource`** (`/api/study/*`) : CRUD cours/tâches (création, édition, suppression), filtres statut/priorité/matière, tableau de bord (`completionRate`).
- **`UniResourcesResource`** (`/api/resources/*`) : CRUD ressources pédagogiques, export XML du catalogue, validation XSD (`/validate-xml`), requêtes XPath nœuds et scalaires (`/xpath`).
- **`UniCareerResource`** (`/api/career/*`) : consultation des offres Stage/PFE, dépôt de candidature avec contrôle d'éligibilité, retrait.
- **`UniCommunityResource`** (`/api/community/*`) : publications d'entraide, réponses, système de votes et statut résolu par l'auteur.
- **`UniCampusResource`** (`/api/campus/*`) : annonces universitaires, annuaire des services et inscription aux événements campus.
- **`UniAIResource`** (`/api/ai/*`) : plan d'étude priorisé (`/study-plan`), recommandations sémantiques (`/recommendations`) et assistant conversationnel (`/ask`).

---

## 5. Sécurité et protection des données

1. **Authentification obligatoire :** toutes les routes métier `/api/*` (hors `/health`, `/auth/login`, `/auth/register`) passent par `AuthFilter`, qui valide la signature HMAC-SHA256 (clé via `UNISPHERE_AUTH_SECRET` ou clé aléatoire éphémère au démarrage, sans secret de production codé en dur) et vérifie en base que l'utilisateur est actif et possède le rôle `STUDENT`.
2. **Contrôle d'autorisation par propriété :** aucun `studentId` envoyé dans la requête n'est accepté ; l'identifiant provient uniquement du jeton vérifié, et chaque ressource (`courses`, `study_tasks`, `resources`, `applications`, `community_posts`) vérifie `ownerId == authenticatedStudentId`.
3. **Protection des secrets et erreurs JSON :** `password_hash` est haché avec sel aléatoire (PBKDF2 65 536 itérations) et n'apparaît dans aucun DTO, JSON, XML, log ou message d'erreur ; `GenericExceptionMapper` garantit des réponses JSON normalisées sans fuite de trace.

---

## 6. Modèle de base de données (`unisphere_db`)

- **Socle initial (`schema.sql`) :** `students`, `courses`, `study_tasks`, `resources`, `internship_offers`, `applications`.
- **Extension complète (`migration_v2_full.sql`) :** `community_posts`, `community_replies`, `community_votes`, `campus_announcements`, `campus_services`, `campus_events`, `campus_event_registrations`.

---

## 7. Protocole de tests et emplacements des captures

| Catégorie | Cible | Statut actuel |
| :--- | :--- | :--- |
| **Socle XML/XSD/XPath & SOAP UniStudent** | `XsdSchemaSmokeTest`, `XmlValidatorTest`, `XPathHelperTest`, `StudentBusinessTest`, `UniStudentServiceTest` (20 tests) + SoapUI | **Déjà validé** sur le socle initial ; `[Capture SoapUI à insérer]` |
| **Tests unitaires V2 & Sécurité** | `AuthFilterTest`, `AuthBusinessTest`, `StudyBusinessTest`, `ResourceBusinessTest`, `CareerBusinessTest`, `CommunityBusinessTest`, `CampusBusinessTest`, `UniAIBusinessTest` | **À exécuter et valider** via `mvn clean package` `[Capture à insérer]` |
| **Migration SQL & Intégration React** | `migration_v2_full.sql`, `seed_v2_full.sql`, `npm run build` et parcours complet sur `http://localhost:5173` | **À exécuter et valider** après build `[Captures UI & MySQL à insérer]` |
