# Guide de Vérification Complète — UniSphere

Exécutez ces étapes dans l'ordre depuis votre terminal Antigravity :

## 1. Mettre à jour MySQL 8.4 (préserve toutes vos données existantes)
```bat
mysql -u root -p < C:\lsi3\SOA\projet\UniSphere\database\migration_v2_full.sql
mysql -u root -p < C:\lsi3\SOA\projet\UniSphere\database\seed_v2_full.sql
```

## 2. Compiler et exécuter tous les tests JUnit 5 (20 existants + nouveaux tests)
```bat
cd C:\lsi3\SOA\projet\UniSphere\unisphere-backend
mvn clean package
```

## 3. Redéployer sur Apache Tomcat 10.1.62
1. Arrêtez Tomcat.
2. Supprimez l'ancien dossier décompressé `webapps\unisphere\` s'il existe.
3. Copiez `C:\lsi3\SOA\projet\UniSphere\unisphere-backend\target\unisphere.war` dans `webapps\`.
4. Démarrez Tomcat et vérifiez :
   - `http://localhost:8080/unisphere/api/health`
   - `http://localhost:8080/unisphere/ws/health?wsdl`
   - `http://localhost:8080/unisphere/ws/students?wsdl`

## 4. Compiler et lancer le Frontend React + TypeScript
```bat
cd C:\lsi3\SOA\projet\UniSphere\unisphere-frontend
npm install
npm run build
npm run dev
```
Ouvrez ensuite `http://localhost:5173`.

## 5. Générer le PDF du rapport final
1. Ouvrez `C:\lsi3\SOA\projet\UniSphere\docs\RAPPORT_FINAL_UNISPHERE.html` dans Google Chrome ou Microsoft Edge.
2. Faites `Ctrl + P` → **Enregistrer au format PDF**.
