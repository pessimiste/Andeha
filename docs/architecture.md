# Architecture de Smart City Antananarivo

## Choix retenu

Smart City Antananarivo est un **monolithe modulaire** : un dépôt, un projet Maven, une application WAR, un déploiement sur Tomcat et une base PostgreSQL. Les modules sont des packages métier, pas des applications séparées. Cette organisation permet aux quatre membres de travailler dans des dossiers distincts tout en gardant une installation simple.

Le socle initial prépare la construction et l’organisation du projet. Les dossiers réservés aux modules ne signifient pas que l’authentification, les moteurs, les API ou les WebSockets sont déjà implémentés. Les fonctionnalités à développer et leurs responsables sont décrits dans [la répartition des tâches](repartition.md).

## Organisation des fichiers

```text
Andeha/
├── pom.xml                         # construction et dépendances communes
├── README.md                       # installation Eclipse et lancement
├── docs/
│   ├── architecture.md
│   ├── repartition.md
│   ├── contrat-api.md
│   ├── rapport/                    # un rapport par membre
│   └── uml/                        # un dossier par membre
├── src/main/java/mg/smartcity/
│   ├── core/                       # M4 : configuration, BD, sécurité, web commun
│   ├── shared/                     # M4 + revue : outils génériques strictement utiles
│   ├── feux/                       # M1
│   ├── bus/                        # M3
│   ├── covoiturage/                # M3
│   ├── emploi/                     # M4
│   ├── simulateur/                 # M2
│   └── dashboard/                  # M2
├── src/main/resources/
│   ├── application.properties      # valeurs par défaut sans secret
│   └── db/migration/
│       ├── core/
│       ├── feux/
│       ├── bus/
│       ├── covoiturage/
│       ├── emploi/
│       └── simulateur/
├── src/main/webapp/
│   ├── WEB-INF/
│   │   ├── web.xml
│   │   └── views/
│   │       ├── core/               # accueil, connexion, erreurs, layout commun
│   │       ├── trafic/
│   │       ├── bus/
│   │       ├── arret/
│   │       ├── covoiturage/
│   │       ├── emploi/
│   │       ├── simulateur/
│   │       └── admin/
│   └── assets/
│       ├── core/
│       ├── trafic/
│       ├── bus/
│       ├── arret/
│       ├── covoiturage/
│       ├── emploi/
│       ├── simulateur/             # CSS, JS, bibliothèque 3D, modèles, textures
│       └── admin/
└── src/test/
    ├── java/mg/smartcity/           # tests regroupés par module
    └── resources/                  # jeux de données réservés aux tests
```

Les JSP sont internes à l’application : un contrôleur reçoit la requête, prépare les données puis fait un `forward` vers `WEB-INF/views/...`. L’accueil utilise `/accueil`. Les autres contrôleurs et leurs routes sont à développer dans chaque module. Les fichiers CSS et JavaScript restent publics sous `assets/<module>/`.

## Responsabilités à l’intérieur d’un module

Chaque membre crée les classes nécessaires au fur et à mesure ; il n’est pas utile de remplir le projet de classes vides.

| Dossier | Contenu | Exemple |
| --- | --- | --- |
| `model/` | Objets et états du domaine | `Carrefour`, `Trajet`, `Formation` |
| `engine/` | Algorithmes Java indépendants du serveur et de la BD | `TrafficEngine`, `ArrivalCalculator` |
| `dao/` | Requêtes JDBC et lecture/écriture PostgreSQL | `FeuDao`, `ReservationDao` |
| `service/` | Cas d’usage, validation métier et transactions | `FeuxService`, `PlacementService` |
| `contract/` | Interfaces et DTO destinés aux autres modules | requête/décision du moteur, statistiques |
| `api/` | Servlets JSON et conversion requêtes/réponses | `DecisionApiServlet` |
| `web/` | Contrôleurs des pages JSP | contrôleur de la carte des feux |
| `security/` | Permissions propres au module | vérification du droit de modifier un trajet |
| `ws/` | Diffusion d’événements quand le temps réel est ajouté | état des feux ou position des bus |
| `sensor/` | Générateurs de données pour la démonstration | files d’attente et positions fictives |

Le chemin habituel est `Servlet → Service → DAO → PostgreSQL`. Un moteur reçoit des données Java et renvoie un résultat Java ; il ne dépend ni de `jakarta.*` ni de JDBC. Une horloge et une graine aléatoire injectables permettent de reproduire les scénarios.

Les servlets traitent plusieurs requêtes simultanément : ne pas conserver d’utilisateur, de requête ou de connexion JDBC dans leurs champs. Une transaction couvrant plusieurs DAO est pilotée par le service avec une même connexion empruntée au pool, puis rendue au pool.

## Échanges entre modules

Un module expose des contrats publics dans son propre `contract/`. Un autre module ne lit pas ses DAO ni ses tables directement. Le package `shared/` reste limité aux outils génériques réellement partagés ; les DTO de feux restent dans `feux/contract/`.

- Le navigateur du simulateur appelle l’API de décision de M1. M2 ne recopie pas l’algorithme des feux dans JavaScript.
- Le dashboard reçoit les statistiques fournies par chaque domaine. S’il les agrège en Java, il appelle les interfaces de service convenues, sans requête HTTP vers le même Tomcat.
- Les bus et le covoiturage utilisent les identifiants des utilisateurs gérés par le socle, sans créer un deuxième système de connexion.
- Les routes HTTP JSON commencent par `/api/v1/`. Les formats, unités, erreurs et droits sont définis dans [le contrat API](contrat-api.md).
- Les liens JSP, les appels `fetch` et les URL WebSocket doivent tenir compte du `contextPath` ; ne pas coder `/Andeha` en dur dans les modules.

Le contrat est stabilisé au premier jalon, puis évolue par changement explicite examiné avec les membres concernés. Une URL stable avec un format modifié sans prévenir constitue aussi une rupture de contrat.

## PostgreSQL et Flyway

Un seul `DataSource` fournit un pool de connexions pour l’application. Chaque opération emprunte une connexion puis la ferme avec `try-with-resources`, ce qui la rend au pool. Une unique `Connection` partagée entre tous les utilisateurs est à proscrire.

Flyway utilise un historique commun. Les dossiers de modules servent à ranger les fichiers ; ils ne créent pas six suites de versions indépendantes. La convention de nommage est :

```text
V20261210103000__core_utilisateurs.sql
V20261210104500__feux_carrefours.sql
V20261210110000__bus_lignes_arrets.sql
```

Les quatorze chiffres représentent une date/heure UTC et chaque version doit être unique. Avant intégration, vérifier que la nouvelle version est supérieure à la plus grande version déjà intégrée et appliquée. Les branches longues exigent une coordination : un timestamp seul ne résout pas les migrations arrivées en retard. Ne jamais renommer ni modifier une migration déjà appliquée sur une base conservée ; ajouter une nouvelle migration. Les modifications croisées entre tables sont revues avec les propriétaires concernés.

Les données fictives sont chargées séparément et volontairement en développement. Elles ne doivent pas créer automatiquement de comptes de démonstration dans une installation réelle. Les tests d’intégration doivent vérifier à la fois une installation vide et la mise à niveau d’une base existante.

La BD est désactivée par défaut dans le socle (`db.enabled=false`) pour que chacun puisse lancer l’accueil avant d’installer PostgreSQL. L’activation et les identifiants sont configurés sur chaque poste, notamment avec `SMARTCITY_DB_ENABLED`, `SMARTCITY_DB_URL`, `SMARTCITY_DB_USERNAME` et `SMARTCITY_DB_PASSWORD`. Le fichier `config/application-local.properties` est ignoré par Git et reste hors du WAR ; `SMARTCITY_CONFIG` désigne son chemin absolu au démarrage. Voir le README pour le chargement exact de la configuration.

`app.timezone=Indian/Antananarivo` sert à l’affichage local. Les horodatages échangés par API doivent inclure leur fuseau ou leur décalage ; les durées du trafic sont en secondes, les distances en mètres et les montants en ariary selon le contrat.

## Sécurité à développer dans le socle

M4 implémente la connexion, le hachage des mots de passe, la session, les protections CSRF et les contrôles communs. Chaque membre ajoute les autorisations propres à ses opérations : un conducteur ne peut pas modifier le trajet d’un autre conducteur, par exemple.

La protection doit couvrir les pages **et** les API : protéger `/trafic/*` ne protège pas `/api/v1/feux/*`. Les connexions WebSocket devront vérifier identité, droits et origine à leur ouverture ; une simple page protégée ne suffit pas. Les routes publiques, comme l’écran d’un arrêt, sont autorisées explicitement en lecture. Les contrôles sont réalisés côté serveur, même si le menu masque une fonctionnalité.

Ces éléments sont un travail à réaliser ; l’ossature et les JSP sous `WEB-INF` ne constituent pas à elles seules une authentification.

## Maven, Eclipse et Tomcat

Le `pom.xml` fixe le packaging WAR, les versions des bibliothèques et le niveau Java 17. Chaque poste utilise JDK 17 pour Maven et Tomcat 11. Les API fournies par Tomcat, notamment Servlet, sont des dépendances Maven `provided`. Le code web utilise `jakarta.*` ; `javax.sql.DataSource` reste une API Java SE du JDK.

Importer le dossier par **File → Import → Maven → Existing Maven Projects**. Pour le projet Eclipse existant, utiliser **Configure → Convert to Maven Project** si nécessaire, puis **Maven → Update Project**. Configurer localement le JDK 17 et un serveur Tomcat 11 ; un nom de serveur propre à un poste ne doit pas devenir une exigence du dépôt. La même application doit pouvoir être construite hors Eclipse avec Maven.

## Critère d’intégration

Une modification est intégrable lorsqu’elle compile, que ses tests pertinents passent, que ses migrations sont ordonnées et que les échanges documentés restent compatibles. Chaque membre vérifie son parcours complet : page/API, service et persistance si elle est utilisée. Le groupe vérifie régulièrement le WAR commun sur Tomcat, sans attendre la fin du projet.
