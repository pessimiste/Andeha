# Rôle des fichiers et responsabilité par membre

Ce guide reprend la structure prévue et indique **qui crée et maintient chaque fichier**, ainsi que son utilité. Les fichiers métier marqués « à créer » ne sont pas encore implémentés ; seuls le socle initial et les documents déjà présents dans le dépôt existent. Les dossiers de vues proposés dans la première structure sont placés sous `WEB-INF/views/` afin que les JSP soient ouvertes par un contrôleur.

Les exemples de versions Flyway `V1_1`, `V2_1`, etc. de la première ébauche sont des repères, pas des noms à réutiliser tels quels : toutes les migrations partagent le même historique. Suivez la convention globale expliquée dans [architecture.md](architecture.md#postgresql-et-flyway).

## Fichiers communs à l’équipe

| Fichier | Responsable | Rôle |
|---|---|---|
| `pom.xml` | M4, avec revue des autres membres | Déclare le WAR, les versions Java et les bibliothèques communes ; Maven compile, teste et assemble l’application. |
| `.gitignore` | M4 | Écarte les sorties de build, fichiers Eclipse propres à un poste et configurations qui peuvent contenir des secrets. |
| `README.md` | M4, contributions de tous | Explique l’installation et les commandes pour construire et lancer le projet. |
| `config/application-local.properties` | Chaque membre, localement | Surcharge les réglages propres à un poste ; le chemin est passé par `SMARTCITY_CONFIG` et le fichier reste ignoré par Git/hors du WAR. |
| `docs/architecture.md` | Tous, coordonné par M4 | Donne les règles techniques communes : couches, échanges, base, migrations, sécurité et intégration. |
| `docs/contrat-api.md` | Tous les producteurs et consommateurs, revue des quatre | Décrit les routes, JSON, unités, erreurs et permissions pour éviter que les modules se contredisent. |
| `docs/repartition.md` | Tous, coordonné par M4 | Attribue les domaines, les premières livraisons et les règles de travail Git. |
| `docs/role-des-fichiers.md` | Tous, coordonné par M4 | Sert de légende pour savoir qui possède un fichier et à quoi il sert. |
| `docs/rapport/membre1-feux.md` | M1 | Décrit conception, décisions métier, essais et limites du module feux. |
| `docs/rapport/membre2-simulateur-dashboard.md` | M2 | Décrit les scénarios, indicateurs, architecture 3D et dashboard. |
| `docs/rapport/membre3-bus-covoiturage.md` | M3 | Décrit l’ETA, l’affluence, le covoiturage et leurs validations. |
| `docs/rapport/membre4-core-emploi.md` | M4 | Décrit le socle, les règles d’accès et le parcours de reconversion. |
| `docs/uml/membre1/` | M1 | Contient les diagrammes du moteur, des entités et des cas d’usage feux. |
| `docs/uml/membre2/` | M2 | Contient les diagrammes du simulateur, des résultats et du dashboard. |
| `docs/uml/membre3/` | M3 | Contient les diagrammes bus, covoiturage et réservations. |
| `docs/uml/membre4/` | M4 | Contient les diagrammes utilisateurs, sécurité et reconversion. |

## Membre 1 — Feux intelligents

**Dossier Java :** `src/main/java/mg/smartcity/feux/`. M1 est responsable du calcul et de la supervision des feux, pas du socle de connexion commun.

| Fichier prévu | Rôle |
|---|---|
| `engine/TrafficEngine.java` | Point d’entrée pur du calcul : reçoit l’état du trafic et produit une décision. |
| `engine/IntersectionState.java` | Représente l’état observé d’un carrefour, notamment les files et les phases. |
| `engine/SignalDecision.java` | Transporte la phase à activer et sa durée ; résultat consommé par API et simulateur. |
| `engine/GreenWaveCoordinator.java` | Coordonne des décisions entre carrefours pour favoriser une onde verte. |
| `engine/EmergencyPriority.java` | Applique les règles de priorité aux véhicules d’urgence. |
| `engine/BlockageDetector.java` | Détecte les files ou situations qui correspondent à un blocage. |
| `model/Carrefour.java` | Entité métier représentant un carrefour. |
| `model/Feu.java` | État et propriétés d’un feu rattaché à un carrefour. |
| `model/AlerteFeu.java` | Alerte de panne, de blocage ou autre problème de circulation. |
| `model/Urgence.java` | Demande de priorité liée à une ambulance, à la police ou à une autre urgence autorisée. |
| `model/ChangementFeu.java` | Historique d’une transition ou d’une commande de feu. |
| `dao/CarrefourDao.java` | Lit et enregistre les carrefours en PostgreSQL. |
| `dao/FeuDao.java` | Lit et met à jour l’état persistant des feux. |
| `dao/AlerteDao.java` | Enregistre et recherche les alertes. |
| `dao/UrgenceDao.java` | Enregistre et recherche les urgences. |
| `service/FeuxService.java` | Orchestre les cas d’usage : lecture de l’état, décision, commandes et validations. |
| `service/MaintenanceService.java` | Gère les opérations et signalements de maintenance. |
| `api/FeuxApiServlet.java` | Expose les opérations générales des feux sous forme JSON. |
| `api/DecisionApiServlet.java` | Expose une décision au simulateur conformément au contrat ; la prévisualisation de scénario ne doit pas commander un feu réel. |
| `api/UrgenceApiServlet.java` | Reçoit et expose les demandes d’urgence autorisées. |
| `api/FeuxStatsServlet.java` | Renvoie les statistiques agrégées consommées par le dashboard. |
| `ws/FeuxWebSocket.java` | Publie les changements de feux en temps réel après mise en place de l’autorisation de handshake. |
| `sensor/SensorSimulator.java` | Produit des files et pannes fictives pour la démonstration ; désactivé par défaut hors test/démo. |
| `security/FeuxAccessFilter.java` | Contrôle les permissions des pages et des API feux ; le filtre commun M4 fournit l’identité. |
| `resources/db/migration/feux/*` | Crée et fait évoluer les tables feux ; M1 ajoute de nouvelles migrations, sans réécrire celles déjà appliquées. |
| `resources/db/seed/feux-seed.sql` | Données fictives de démonstration, lancées explicitement en développement uniquement. |
| `WEB-INF/views/trafic/index.jsp` | Page de la carte et de l’état des carrefours ; servie par un contrôleur après vérification des droits. |
| `WEB-INF/views/trafic/alertes.jsp` | Liste et détail des alertes de circulation. |
| `assets/trafic/css/trafic.css` | Présentation des écrans de supervision des feux. |
| `assets/trafic/js/map.js` | Affiche les carrefours et les feux sur la carte Leaflet. |
| `assets/trafic/js/feux-ws.js` | Reçoit et applique les évènements WebSocket de feux dans l’interface. |
| `test/java/mg/smartcity/feux/TrafficEngineTest.java` | Vérifie les décisions générales du moteur. |
| `test/java/mg/smartcity/feux/GreenWaveTest.java` | Vérifie la coordination entre carrefours. |
| `test/java/mg/smartcity/feux/EmergencyPriorityTest.java` | Vérifie que les urgences appliquent les priorités attendues. |

**Règle de séparation :** les classes sous `engine/` restent du Java pur, sans Servlet, WebSocket ni JDBC. Le DAO persiste les données, le service orchestre, et la servlet adapte HTTP/JSON.

## Membre 2 — Simulateur 3D et dashboard

**Dossiers Java :** `src/main/java/mg/smartcity/simulateur/` et `src/main/java/mg/smartcity/dashboard/`. Le gros du simulateur se trouve dans ses assets web.

| Fichier prévu | Rôle |
|---|---|
| `simulateur/model/ResultatSimulation.java` | Modèle d’un résultat calculé, avec ses indicateurs et paramètres utiles. |
| `simulateur/model/ScenarioConfig.java` | Paramètres d’un scénario : feux intelligents ou fixes, présence de charrettes, demande et graine de simulation. |
| `simulateur/dao/ResultatSimulationDao.java` | Enregistre et relit les résultats de simulation. |
| `simulateur/api/SimulationApiServlet.java` | Valide les demandes d’enregistrement et de consultation des simulations en JSON. |
| `simulateur/security/SimulateurAccessFilter.java` | Protège lancement, enregistrement et consultation des résultats selon la matrice de rôles. |
| `dashboard/api/DashboardApiServlet.java` | Fournit l’agrégation des statistiques que le dashboard affiche. Appelle les contrats de service convenus, pas les DAO internes des autres modules. |
| `dashboard/security/AdminAccessFilter.java` | Protège les indicateurs et fonctions d’administration selon les rôles autorisés. |
| `resources/db/migration/simulateur/*` | Crée et fait évoluer la table des résultats avec une version Flyway globale. |
| `WEB-INF/views/simulateur/index.jsp` | Conteneur de la scène 3D et de ses commandes. |
| `assets/simulateur/js/main.js` | Démarre le simulateur et relie les contrôles aux composants de la scène. |
| `assets/simulateur/js/scene.js` | Crée et gère la scène Three.js, la caméra, le rendu et l’éclairage. |
| `assets/simulateur/js/road-network.js` | Construit le réseau routier et ses carrefours. |
| `assets/simulateur/js/vehicles.js` | Crée et déplace les véhicules et les charrettes représentés. |
| `assets/simulateur/js/traffic-sim.js` | Pilote la progression temporelle, les flux et les mesures du scénario. |
| `assets/simulateur/js/traffic-lights.js` | Affiche dans la scène l’état des feux et les décisions reçues de M1. |
| `assets/simulateur/js/scenarios.js` | Configure et lance les comparaisons des scénarios. |
| `assets/simulateur/js/stats.js` | Calcule et affiche les indicateurs du simulateur selon les unités convenues. |
| `assets/simulateur/js/controls.js` | Gère les commandes lancer, pause, reprise et réinitialisation. |
| `assets/simulateur/js/api-client.js` | Appelle les API de décision feux, ETA bus et sauvegarde des résultats ; tient compte du context path et des erreurs. |
| `assets/simulateur/lib/three.module.js` | Bibliothèque Three.js embarquée pour que la scène fonctionne sans CDN ; version et licence à conserver. |
| `assets/simulateur/models/*` | Modèles 3D chargés par la scène, par exemple véhicules et carrefours. |
| `assets/simulateur/textures/*` | Textures appliquées à la route, aux bâtiments et aux objets 3D. |
| `assets/simulateur/css/simulateur.css` | Mise en page de la scène, des contrôles et des indicateurs. |
| `WEB-INF/views/admin/index.jsp` | Page du tableau de bord global. |
| `assets/admin/css/admin.css` | Présentation des cartes et graphiques administratifs. |
| `assets/admin/js/dashboard.js` | Charge et rafraîchit les indicateurs agrégés depuis l’API dashboard. |
| `assets/admin/js/charts.js` | Construit les graphiques à partir des réponses de statistiques. |

La première ébauche ne nommait pas de tests M2. M2 devrait ajouter au minimum des tests du calcul des indicateurs, de la validation de `ScenarioConfig` et de la persistance, sans tenter de tester le rendu Three.js comme un algorithme Java.

## Membre 3 — Bus intelligents et covoiturage

**Dossiers Java :** `src/main/java/mg/smartcity/bus/` et `src/main/java/mg/smartcity/covoiturage/`.

| Fichier prévu | Rôle |
|---|---|
| `bus/engine/ArrivalCalculator.java` | Calcule le temps estimé avant l’arrivée d’un bus à un arrêt. Reste indépendant de Servlet et JDBC. |
| `bus/engine/ReinforcementAdvisor.java` | Détermine si l’affluence justifie l’envoi d’un bus supplémentaire selon des règles testables. |
| `bus/model/Ligne.java` | Représente une ligne de transport. |
| `bus/model/Arret.java` | Représente un arrêt et ses informations d’affichage. |
| `bus/model/Bus.java` | Représente un bus et son rattachement à une ligne. |
| `bus/model/PositionBus.java` | Porte la position et l’heure de mesure d’un bus. |
| `bus/model/ComptagePassagers.java` | Représente un comptage d’usagers associé à un bus ou un arrêt. |
| `bus/dao/LigneDao.java` | Persiste et recherche les lignes. |
| `bus/dao/ArretDao.java` | Persiste et recherche les arrêts. |
| `bus/dao/BusDao.java` | Persiste et recherche les bus. |
| `bus/dao/PositionDao.java` | Enregistre et lit les positions des bus. |
| `bus/dao/ComptageDao.java` | Enregistre et lit les comptages de passagers. |
| `bus/service/BusService.java` | Orchestre la lecture des positions, ETA et comptages d’un bus. |
| `bus/service/LigneService.java` | Gère les lignes et les arrêts qui leur sont rattachés. |
| `bus/api/BusApiServlet.java` | Expose les opérations de consultation ou gestion des bus. |
| `bus/api/LigneApiServlet.java` | Expose les opérations sur les lignes. |
| `bus/api/ArretApiServlet.java` | Expose les opérations sur les arrêts. |
| `bus/api/EtaApiServlet.java` | Renvoie l’ETA utilisée par les écrans d’arrêt et le simulateur. |
| `bus/api/BusStatsServlet.java` | Renvoie des statistiques de bus et d’affluence pour le dashboard. |
| `bus/ws/BusWebSocket.java` | Diffuse les positions et ETA actualisées ; vérifie l’accès à l’ouverture de la connexion. |
| `bus/sensor/BusDataSimulator.java` | Génère positions et comptages fictifs pour la démo ; reste désactivé par défaut. |
| `bus/security/BusAccessFilter.java` | Protège pages bus et routes API avec les permissions du gestionnaire ou du rôle concerné. |
| `covoiturage/model/Trajet.java` | Décrit un trajet proposé par un conducteur, son départ, son arrivée et ses places. |
| `covoiturage/model/Reservation.java` | Décrit la demande/réservation d’une place et son état. |
| `covoiturage/model/Avis.java` | Porte un avis laissé après un trajet terminé. |
| `covoiturage/dao/TrajetDao.java` | Recherche, crée et met à jour les trajets. |
| `covoiturage/dao/ReservationDao.java` | Gère les réservations et leur capacité dans une transaction. |
| `covoiturage/dao/AvisDao.java` | Enregistre et recherche les avis. |
| `covoiturage/service/TrajetService.java` | Valide et orchestre la publication et recherche de trajets. |
| `covoiturage/service/ReservationService.java` | Vérifie identité, capacité et règles avant de réserver ou annuler. |
| `covoiturage/service/PartageFraisService.java` | Calcule une répartition de frais transparente à partir des paramètres convenus. |
| `covoiturage/api/TrajetApiServlet.java` | Expose recherche, publication et lecture de trajets. |
| `covoiturage/api/ReservationApiServlet.java` | Expose demande, consultation et annulation des réservations. |
| `covoiturage/api/AvisApiServlet.java` | Expose la création et la consultation des avis autorisés. |
| `covoiturage/api/CovoitStatsServlet.java` | Renvoie des statistiques agrégées, sans dossiers personnels. |
| `covoiturage/security/CovoitAccessFilter.java` | Protège les actions conducteur/passager et contribue aux contrôles de propriété. |
| `resources/db/migration/bus/*` | Crée et fait évoluer lignes, arrêts, bus, positions et comptages. |
| `resources/db/migration/covoiturage/*` | Crée et fait évoluer trajets, réservations et avis. |
| `resources/db/seed/bus-seed.sql` | Données de bus fictives, chargées volontairement en développement. |
| `resources/db/seed/covoiturage-seed.sql` | Données fictives de covoiturage, chargées volontairement en développement. |
| `WEB-INF/views/bus/index.jsp` | Écran de suivi général des bus. |
| `WEB-INF/views/bus/gestionnaire.jsp` | Écran de gestion des lignes, positions et renforts. |
| `WEB-INF/views/bus/passager.jsp` | Écran d’information destiné au passager. |
| `WEB-INF/views/arret/ecran.jsp` | Affiche en lecture les prochains bus à un arrêt, y compris en mode plein écran. |
| `assets/bus/css/bus.css` | Mise en page des écrans de bus. |
| `assets/bus/js/bus-map.js` | Affiche les lignes, arrêts et positions sur une carte. |
| `assets/bus/js/bus-ws.js` | Reçoit les mises à jour temps réel bus. |
| `assets/arret/css/arret.css` | Présentation adaptée à l’écran public d’arrêt. |
| `assets/arret/js/arret.js` | Charge et actualise l’ETA de l’arrêt affiché. |
| `WEB-INF/views/covoiturage/index.jsp` | Page d’entrée du covoiturage. |
| `WEB-INF/views/covoiturage/recherche.jsp` | Formulaire et résultats de recherche de trajets. |
| `WEB-INF/views/covoiturage/publier.jsp` | Formulaire de publication d’un trajet. |
| `WEB-INF/views/covoiturage/mes-trajets.jsp` | Affiche les trajets et réservations de l’utilisateur connecté. |
| `assets/covoiturage/css/covoit.css` | Mise en page des écrans de covoiturage. |
| `assets/covoiturage/js/covoit.js` | Relie les formulaires et actions covoiturage aux API. |
| `test/java/mg/smartcity/bus/ArrivalCalculatorTest.java` | Vérifie les cas d’ETA, y compris position absente ou dépassée. |
| `test/java/mg/smartcity/bus/ReinforcementAdvisorTest.java` | Vérifie les règles de renfort selon l’affluence. |
| `test/java/mg/smartcity/covoiturage/PartageFraisServiceTest.java` | Vérifie les montants et répartitions de frais. |

## Membre 4 — Socle central et emploi/reconversion

**Dossiers Java :** `src/main/java/mg/smartcity/core/`, `shared/` et `emploi/`. Le socle est partagé par toutes les fonctionnalités, alors que `emploi/` contient le métier d’accompagnement.

| Fichier prévu | Rôle |
|---|---|
| `core/config/AppConfig.java` | Lit les réglages communs, sans valeur secrète par défaut. **Présent dans le socle initial.** |
| `core/config/ConfigurationException` (classe imbriquée dans `AppConfig.java`) | Signale une configuration manquante ou incorrecte au démarrage. |
| `core/db/DataSourceProvider.java` | Crée et ferme le pool partagé ; les DAO empruntent chacun leur connexion. **Présent dans le socle initial.** |
| `core/db/MigrationRunner.java` | Configure et lance Flyway une fois au démarrage. **Présent dans le socle initial.** |
| `core/auth/User.java` | Modèle d’un compte utilisateur commun à l’application. |
| `core/auth/Role.java` | Énumère les rôles et profils autorisés. |
| `core/auth/UserDao.java` | Charge et persiste les utilisateurs. |
| `core/auth/AuthService.java` | Vérifie les identifiants et orchestre les sessions/authentifications. |
| `core/auth/PasswordHasher.java` | Hache et vérifie les mots de passe avec un algorithme adapté ; ne stocke jamais le clair. |
| `core/auth/LoginServlet.java` | Traite la soumission du formulaire de connexion. |
| `core/auth/LogoutServlet.java` | Invalide la session de l’utilisateur. |
| `core/auth/RegisterServlet.java` | Valide et crée un compte quand l’inscription est permise. |
| `core/security/AuthFilter.java` | Applique la connexion requise aux pages et API protégées, avec routes publiques définies explicitement. |
| `core/security/RoleChecker.java` | Outil partagé de vérification de rôle pour les filtres et servlets des modules. |
| `core/web/JsonResponse.java` | Produit des réponses JSON cohérentes, avec Jackson et les statuts HTTP adaptés. |
| `core/web/ApiException.java` | Représente une erreur applicative que la couche web convertit en réponse publique. |
| `core/web/BaseApiServlet.java` | Factorise les opérations communes aux servlets d’API, sans contenir de règles métier de module. |
| `core/listener/AppStartupListener.java` | Charge la configuration, démarre la BD/migrations si activées et ferme le pool à l’arrêt. **Présent dans le socle initial.** |
| `shared/*` | Outils et types véritablement communs ; les objets de métier restent dans le package de leur module. |
| `package-info.java` des modules | Présente le domaine et son propriétaire au niveau du package Java. Ces fichiers de repérage sont déjà présents pour `shared`, `feux`, `bus`, `covoiturage`, `emploi`, `simulateur` et `dashboard`. |
| `emploi/model/Charretier.java` | Profil métier de la personne en reconversion. |
| `emploi/model/Bilan.java` | Résultat du bilan de compétences et besoins d’accompagnement. |
| `emploi/model/Formation.java` | Catalogue d’une formation. |
| `emploi/model/Session.java` | Session planifiée d’une formation et ses places. |
| `emploi/model/OffreEmploi.java` | Offre publiée par un employeur. |
| `emploi/model/Candidature.java` | Candidature liée à une offre et à un bénéficiaire. |
| `emploi/model/Placement.java` | Résultat/suivi d’un placement professionnel. |
| `emploi/model/Financement.java` | Proposition ou suivi de financement de reconversion. |
| `emploi/dao/CharretierDao.java` | Lit et persiste les profils et leurs dossiers accessibles. |
| `emploi/dao/FormationDao.java` | Recherche formations et sessions. |
| `emploi/dao/OffreDao.java` | Recherche et gère les offres. |
| `emploi/dao/CandidatureDao.java` | Crée et suit les candidatures. |
| `emploi/dao/PlacementDao.java` | Enregistre et recherche les placements. |
| `emploi/dao/FinancementDao.java` | Persiste propositions et échéanciers de financement. |
| `emploi/service/OrientationService.java` | Applique des règles d’orientation explicables au bilan d’une personne. |
| `emploi/service/FinancementService.java` | Calcule échéances et mensualités ; ne déclenche pas de paiement réel. |
| `emploi/service/PlacementService.java` | Orchestre candidatures, suivi employeur et placement. |
| `emploi/api/CharretierApiServlet.java` | Expose lecture et mise à jour autorisées du dossier de reconversion. |
| `emploi/api/FormationApiServlet.java` | Expose le catalogue et les inscriptions aux formations. |
| `emploi/api/OffreApiServlet.java` | Expose recherche et publication d’offres selon le rôle. |
| `emploi/api/CandidatureApiServlet.java` | Expose les candidatures autorisées. |
| `emploi/api/EmploiStatsServlet.java` | Renvoie des indicateurs agrégés pour le dashboard. |
| `emploi/security/EmploiAccessFilter.java` | Contrôle les accès candidat, conseiller, employeur et administrateur aux pages emploi. Les API doivent également appliquer leurs contrôles. |
| `resources/db/migration/core/*` | Crée et fait évoluer utilisateurs et rôles. |
| `resources/db/migration/emploi/*` | Crée et fait évoluer les dossiers, formations, offres et financements. |
| `resources/db/seed/core-seed.sql` | Utilisateurs de démonstration pour les tests locaux seulement ; ne pas créer de comptes de démo en production. |
| `resources/db/seed/emploi-seed.sql` | Dossiers et offres fictifs, chargés explicitement en développement. |
| `WEB-INF/web.xml` | Configure l’application Servlet, la page d’accueil, sessions et pages d’erreur. **Présent, versionné au format Jakarta 6.1.** |
| `src/main/webapp/index.jsp` | Redirige vers le contrôleur d’accueil `/accueil`, sans contenir la logique de la page. **Présent dans le socle initial.** |
| `core/web/HomeServlet.java` | Route `/accueil` vers la vue d’accueil interne. **Présent dans le socle initial.** |
| `core/web/LoginPageServlet.java` | Affiche la vue de connexion ; le traitement d’authentification reste à réaliser. **Présent comme placeholder.** |
| `WEB-INF/views/core/index.jsp` | Accueil commun et liens d’accès aux modules. **Présent dans le socle initial.** |
| `WEB-INF/views/core/login.jsp` | Vue du formulaire de connexion. **Présente comme placeholder.** |
| `WEB-INF/views/core/register.jsp` | Vue d’inscription, si l’équipe autorise l’inscription. |
| `WEB-INF/views/core/403.jsp` | Page affichée lorsqu’une action est interdite. **Présente dans le socle initial.** |
| `WEB-INF/views/core/404.jsp` | Page affichée pour une URL absente. **Présente dans le socle initial.** |
| `WEB-INF/layout/header.jspf` | Fragment commun d’en-tête HTML. |
| `WEB-INF/layout/menu.jspf` | Navigation dont les options dépendent du rôle connecté. |
| `WEB-INF/layout/footer.jspf` | Fragment commun de pied de page. |
| `assets/core/css/*` | Styles partagés qui ne remplacent pas les styles de module. |
| `assets/core/js/*` | Scripts partagés, par exemple helpers de session, API et context path. |
| `WEB-INF/views/emploi/index.jsp` | Page d’entrée du parcours de reconversion. |
| `WEB-INF/views/emploi/bilan.jsp` | Saisie ou consultation du bilan de compétences. |
| `WEB-INF/views/emploi/formations.jsp` | Recherche et consultation de formations. |
| `WEB-INF/views/emploi/offres.jsp` | Consultation et recherche d’offres. |
| `WEB-INF/views/emploi/employeur.jsp` | Espace employeur pour publier des offres et traiter les candidatures autorisées. |
| `WEB-INF/views/emploi/admin-suivi.jsp` | Suivi administratif des parcours, avec droits limités par rôle. |
| `WEB-INF/views/emploi/financement.jsp` | Présentation de l’estimation et de l’échéancier de financement. |
| `assets/emploi/css/emploi.css` | Styles du module de reconversion. |
| `assets/emploi/js/emploi.js` | Relie les formulaires emploi aux API et affiche leurs réponses. |
| `test/java/mg/smartcity/core/*` | Tests de configuration, authentification, rôles et utilitaires communs. |
| `test/java/mg/smartcity/emploi/OrientationServiceTest.java` | Vérifie les règles d’orientation avec différents bilans. |
| `test/java/mg/smartcity/emploi/FinancementServiceTest.java` | Vérifie les calculs d’échéances et leurs limites. |

**Déjà présent dans le dépôt :** configuration, pool, migration runner, listener de démarrage, routes d’accueil et de vue de connexion, configuration Jakarta et vues core minimales. L’authentification n’est pas encore réalisée par le placeholder de connexion.

## Trois règles qui évitent les conflits

1. Un membre modifie les fichiers de son module ; une modification d’un fichier partagé comme `pom.xml`, `web.xml` ou le contrat API se fait par pull request et revue.
2. Les autres modules appellent les API ou contrats publics, jamais les classes DAO internes d’un autre membre.
3. Le responsable crée ses migrations, mais la numérotation est globale à toute la base : M4 vérifie l’ordre et les modules concernés relisent les changements de clés étrangères.
