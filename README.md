# TP 11 - Spring, Vue, tests et sécurité
## Objectifs du TP :
- Pratiquer Spring
- Découvrir Vue.js
- Savoir analyser un projet existant
- Évaluer la qualité d'un projet
- Réaliser des tests de sécurité statiques et dynamiques
- Faire des tests unitaires
## Contexte
Cinemax est une application vibe-codée permettant de réserver des tickets de cinéma. L'application est développée en Spring et Vue.js
Voilà la liste des fonctionnalités : 
- Authentification : inscription, connexion avec JWT, déconnexion, protection des routes par rôle (USER / ADMIN).
- Films : liste de tous les films, détail d'un film, recherche par titre, films les mieux notés, filtrage par genre, import via XML (endpoint admin).
- Séances : liste des séances, séances par film (futures uniquement), détail d'une séance avec places disponibles et prix.
- Réservations : réserver N places sur une séance, annulation d'une réservation, consultation de ses réservations, décompte automatique des places disponibles.
## Travail à faire
1. Analysez l'application existante : architecture, composants, modèle de données, règles métier, etc.
2. Utilisez un outil pour valider la qualité de l'application
3. Trouvez et corriger des failles de sécurité à l'aide de tests statiques
4. Ajoutez des fonctionnalités admin (CRUD Films et Séances) **avec des tests unitaires**
5. Utilisez un DAST (Zap, BurpSuite, ...) pour analyser dynamiquement les failles de l'application. Corrigez les potentielles failles détectées. 
