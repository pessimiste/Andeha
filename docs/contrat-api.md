# Contrat API Smart City

Version 1 - contrat de travail pour l'integration des modules

Ce document fixe les conventions d'echange entre l'interface web, les modules Java et le simulateur. **Toutes les routes de ce document sont des routes planifiees (DRAFT) : elles ne sont pas declarees implementees par ce fichier.** Chaque module les implemente progressivement et ajoute ses schemas de requete/reponse avant de livrer sa fonctionnalite. Toute modification incompatible doit etre discutee avant d'etre fusionnee.

## Conventions communes

- Les API HTTP sont sous `/api/v1`. Les routes de pages JSP ne font pas partie de ce contrat.
- Les requetes et reponses utilisent `application/json; charset=UTF-8`. Les noms de proprietes sont en `camelCase`.
- Les identifiants sont opaques pour le client (actuellement des entiers positifs en base) ; ne pas construire un identifiant a partir de sa valeur.
- Les collections paginees utilisent `page` (base zero) et `size` (defaut 20, maximum 100). Une reponse paginee contient `data.items`, `data.page`, `data.size` et `data.totalItems`.
- Les valeurs enumerees sont des chaines stables en `UPPER_SNAKE_CASE`. Les unites doivent apparaitre dans les noms de champs ou etre explicitees dans la documentation du champ.
- Les dates et heures absolues sont des chaines RFC 3339 en UTC, par exemple `2026-12-10T08:30:00Z`. Les heures locales sont interpretees dans le fuseau `Indian/Antananarivo` et doivent inclure leur date. La duree est exprimee en secondes ou minutes selon le nom du champ.
- Une reponse de succes contenant un corps suit `{ "data": ... }`. Une suppression reussie renvoie `204 No Content` sans corps. Une erreur suit `{ "error": { "code": "...", "message": "...", "details": {} } }` ; `details` peut etre omis.
- Codes HTTP : `200` lecture/mise a jour, `201` creation (avec en-tete `Location` si applicable), `204` suppression, `400` validation ou parametres invalides, `401` non authentifie, `403` non autorise, `404` absent, `409` conflit metier, `500` erreur inattendue. Ne jamais envoyer de trace Java ni de secret au client.
- L'authentification utilise la session web ; les mutations doivent verifier l'autorisation et la protection CSRF. Les points WebSocket sont authentifies lors du handshake et appliquent les memes roles que les routes correspondantes.
- Les API ne renvoient jamais de mot de passe, hash de mot de passe, jeton de session, ni donnees personnelles non necessaires.

Exemple d'erreur de validation :

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "La requete contient des champs invalides.",
    "details": { "passengerCount": "doit etre superieur ou egal a 1" }
  }
}
```

## Routes ciblees

Les methodes et proprietes marquees par des noms generiques sont a detailler par le proprietaire avant implementation. Ne pas ajouter silencieusement un nouveau format d'echange.

| Module | Route | Usage |
|---|---|---|
| Feux | `GET /api/v1/feux/carrefours` | Lister les carrefours, filtres et pagination optionnels |
| Feux | `GET /api/v1/feux/carrefours/{id}` | Lire un carrefour et son etat courant |
| Feux | `POST /api/v1/feux/decision` | Obtenir une decision de preview pour le simulateur, sans modifier l'etat reel ; le corps porte l'identifiant, l'etat de trafic et une graine de scenario |
| Feux | `POST /api/v1/feux/urgences` | Signaler une urgence autorisee |
| Feux | `GET /api/v1/feux/alertes?etat=ACTIVE` | Lister les alertes |
| Feux | `GET /api/v1/feux/stats` | Statistiques pour le tableau de bord |
| Bus | `GET /api/v1/bus/lignes` | Lister les lignes |
| Bus | `GET /api/v1/bus/arrets?ligneId={id}` | Lister les arrets, eventuellement par ligne |
| Bus | `GET /api/v1/bus/eta?arretId={id}` | Temps d'arrivee estime (simulateur et affichage d'arret) |
| Bus | `GET /api/v1/bus/positions?ligneId={id}` | Positions courantes des bus |
| Bus | `POST /api/v1/bus/comptages` | Enregistrer un comptage de passagers autorise |
| Bus | `GET /api/v1/bus/stats` | Statistiques de frequentation et service |
| Covoiturage | `GET /api/v1/covoiturage/trajets?depart=...&arrivee=...&date=...` | Rechercher des trajets disponibles |
| Covoiturage | `POST /api/v1/covoiturage/trajets` | Publier un trajet comme conducteur |
| Covoiturage | `GET /api/v1/covoiturage/trajets/{id}` | Lire le detail public d'un trajet disponible |
| Covoiturage | `POST /api/v1/covoiturage/trajets/{id}/reservations` | Demander une reservation comme passager |
| Covoiturage | `GET /api/v1/covoiturage/mes-trajets` | Lire ses trajets et reservations selon son role |
| Covoiturage | `POST /api/v1/covoiturage/reservations/{id}/annulation` | Annuler une reservation selon les regles metier |
| Covoiturage | `POST /api/v1/covoiturage/trajets/{id}/avis` | Deposer un avis apres un trajet termine |
| Covoiturage | `GET /api/v1/covoiturage/stats` | Statistiques agregees sans donnees personnelles |
| Emploi | `GET /api/v1/emploi/charretiers/{id}` | Lire un dossier selon les droits d'acces |
| Emploi | `POST /api/v1/emploi/charretiers/{id}/bilan` | Creer ou mettre a jour un bilan d'orientation |
| Emploi | `GET /api/v1/emploi/formations` | Rechercher des formations disponibles |
| Emploi | `POST /api/v1/emploi/formations/{id}/inscriptions` | Inscrire un beneficiaire selon son dossier |
| Emploi | `GET /api/v1/emploi/offres` | Rechercher des offres d'emploi |
| Emploi | `POST /api/v1/emploi/offres` | Publier une offre comme employeur autorise |
| Emploi | `POST /api/v1/emploi/offres/{id}/candidatures` | Candidater avec le dossier courant |
| Emploi | `GET /api/v1/emploi/financements/{id}` | Lire une proposition ou un echeancier accessible |
| Emploi | `GET /api/v1/emploi/stats` | Statistiques agregees de reconversion et placement |
| Simulateur | `POST /api/v1/simulateur/resultats` | Enregistrer un resultat et sa configuration de scenario |
| Simulateur | `GET /api/v1/simulateur/resultats/{id}` | Relire un resultat accessible |
| Simulateur | `GET /api/v1/simulateur/resultats` | Lister ses resultats avec pagination |
| Dashboard | `GET /api/v1/dashboard` | Agreger les indicateurs autorises pour la vue globale |

Chaque route doit valider les entrees cote serveur et appliquer les autorisations meme si l'interface masque l'action. Les routes d'ecriture emploient les corps JSON documentes par le module et repondent avec l'enveloppe commune. Les routes de statistiques renvoient des nombres agreges, pas des dossiers individuels. La decision `POST /feux/decision` est une preview pure : elle ne commande jamais un feu et n'ecrit pas la base ; elle est reservee aux roles `ADMIN`, `OPERATEUR_TRAFIC` et `ANALYSTE`.

## Evenements temps reel

Les points WebSocket cibles sont `/ws/v1/feux` et `/ws/v1/bus`. Les messages sont des objets JSON avec au minimum `type`, `sentAt` (UTC RFC 3339) et `data`. Les types d'evenements et leurs schemas doivent etre ajoutes ici avant que les consommateurs en dependent. Les evenements informent le client ; les operations de commande restent autorisees cote serveur et protegees par role.

## Roles et proprietaires

Les noms de roles sont des valeurs cibles et seront raccordes a l'enum `Role` du socle. La matrice exacte d'acces doit etre completee avant l'ouverture des API a plusieurs profils.

| Groupe de routes | Proprietaire | Roles cibles |
|---|---|---|
| `/feux/*`, `/ws/v1/feux` | Membre 1 | `OPERATEUR_TRAFIC` pour les commandes ; lecture selon la politique commune |
| `/bus/*`, `/ws/v1/bus` | Membre 3 | `GESTIONNAIRE_BUS` pour la gestion et les comptages ; lecture publique des ETA si validee |
| `/covoiturage/*` | Membre 3 | `CONDUCTEUR`, `PASSAGER`, moderation `ADMIN` |
| `/emploi/*` | Membre 4 | `CHARRETIER`, `CONSEILLER_EMPLOI`, `EMPLOYEUR`, `ADMIN` selon l'action |
| `/simulateur/*` | Membre 2 | `ANALYSTE` et `ADMIN` pour les resultats prives et le lancement |
| `/dashboard` | Membre 2 | `ADMIN` et roles explicitement autorises aux indicateurs |
| authentification, erreurs, enveloppes et securite communes | Membre 4 | Socle central ; ne remplace pas le controle d'acces de chaque ressource |

Les appels du simulateur vers les decisions de feux et les ETA bus passent par ces contrats. A l'interieur de l'application Java, l'agregation de services peut se faire par des interfaces partagees ; un module ne doit pas importer directement le DAO interne d'un autre module.

## Evolution du contrat

Le membre proprietaire d'une route maintient sa fiche (methodes, parametres, schemas, roles et exemples). Tout changement de route, de champ, d'unite, de statut ou de permission passe par une pull request qui met a jour ce fichier et les tests du producteur et du consommateur. Les quatre membres relisent les changements qui touchent `shared`, l'authentification, les enveloppes communes ou une interface utilisee par un autre module.

Les ajouts optionnels sont preferes aux changements incompatibles. Une suppression ou une modification incompatible exige une nouvelle version (`/api/v2`) et une periode de migration convenue. Le contrat est donc stable pour une version publiee, mais il peut evoluer par accord de l'equipe.
