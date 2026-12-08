# Script de Vidéo Démonstration — UniSphere (3 à 4 minutes)

> **Préconditions obligatoires avant enregistrement :**
> Ne pas enregistrer ni présenter ces séquences comme validées tant que toutes les vérifications ci-dessous n'ont pas réussi après les dernières modifications :
> 1. Exécution réussie de `migration_v2_full.sql` et `seed_v2_full.sql` sur `unisphere_db` (après `schema.sql` et `seed.sql`).
> 2. Succès complet de `mvn clean package` (avec les 20 tests initiaux + toutes les nouvelles suites JUnit 5 V2, sans échec ni test ignoré).
> 3. Succès complet de `npm install` et `npm run build` (`tsc -b && vite build`) dans `unisphere-frontend`.
> 4. Déploiement du nouveau `unisphere.war` dans Tomcat 10.1 et vérification manuelle de `/ws/students?wsdl`, `/api/health` et du parcours étudiant complet (avec création de compte `/register` pour l'authentification PBKDF2).

## Préparation avant enregistrement
1. Démarrer MySQL 8.4 avec `schema.sql`, `seed.sql`, `migration_v2_full.sql` et `seed_v2_full.sql`.
2. Compiler `mvn clean package` et déployer `unisphere.war` dans Tomcat 10.1 (`http://localhost:8080/unisphere`).
3. Lancer `npm run dev` dans `unisphere-frontend` (`http://localhost:5173`).
4. Ouvrir **SoapUI** (avec `http://localhost:8080/unisphere/ws/students?wsdl`) et **MySQL Workbench / terminal MySQL**.
5. Utiliser **OBS Studio** ou **Windows + G / Clipchamp** pour enregistrer l'écran en `.mp4`.

---

## Déroulé par séquences

### Séquence 1 — Introduction & Architecture (0:00 → 0:30)
- **Visuel :** Page d'accueil Connexion/Inscription UniSphere + vue rapide du `pom.xml` / Tomcat.
- **Voix off :** « Bonjour, voici la démonstration de UniSphere — *One Platform. Every Student Need.* Une architecture orientée services combinant Java 17, SOAP Metro, REST Jersey sur Tomcat 10.1, MySQL 8.4 et React TypeScript. »

### Séquence 2 — Service SOAP UniStudent dans SoapUI (0:30 → 1:10)
- **Visuel :** SoapUI sur `http://localhost:8080/unisphere/ws/students?wsdl`.
- **Actions :** Exécuter `listStudents(activeOnly=false)` (montrer que l'ADMIN est exclu et que `password_hash` n'apparaît pas), puis `getStudentById`.

### Séquence 3 — Authentification Étudiante & Tableau UniAI (1:10 → 1:50)
- **Visuel :** Interface React `http://localhost:5173`.
- **Actions :** Créer un nouveau compte étudiant (ex. `UNI-2026-401`), observer la connexion automatique avec jeton Bearer et l'arrivée sur **Tableau & UniAI**. Poser une question à l'assistant UniAI (*« Quelles tâches prioriser ou quels PFE me recommandes-tu ? »*).

### Séquence 4 — UniStudy & Persistance MySQL (1:50 → 2:25)
- **Visuel :** Onglet **UniStudy** puis terminal MySQL.
- **Actions :** Ajouter une matière (`SOA-301`), créer une tâche `HIGH`, changer son statut en `DONE`, montrer la barre de progression puis exécuter `SELECT * FROM study_tasks;` dans MySQL pour prouver la persistance réelle.

### Séquence 5 — UniResources & Console XML / XSD / XPath (2:25 → 3:05)
- **Visuel :** Onglet **UniResources**.
- **Actions :** Cliquer sur **Exporter catalogue XML**, puis **Valider XSD** (badge vert conforme à `resources-catalog.xsd`), puis exécuter la requête XPath `//r:resource[@type='COURS']/r:title` et montrer les résultats extraits.

### Séquence 6 — UniCareer, UniCommunity & UniCampus (3:05 → 3:50)
- **Visuel :** Parcourir rapidement :
  1. **UniCareer** : filtrer `PFE` et soumettre une candidature.
  2. **UniCommunity** : voter sur une question et ajouter une réponse.
  3. **UniCampus** : consulter les services campus et s'inscrire à un événement.
  4. **Mon Profil (REST `/api/students/me`)** : montrer les informations étudiant modifiables sans exposer le mot de passe.
- **Conclusion :** « Toutes les briques SOA SOAP, REST, XML/XSD/XPath, MySQL, React et IA fonctionnent ensemble de bout en bout. Merci ! »
