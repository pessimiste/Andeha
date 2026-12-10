# Répartition des tâches entre les quatre membres

La répartition validée est conservée. Chaque membre développe son domaine de bout en bout : modèle, BD, services, API, pages, assets, tests et documentation. M4 maintient le socle commun, mais n’écrit pas les DAO ou les écrans des autres modules.

## Vue d’ensemble

| Membre | Domaine | Code Java | Vues et assets |
| --- | --- | --- | --- |
| **M1** | Feux intelligents | `mg.smartcity.feux` | `views/trafic`, `assets/trafic` |
| **M2** | Simulateur 3D et dashboard global | `mg.smartcity.simulateur`, `mg.smartcity.dashboard` | `views/simulateur`, `views/admin`, assets correspondants |
| **M3** | Bus intelligents et covoiturage | `mg.smartcity.bus`, `mg.smartcity.covoiturage` | `views/bus`, `views/arret`, `views/covoiturage`, assets correspondants |
| **M4** | Socle et emploi/reconversion | `mg.smartcity.core`, `mg.smartcity.shared`, `mg.smartcity.emploi` | `views/core`, `views/emploi`, assets correspondants |

Les vues se trouvent sous `src/main/webapp/WEB-INF/` et les assets sous `src/main/webapp/`. Chacun possède aussi le sous-dossier de migrations, les tests et les documents UML de son domaine.

Le détail du rôle de chaque fichier prévu dans la structure est décrit dans [role-des-fichiers.md](role-des-fichiers.md).

## Membre 1 — Feux intelligents

**Objectif :** fournir le moteur qui choisit les phases des carrefours et les outils de supervision du trafic.

À développer :

- Modèles `Carrefour`, `Feu`, `Urgence`, `AlerteFeu` et historique des changements ; tables et DAO correspondants.
- Moteur Java pur : files d’attente, choix de phase, durée de vert, priorité aux urgences, détection de blocage et coordination entre carrefours.
- Règles de transition cohérentes : phases incompatibles, jaune, temps de dégagement, durée minimale et maximale, afin que les décisions simulées restent exploitables.
- Services, API versionnée, carte des feux, alertes et actions de l’opérateur ; permissions vérifiées côté serveur.
- Contrats de décision et de statistiques utilisables par M2 ; générateur de capteurs fictifs désactivable.
- Tests sur les urgences, blocages, transitions et files concurrentes ; rapport et UML du module.

**Première livraison :** un carrefour avec des files fournies en entrée et une décision reproductible, testé sans Tomcat. Puis une API qui expose exactement cette décision.

**À fournir à M2 tôt :** exemple JSON, identifiants de carrefours et d’approches, phases possibles, unités et erreurs. M1 est propriétaire de l’algorithme ; M2 dessine et anime son résultat.

## Membre 2 — Simulateur 3D et dashboard

**Objectif :** rendre visibles les effets des décisions et comparer les scénarios avec des mesures communes.

À développer :

- Réseau routier, scène Three.js, véhicules, charrettes, animation, commandes de lancement/pause/réinitialisation et suivi des files.
- Client JavaScript de l’API de M1 ; gestion claire d’une API indisponible. Un mode de démonstration local éventuel doit être identifié dans l’interface.
- Quatre scénarios : feux fixes ou intelligents, chacun avec ou sans charrettes. À paramètres identiques, conserver réseau, demande, durée et graine aléatoire pour une comparaison reproductible.
- Indicateurs définis avec M1 : attente moyenne, temps de parcours, débit et longueur des files ; unités et période d’observation explicites.
- Modèles, DAO, migrations et API pour enregistrer et relire les résultats de simulation.
- Dashboard global, graphiques et agrégation des statistiques livrées par les autres modules ; contrôles d’accès administrateur.
- Bibliothèques et ressources 3D locales avec version et licence conservées ; tests sur les calculs de statistiques et la sauvegarde des résultats, rapport et UML.

**Première livraison :** une scène simple avec un carrefour et quelques véhicules, puis affichage de la décision du moteur de M1. L’intégration précède les détails visuels.

**Dépendances :** décisions de M1 ; ETA et statistiques de M3 ; statistiques emploi et authentification de M4. M2 ne recalcule pas les indicateurs métier de ces modules et ne lit pas directement leurs tables.

## Membre 3 — Bus intelligents et covoiturage

**Objectif :** proposer une information voyageurs crédible et un parcours de réservation cohérent.

Pour les bus :

- Lignes, arrêts, bus, positions et comptages : modèle, tables, DAO et services.
- Calcul d’arrivée en Java pur, estimation « bus dans X min » et recommandation de renfort selon l’affluence.
- API ETA et statistiques, carte de suivi, écran public d’arrêt en lecture et espace gestionnaire.
- Génération désactivable de positions/comptages fictifs ; diffusion WebSocket après validation du fonctionnement par requêtes HTTP.
- Tests d’estimation : position absente ou ancienne, bus arrivé, trajet restant et affluence.

Pour le covoiturage :

- Trajets, réservations et avis ; publication, recherche, réservation et consultation de ses trajets.
- Partage des frais et validation des capacités ; transaction empêchant de réserver plus de places que disponibles lorsque plusieurs demandes arrivent simultanément.
- Contrôle de propriété des trajets et réservations, API, pages et statistiques du module.
- Tests métier pertinents, migrations, données de démonstration séparées, rapport et UML.

**Première livraison :** une ligne, deux arrêts et une ETA ; puis un trajet publiable avec réservation d’une place. Les avis, renforts et WebSockets viennent après ces parcours.

**À fournir à M2 tôt :** format de l’ETA, fraîcheur de la position et statistiques agrégées. M3 utilise les comptes de M4 et ne développe pas un système de connexion séparé.

## Membre 4 — Socle et emploi/reconversion

**Objectif :** rendre l’application commune installable, puis permettre le suivi d’un parcours de reconversion.

Pour le socle :

- Maintenir `pom.xml`, configuration, `.gitignore`, README et guide Eclipse/Tomcat ; coordonner les dépendances communes.
- Configurer PostgreSQL, le pool de connexions, le démarrage/arrêt des ressources et l’exécution unique des migrations Flyway.
- Développer utilisateurs, rôles, connexion/inscription/déconnexion, hachage des mots de passe et session.
- Mettre en place les protections communes des pages et des API, la protection CSRF et les outils de contrôle des rôles ; aider à sécuriser les ouvertures WebSocket.
- Fournir les réponses JSON et erreurs communes, l’accueil, les pages d’erreur, le layout et le menu. Chaque membre conserve ses styles et scripts métier.
- Maintenir les utilitaires génériques de `shared/` avec revue des membres concernés.

Pour l’emploi/reconversion :

- Profils des charretiers, bilans de compétences, orientation, formations et sessions de formation, offres, candidatures, placements et dossiers de financement.
- Modèle, migrations, DAO, services, API et écrans pour le candidat, l’employeur et le suivi administratif.
- Règles d’orientation explicables et calcul des échéances de financement ; validation des montants et durées. Le premier périmètre porte sur le suivi et les estimations, sans paiement réel.
- Statistiques agrégées pour le dashboard ; accès limité aux dossiers personnels selon le rôle et l’utilisateur.
- Tests d’orientation, financement et sécurité, rapport et UML.

**Première livraison :** accueil commun et lancement reproductible, puis authentification utilisable par les autres membres. Pour l’emploi : profil → bilan → proposition d’orientation avant d’ajouter financement et placement complet.

**Attention à la charge :** M4 possède le plus de fichiers transverses. Les autres membres peuvent proposer une modification du socle via une revue ; « responsable » ne signifie pas « seul autorisé à écrire ». Chacun intègre ses propres migrations, permissions, tests et écrans.

## Fichiers partagés et règles Git

| Élément | Responsable principal | Revue attendue |
| --- | --- | --- |
| `pom.xml`, configuration, layout, sécurité commune | M4 | membre concerné par la modification |
| `docs/contrat-api.md` | les quatre | producteur et consommateurs de l’API |
| Moteur et contrat des feux | M1 | M2 pour l’intégration simulateur |
| Contrat ETA et statistiques transport | M3 | M2 |
| Résultats de simulation et dashboard | M2 | membres producteurs des données |
| Migration d’un domaine | propriétaire du domaine | M4 pour l’ordre global, autre propriétaire si clé étrangère |

Chaque fonctionnalité part d’une branche courte, par exemple `feat/m1-decision-feux` ou `feat/m3-reservation`. Garder les changements de module séparés des changements communs aide la revue. Intégrer régulièrement la branche principale et éviter les modifications de masse sur les fichiers des autres membres.

Avant intégration : lancer la vérification Maven, joindre les vérifications utiles au changement, respecter le contrat et contrôler l’ordre des migrations. Les mots de passe, configurations locales, répertoires de compilation et installations Tomcat ne sont pas versionnés.

## Jalons communs

1. **Contrats et installation** : les quatre peuvent lancer le WAR ; rôles, routes, JSON et modèles d’identifiants sont convenus. M1 fournit une décision, M3 une ETA, M4 les interfaces du socle, M2 leurs clients.
2. **Parcours minimal par module** : un carrefour, un écran de simulation, une ligne de bus, une réservation, un bilan d’orientation. Utiliser des données de démonstration explicites si nécessaire.
3. **Intégration** : M2 utilise les décisions réelles de M1 et les statistiques des autres membres ; tous les parcours concernés utilisent la même identité et PostgreSQL.
4. **Enrichissement et validation** : urgences, blocages, renforts, 3D détaillée, formations, financement et temps réel ; comparaison reproductible des scénarios et correction des erreurs d’intégration.

À chaque jalon, le groupe démontre le même WAR sur Tomcat. Chaque membre présente son module et explique ses limites ; le dashboard et le simulateur s’appuient sur des contrats déjà testés.
