# UniSphere — *One Platform. Every Student Need.*

Plateforme universitaire orientée services (SOA) — Architecture V3 (SaaS Étudiant, UniSkills, UniCareer Tunisie, Assistance IA contextuelle).

## Architecture & Modules

- **`database/`** : Scripts MySQL 8.4 (`schema.sql`, `seed.sql`, `migration_v2_full.sql`, `seed_v2_full.sql`, `migration_v3_full.sql`, `seed_v3_full.sql`) pour `unisphere_db` (encodage `utf8mb4`).
- **`unisphere-backend/`** : Projet Maven (Java 17 / Jakarta EE 10 / Tomcat 10.1) générant `target/unisphere.war` :
  - `/ws/*` : Services **SOAP** (`HealthSoapService`, `UniStudentService`)
  - `/api/*` : Services **REST** Jersey 3.1 (`Auth`, `Students`, `UniStudy`, `UniResources` + XML/XSD/XPath, `UniCareer`, `UniCommunity`, `UniCampus`, `UniSkills`, `UniAI` + OpenRouter)
  - `src/main/resources/xsd/` : Schémas XSD et exemples XML (`student-record.xsd`, `resources-catalog.xsd`)
- **`unisphere-frontend/`** : Portail étudiant SaaS **React + TypeScript + Vite** (`Tableau de bord`, `UniStudy`, `UniCareer`, `UniSkills`, `UniCommunity`, `UniCampus`, `Mon Profil` + tiroir d'aide contextuel).

## 1. Initialisation et migration MySQL 8.4 (V1 -> V2 -> V3)

Exécutez les scripts dans cet ordre (V3 est additive et idempotente) :

```bat
mysql -u root -p < C:\lsi3\SOA\projet\UniSphere\database\schema.sql
mysql -u root -p < C:\lsi3\SOA\projet\UniSphere\database\seed.sql
mysql -u root -p < C:\lsi3\SOA\projet\UniSphere\database\migration_v2_full.sql
mysql -u root -p < C:\lsi3\SOA\projet\UniSphere\database\seed_v2_full.sql
mysql -u root -p < C:\lsi3\SOA\projet\UniSphere\database\migration_v3_full.sql
mysql -u root -p < C:\lsi3\SOA\projet\UniSphere\database\seed_v3_full.sql
```

## 2. Configuration OpenRouter / Claude (optionnelle)

Côté serveur uniquement (ne jamais placer dans `unisphere-frontend`) :

```bat
set OPENROUTER_API_KEY=votre_cle_openrouter
set OPENROUTER_MODEL=anthropic/claude-3.5-sonnet
```

Si `OPENROUTER_API_KEY` n'est pas définie, l'interface indique clairement que l'assistant conversationnel n'est pas configuré tout en conservant l'ensemble des fonctionnalités de la plateforme.

## 3. Compilation et vérification locale

### Backend Maven & Tests JUnit
```bat
cd C:\lsi3\SOA\projet\UniSphere\unisphere-backend
mvn clean package
```

### Frontend React + TypeScript
```bat
cd C:\lsi3\SOA\projet\UniSphere\unisphere-frontend
npm install
npm run build
```
