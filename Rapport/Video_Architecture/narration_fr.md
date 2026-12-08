# Script complet de narration — UniSphere (Architecture logicielle & choix technologiques)

- **Durée cible :** 3 minutes 30 secondes (`210` secondes)
- **Public :** Jury / Enseignant universitaire (Architecture SOA et services web — LSI3)
- **Rythme conseillé :** Posé, articulé (~130 mots/minute), courte pause visuelle aux transitions de scènes.
- **Guide de prononciation :**
  - *UniSphere* : « You-ni-sfir »
  - *SOA* : « S-O-A »
  - *SOAP* : « Sôp » (ou « S-O-A-P »)
  - *WSDL* : « W-S-D-L »
  - *REST* : « Rèst »
  - *Jakarta EE* : « Dja-kar-ta E-E »
  - *DAO* : « D-A-O » (Data Access Objects)
  - *MySQL* : « Maï-S-Q-L »
  - *XSD / XPath* : « X-S-D » / « X-Path »
  - *WAR* : « Ouar » (Web Application Archive)

---

## Scène 1 — Introduction (`00:00` → `00:20`, 20 s)

**Visuels :** Logo UniSphere, slogan *« One Platform. Every Student Need. »*, titre *« Architecture logicielle et justification des choix technologiques »*, capture réelle de l'interface UniSphere.

> **[00:00]** Dans cette partie, je vais présenter l'architecture logicielle de notre application UniSphere ainsi que les choix technologiques adoptés pour sa réalisation.
>
> **[00:10]** UniSphere repose sur une architecture orientée services, appelée SOA. L'objectif est de séparer les différentes responsabilités de l'application et de permettre aux composants de communiquer à travers des services web.

---

## Scène 2 — Architecture générale (`00:20` → `01:40`, 1 min 20 s)

**Visuels :** Schéma d'architecture animé fidèle à la Figure 1 du rapport (page 3), allumant progressivement chaque couche + trajet `Frontend → Tomcat → Services → Métier → DAO → MySQL` + distinction `/ws` vs `/api` + encart XML backend.

> **[00:20]** Notre application est organisée en plusieurs couches.
>
> **[00:25]** Tout d'abord, nous avons la couche présentation, qui correspond à l'interface utilisateur développée avec React et TypeScript. C'est la partie visible par l'étudiant : les tableaux de bord, les formulaires et les différents modules.
>
> **[00:39]** Ensuite, nous avons le backend, développé en Java 17 avec Jakarta EE 10 et déployé sur Apache Tomcat 10.1.
>
> **[00:48]** Le backend expose deux types de services web : les services SOAP, accessibles à travers le chemin `/ws`, et les services REST, accessibles à travers le chemin `/api`.
>
> **[01:01]** La logique métier traite les demandes et applique les règles de fonctionnement de l'application. Les DAO, ou Data Access Objects, assurent ensuite la communication avec la base de données.
>
> **[01:14]** Enfin, nous avons la couche de persistance, qui utilise MySQL 8.4 pour stocker les données des étudiants, des cours, des tâches, des offres professionnelles, des compétences et des autres modules.
>
> **[01:29]** Les traitements XML, XSD et XPath sont également réalisés dans le backend Java. *(Note visuelle : sans module XML exposé dans la navigation étudiante.)*

---

## Scène 3 — Communication SOAP et REST (`01:40` → `02:20`, 40 s)

**Visuels :** Animation du flux complet `Action étudiant → Requête HTTP → Tomcat/Backend → Logique métier → DAO → MySQL → Réponse → UI`, puis tableau comparatif SOAP (`/ws`, XML, WSDL, `UniStudent`) vs REST (`/api`, HTTP, JSON, `UniStudy`, `UniCareer`, `UniSkills`, `UniCommunity`, `UniCampus`, `UniAI`) accompagné des captures réelles WSDL/SoapUI et `/api/health`.

> **[01:40]** Le fonctionnement est simple.
>
> **[01:43]** Lorsqu'un étudiant réalise une action dans l'interface, le frontend envoie une requête HTTP vers le backend.
>
> **[01:50]** Le backend reçoit cette requête, vérifie les informations, applique la logique métier et fait appel au DAO si un accès à la base de données est nécessaire.
>
> **[01:58]** MySQL retourne les données demandées. Le backend prépare ensuite une réponse et la renvoie au frontend pour mettre à jour l'interface.
>
> **[02:05]** Nous utilisons SOAP pour le service de gestion des étudiants UniStudent, avec des messages XML et un contrat WSDL.
>
> **[02:12]** Nous utilisons REST pour les autres fonctionnalités comme UniStudy, UniCareer, UniSkills, UniCommunity, UniCampus et UniAI, avec des échanges HTTP et principalement des données JSON.

---

## Scène 4 — Justification des choix technologiques (`02:20` → `03:20`, 1 min)

**Visuels :** Cartes animées inspirées du tableau « Choix technologiques » (page 4 du rapport) + capture réelle Maven `BUILD SUCCESS` (`40 tests`).

> **[02:20]** Chaque technologie a été choisie selon son rôle dans le projet.
>
> **[02:25]** Java 17 a été choisi pour développer le backend grâce à sa robustesse et à son approche orientée objet.
>
> **[02:32]** Jakarta EE 10 fournit les API nécessaires à la création des services web et des composants serveur.
>
> **[02:38]** Apache Tomcat permet de déployer notre application Java sous forme d'un fichier WAR.
>
> **[02:44]** SOAP et WSDL sont utilisés pour exposer un service structuré avec un contrat précis, notamment pour la gestion des étudiants.
>
> **[02:51]** REST, HTTP et JSON offrent une communication plus simple et adaptée aux fonctionnalités de notre interface.
>
> **[02:58]** React et TypeScript permettent de construire une interface moderne avec des composants réutilisables et un typage statique.
>
> **[03:05]** MySQL assure le stockage relationnel des données.
>
> **[03:09]** XML, XSD et XPath permettent de structurer, valider et interroger les documents XML.
>
> **[03:14]** Enfin, Maven et JUnit facilitent la compilation, la génération du fichier WAR et l'exécution des tests automatisés.

---

## Scène 5 — Conclusion (`03:20` → `03:30`, 10 s)

**Visuels :** Capture réelle de l'interface UniSphere, logo + slogan, affichage des trois piliers : **Modularité — Interopérabilité — Séparation des responsabilités**.

> **[03:20]** Pour conclure, cette architecture permet de séparer clairement l'interface, les services, la logique métier et la persistance.
>
> **[03:25]** L'utilisation combinée de SOAP et REST démontre l'interopérabilité et la modularité de notre plateforme UniSphere.
