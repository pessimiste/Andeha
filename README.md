# Smart City Antananarivo

Application web Java modulaire pour la circulation à Antananarivo : feux intelligents, bus, covoiturage, reconversion des charretiers, simulateur et tableau de bord.

Le projet est un **monolithe modulaire** : un seul projet Maven, un seul fichier WAR et un déploiement Tomcat 11. Les modules sont séparés par fonctionnalité dans `mg.smartcity`, mais partagent le socle `core` et les contrats du package `shared`.

## Prérequis

- JDK 17 et Maven 3.9 ou plus récent ;
- Tomcat 11 ;
- PostgreSQL (pour l'exécution complète) ;
- Eclipse IDE for Enterprise Java and Web Developers récent, avec m2e et m2e-wtp (prise en charge de Tomcat 11 et de Dynamic Web Module 6.1), ou tout IDE Maven.

Tomcat 11 utilise les API web Jakarta : les imports Servlet, WebSocket et annotations sont en `jakarta.*`. Les types Java SE, comme `javax.sql.DataSource`, restent ceux du JDK.

## Démarrer dans Eclipse

1. Ouvrir Eclipse avec un espace de travail distinct du dossier du projet. Aller dans **File → Import → Maven → Existing Maven Projects**, sélectionner le dossier `Andeha` contenant `pom.xml`, puis cliquer sur **Finish**.
2. Dans **Window → Preferences → Java → Installed JREs**, ajouter un **JDK 17** (pas seulement un JRE). Dans **Java → Installed JREs → Execution Environments**, associer **JavaSE-17** à ce JDK. Clic droit sur le projet → **Maven → Update Project…** (`Alt+F5`), puis **Project → Clean…**. Vérifier aussi avec `mvn -version` que Maven utilise un JDK 17 ou plus récent.
3. Pour la base locale, copier `src/main/resources/application.properties` vers `config/application-local.properties`, puis renseigner les paramètres. Pour la charger, définir `SMARTCITY_CONFIG` sur le chemin absolu du fichier dans la configuration d’exécution du serveur Eclipse. Ce fichier est ignoré par Git et reste hors du WAR. Pour démarrer sans PostgreSQL, laisser `db.enabled=false`. Vous pouvez aussi fournir les quatre paramètres BD avec `SMARTCITY_DB_ENABLED`, `SMARTCITY_DB_URL`, `SMARTCITY_DB_USERNAME` et `SMARTCITY_DB_PASSWORD`.
4. Exécuter `mvn verify`.
5. Dans la vue **Servers**, ajouter **Apache → Tomcat v11.0 Server**, choisir son installation et un JDK 17 ou plus récent. Clic droit sur le projet → **Run As → Run on Server**, puis ouvrir <http://localhost:8080/smart-city/accueil>. On peut aussi déployer `target/smart-city.war` manuellement sur Tomcat 11.

Les fichiers `.project`, `.classpath` et les réglages Eclipse partagés dans `.settings/` sont versionnés, sans chemin de JDK ni serveur propres à un poste. Maven reste la source de vérité. Le projet cible Java 17 ; Java 26 n'est pas nécessaire.

Si l'import reste bloqué :

- **Le projet existe déjà dans le workspace** : utiliser **File → Open Projects from File System…** s'il n'est pas encore importé, ou **Open Project** s'il est fermé. Pour refaire l'import, retirer son entrée du workspace en laissant **Delete project contents on disk** décoché, puis reprendre l'étape 1.
- **JavaSE-17 introuvable / Unbound classpath container** : associer le JDK à l'environnement JavaSE-17 comme indiqué à l'étape 2.
- **Tomcat 11 ou Dynamic Web Module 6.1 absent** : mettre à jour Eclipse Enterprise et ses outils web. Tomcat 9 et 10 ne correspondent pas aux API Jakarta de ce projet.
- **Dépendances Maven en rouge** : vérifier la connexion et le proxy Maven, puis lancer **Maven → Update Project…** avec **Force Update of Snapshots/Releases**.

## Organisation et travail en équipe

La répartition détaillée, les responsabilités et les règles d'intégration sont dans [docs/repartition.md](docs/repartition.md). Le rôle de chaque fichier est expliqué dans [docs/role-des-fichiers.md](docs/role-des-fichiers.md). La vue d'architecture est dans [docs/architecture.md](docs/architecture.md), et les interfaces HTTP dans [docs/contrat-api.md](docs/contrat-api.md).

Chaque membre travaille sur une branche `feature/<module>`. Les fichiers partagés (`pom.xml`, configuration, sécurité, layout JSP, contrat API et migrations) sont modifiés par pull request avec revue d'au moins un autre membre.

## Commandes utiles

```bash
mvn test       # tests unitaires
mvn verify     # compilation, tests et contrôles Maven
mvn package    # produit target/smart-city.war
```

