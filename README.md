# Jeu d'Aventure — Projet POO

Projet réalisé dans le cadre du cours de Programmation Orientée Objet.

Le projet consiste à développer un jeu d'aventure dans lequel un joueur
explore une maison composée de plusieurs salles, collecte des objets,
combat des monstres et interagit avec différents personnages.

## Fonctionnalités principales

Le jeu permet notamment de :

- explorer différentes salles ;
- se déplacer entre les salles à travers des portes ;
- ramasser et utiliser différents objets ;
- gérer un inventaire ;
- combattre des monstres ;
- utiliser des armes et de la nourriture ;
- ouvrir certaines portes à l'aide de clés ;
- interagir avec des personnages secondaires ;
- gérer les conditions de victoire et de défaite.

## Architecture du projet

Le projet repose sur une architecture orientée objet organisée autour de plusieurs éléments principaux :

- `AdventureGame` : modèle principal du jeu ;
- `Maison` : contient l'ensemble des salles ;
- `Salle` : contient les objets, monstres, personnages et portes ;
- `Porte` : permet de relier différentes salles ;
- `Personnage` : classe abstraite représentant les personnages du jeu ;
- `Joueur` : personnage contrôlé par le joueur ;
- `Monstre` : ennemi pouvant être combattu ;
- `PersonnageSecondaire` : personnage pouvant être allié ou ennemi ;
- `Sac` : inventaire du joueur ;
- `Objet` : classe abstraite représentant les objets du jeu ;
- `Arme`, `Nourriture`, `Cle` et `Tresor` : différents types d'objets ;
- `StrategieCombat` : interface permettant de définir la stratégie de combat ;
- `GameController` et `GameView` : gestion de l'interface selon une architecture MVC.

## Diagramme UML

Le diagramme UML global présente les principales classes, interfaces,
relations d'héritage, compositions, agrégations et associations du projet.

[![Diagramme UML du projet](docs/UML_Jeu_Aventure_Tres_Clair.png)](docs/UML_Jeu_Aventure_Tres_Clair.pdf)

> Cliquez sur l'image pour ouvrir le diagramme UML complet en PDF.

📄 [Voir le diagramme UML en PDF](docs/UML_Jeu_Aventure_Tres_Clair.pdf)

## Structure du projet

```text
POO_projetct/
├── README.md
├── docs/
│   ├── UML_Jeu_Aventure_Tres_Clair.png
│   └── UML_Jeu_Aventure_Tres_Clair.pdf
├── src/
└── ...