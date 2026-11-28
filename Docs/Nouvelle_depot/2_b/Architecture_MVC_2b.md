# 2.b — Architecture MVC

## Principe général

L’architecture MVC (Modèle – Vue – Contrôleur) est un patron d’architecture qui permet de séparer la logique métier, la présentation des données et la gestion des interactions avec l’utilisateur. Dans notre jeu d’aventure, cette organisation permet de distinguer les règles du jeu de son interface textuelle et du traitement des commandes du joueur.

Notre application repose déjà sur cette séparation, à travers la classe `AdventureGame` pour le modèle, l’interface `Gameview` et son implémentation `TextView` pour la vue, et la classe `GameController` pour le contrôleur.

## Le modèle (Model)

Le modèle représente les données et les règles métier du jeu. Sa classe centrale, `AdventureGame`, contient la maison, le joueur, la configuration, la stratégie de combat, l’état de la partie et le monstre actuellement combattu.

Il s’appuie notamment sur les classes `Maison`, `Salle`, `Porte`, `Joueur`, `Monstre`, `PersonnageSecondaire`, `Objet` et `Sac`, ainsi que sur les classes du package `combat`.

Il est responsable des actions du jeu, notamment les déplacements (`deplacer()`), le ramassage des objets (`ramasser()`), les combats (`combattre()`), le recrutement (`recruter()`), l’ouverture des portes (`ouvrirPorte()`) et la vérification des conditions de victoire (`verifierVictoire()`).

La classe `AdventureGame` ne dépend ni de la vue ni du contrôleur. Elle applique les règles du jeu indépendamment de la manière dont les informations sont présentées à l’utilisateur.

## La vue (View)

La vue est responsable de l’affichage des informations et de la récupération des commandes saisies par le joueur. Dans notre application, elle est définie par l’interface `Gameview`, qui déclare les opérations nécessaires à l’interaction avec l’utilisateur.

La classe `TextView` implémente cette interface et constitue la vue textuelle du jeu. Elle permet notamment d’afficher la carte (`afficherCarte()`), les informations d’une salle (`afficherSalle()`), l’inventaire (`afficherSac()`), l’état du joueur (`afficherJoueur()`), les résultats des combats (`afficherCombat()`) et les messages (`afficherMessage()`). Elle récupère également les commandes du joueur grâce à la méthode `lireCommande()`.

La vue utilise les données du modèle pour les présenter à l’utilisateur, mais ne décide pas si une action du jeu est autorisée. L’utilisation de l’interface `Gameview` permet d’envisager une autre implémentation de la vue sans modifier les règles métier.

## Le contrôleur (Controller)

Le contrôleur, représenté par la classe `GameController`, assure la coordination entre le modèle et la vue. Il possède une référence vers `AdventureGame` et une référence vers l’interface `Gameview`.

La méthode `demarrer()` initialise la partie, affiche la situation du joueur et lance la boucle principale du jeu. À chaque itération, le contrôleur récupère une commande à l’aide de `view.lireCommande()`, puis l’interprète grâce à la méthode `traiterCommande()`.

Selon la commande reçue, il sollicite le modèle pour effectuer l’action correspondante ou consulter les données du jeu. Il demande ensuite à la vue d’afficher les informations ou le résultat de l’action. Le contrôleur gère également les commandes inconnues et certaines validations liées à leur interprétation.

## Interaction entre les composants

[Consulter le diagramme MVC du jeu d’aventure](Diagramme_MVC.png)

*Figure 1 — Architecture MVC du jeu d’aventure.*

Le diagramme MVC illustre les échanges entre l’utilisateur, la vue, le contrôleur et le modèle. Dans notre implémentation, la mise à jour de la vue est pilotée par le contrôleur, sans mécanisme automatique de notification par le modèle.

Par exemple, lorsque le joueur souhaite se déplacer vers le nord :

1. Le joueur saisit la commande `z` dans l’interface textuelle.
2. Le contrôleur récupère cette commande à travers `view.lireCommande()` et appelle `traiterCommande()`.
3. La méthode `traiterDeplacement()` convertit la commande en `Direction.NORD` et appelle `model.deplacer(direction)`.
4. Le modèle vérifie les conditions du déplacement, sollicite le joueur pour effectuer celui-ci et vérifie les conditions de victoire en cas de réussite. Il retourne un booléen indiquant le résultat.
5. Si le déplacement réussit, le contrôleur demande à la vue d’afficher un message de confirmation et d’actualiser la carte. Sinon, il demande l’affichage d’un message indiquant que le déplacement est impossible.

Ainsi, le modèle gère les règles du jeu, le contrôleur organise les échanges et la vue présente les résultats à l’utilisateur.

## Intérêt de l’architecture MVC

Cette architecture facilite la maintenance du programme grâce à la séparation des responsabilités. Les règles métier peuvent évoluer indépendamment de leur représentation textuelle. Elle facilite également les tests du modèle sans avoir besoin de passer par l’interface utilisateur.

L’utilisation de l’interface `Gameview` réduit le couplage entre le contrôleur et l’implémentation concrète de la vue. Elle facilite l’ajout d’une nouvelle interface, par exemple graphique, même si une adaptation du traitement des interactions peut être nécessaire.

Dans la version actuelle, certaines entrées et sorties liées au choix initial de la maison sont encore réalisées directement dans `main.java`. La séparation MVC concerne donc principalement le déroulement de la partie. Le contrôleur réalise également certaines vérifications sur les objets lors du traitement des commandes.

En conclusion, l’architecture MVC permet d’organiser le jeu autour de trois composants distincts et complémentaires, tout en améliorant sa modularité, sa maintenabilité et son évolutivité.
