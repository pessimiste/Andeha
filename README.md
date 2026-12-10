# Smart City Antananarivo

Application web Java modulaire pour la circulation à Antananarivo : feux intelligents, bus, covoiturage, reconversion des charretiers, simulateur et tableau de bord.

Le projet est un **monolithe modulaire** : un seul projet Maven, un seul fichier WAR et un déploiement Tomcat 11. Les modules sont séparés par fonctionnalité dans `mg.smartcity`, mais partagent le socle `core` et les contrats du package `shared`.

## Prérequis

- JDK 26 et Maven 3.9 ou plus récent ;
- Tomcat 11 ;
- PostgreSQL (pour l'exécution complète) ;
- Eclipse avec m2e, ou toute IDE Maven.

Tomcat 11 utilise les API web Jakarta : les imports Servlet, WebSocket et annotations sont en `jakarta.*`. Les types Java SE, comme `javax.sql.DataSource`, restent ceux du JDK.

## Démarrer dans Eclipse

1. Importer le dossier comme **Existing Maven Project**.
2. Configurer le JDK 26 dans Eclipse et dans Maven.
3. Pour la base locale, copier `src/main/resources/application.properties` vers `config/application-local.properties`, puis renseigner les paramètres. Pour la charger, définir `SMARTCITY_CONFIG` sur le chemin absolu du fichier dans la configuration d’exécution du serveur Eclipse. Ce fichier est ignoré par Git et reste hors du WAR. Pour démarrer sans PostgreSQL, laisser `db.enabled=false`. Vous pouvez aussi fournir les quatre paramètres BD avec `SMARTCITY_DB_ENABLED`, `SMARTCITY_DB_URL`, `SMARTCITY_DB_USERNAME` et `SMARTCITY_DB_PASSWORD`.
4. Exécuter `mvn verify`.
5. Déployer `target/smart-city.war` sur Tomcat 11. La page d'accueil de vérification est `/accueil`.

Les fichiers `.project`, `.classpath` et `.settings/` sont propres à une installation Eclipse et sont ignorés par Git. Maven reste la source de vérité.

## Organisation et travail en équipe

La répartition détaillée, les responsabilités et les règles d'intégration sont dans [docs/repartition.md](docs/repartition.md). Le rôle de chaque fichier est expliqué dans [docs/role-des-fichiers.md](docs/role-des-fichiers.md). La vue d'architecture est dans [docs/architecture.md](docs/architecture.md), et les interfaces HTTP dans [docs/contrat-api.md](docs/contrat-api.md).

Chaque membre travaille sur une branche `feature/<module>`. Les fichiers partagés (`pom.xml`, configuration, sécurité, layout JSP, contrat API et migrations) sont modifiés par pull request avec revue d'au moins un autre membre.

## Commandes utiles

```bash
mvn test       # tests unitaires
mvn verify     # compilation, tests et contrôles Maven
mvn package    # produit target/smart-city.war
```

