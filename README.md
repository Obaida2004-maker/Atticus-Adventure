# Jeu d'Aventure — Projet POO

Projet réalisé dans le cadre du cours de **Programmation Orientée Objet (POO)**.

Le projet consiste à développer un jeu d'aventure dans lequel un joueur explore une maison composée de plusieurs salles, collecte des objets, combat des monstres et interagit avec différents personnages.


## Fonctionnalités principales

Le jeu permet notamment de :

- Explorer différentes salles ;
- Se déplacer entre les salles à travers des portes ;
- Ramasser et utiliser différents objets ;
- Gérer un inventaire ;
- Combattre des monstres ;
- Utiliser des armes et de la nourriture ;
- Ouvrir certaines portes à l'aide de clés ;
- Interagir avec des personnages secondaires ;
- Gérer les conditions de victoire et de défaite.

## Architecture du projet

Le projet repose sur une architecture orientée objet organisée autour de plusieurs éléments principaux :

- `jeu.AdventureGame` : modèle principal du jeu ;
- `Maison` : contient l'ensemble des salles ;
- `salle.Salle` : contient les objets, monstres, personnages et portes ;
- `salle.Porte` : permet de relier différentes salles ;
- `Personnage` : classe abstraite représentant les personnages du jeu ;
- `Joueur` : personnage contrôlé par le joueur ;
- `Monstre` : ennemi pouvant être combattu ;
- `PersonnageSecondaire` : personnage pouvant être allié ou ennemi ;
- `Sac` : inventaire du joueur ;
- `Objet` : classe abstraite représentant les objets du jeu ;
- `Arme`, `Nourriture`, `Cle` et `Tresor` : différents types d'objets ;
- `combat.StrategieCombat` : interface permettant de définir la stratégie de combat ;
- `combat.CombatTourParTour` : implémentation de la stratégie de combat au tour par tour ;
- `combat.ResultatCombat` : représente le résultat d'un combat ;
- `util.Configuration` : gestion de la configuration du jeu ;
- `EtatJeu` : représente l'état actuel du jeu ;
- `controleur.GameController` : contrôleur du jeu selon l'architecture MVC ;
- `vue.Gameview` et `vue.TextView` : gestion de l'affichage et de l'interface utilisateur.

## Diagramme UML

Le diagramme UML global présente les principales classes, interfaces, relations d'héritage, compositions, agrégations et associations du projet.

📄 [Voir le diagramme UML en PDF](docs/UML_Jeu_Aventure_Tres_Clair.pdf)

📄 [Voir le diagramme UML en PNG](docs/UML_Jeu_Aventure_Tres_Clair.png)

## Structure du projet

```text
POO_projetct/
├── README.md
├── docs/
│   ├── UML_Jeu_Aventure_Tres_Clair.png
│   └── UML_Jeu_Aventure_Tres_Clair.pdf
├── src/
│   ├── Enum
│   │   └── Camp.java
│   ├── Objet
│   │   ├── Objet.java
│   │   ├── Tresor.java
│   │   ├── Nourriture.java
│   │   ├── Cle.java
│   │   └── Arme.java
│   ├── Personnage
│   │   ├── Personnage.java
│   │   ├── Joueur.java
│   │   ├── Monstre.java
│   │   └── PersonnageSecondaire.java
│   └── salle.Salle
│   │   └── Sac.java
│   └── util.Configuration.java
└── ...
```
