# Maquette Andeha

Ouvrir `maquette.html` dans un navigateur. La maquette est autonome et ne nécessite ni Tomcat, ni PostgreSQL, ni connexion réseau.

Les six espaces suivent `docs/repartition.md` et `docs/contrat-api.md` : feux, bus, covoiturage, emploi/reconversion, simulateur et dashboard. Le socle commun est présenté dans l’onglet Architecture du dashboard.

- La reconversion suit profil → bilan expliqué → orientation → formations et candidatures, avec suivi conseiller et estimation de financement. Les dossiers et demandes restent en mémoire pendant la session ; recharger la page les efface. L’échéancier est indicatif, sans intérêt, frais ou paiement réel.
- Le simulateur permet de choisir feux fixes/intelligents et présence/absence de charrettes, avec demande, durée et graine communes. Les commandes pilotent un aperçu CSS animé. La scène Three.js, le moteur Java et la sauvegarde des résultats restent à intégrer ; aucune mesure de performance n’est inventée.
- Le dashboard affiche les données agrégées de démonstration des modules. Les anciens objectifs de trajet fictifs sont remplacés par un accès à la comparaison des scénarios.

Les API documentées restent des contrats prévus : la maquette ne les appelle pas et ne prétend pas implémenter l’authentification ou les contrôles de rôles. Les données du trafic, des bus et du covoiturage utilisent le stockage local existant. Les affichages de date utilisent le fuseau d’Antananarivo.

L’accueil distingue les services des habitants et les espaces professionnels prévus dans la documentation. Les intitulés de profils servent à présenter les parcours ; ils ne constituent pas une authentification.

L’espace employeur permet de publier une offre fictive et de voir le nombre de candidatures. Un bilan doit être renseigné avant une demande de formation ou une candidature. Ces offres, demandes et bilans restent en mémoire jusqu’au rechargement ; leurs compteurs agrégés sont repris dans le dashboard. Les dates de départ des trajets sont interprétées dans le fuseau d’Antananarivo.
