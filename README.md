# Jeu d'Aventure — Projet POO

Projet réalisé en Java dans le cadre de TP d'Analyse , Conception et Programmation Orienté Objet (Ensimag 2A,2026)

## 1. Présentation du projet

Ce projet consiste à développer un jeu d'aventure dans lequel un joueur explore une maison composée de plusieurs salles.

Pendant son aventure, le joueur peut :
- Se déplacer dans les salles ;
- Ramasser des objets ;
- Gérer son inventaire ;
- Combattre des monstres ;
- Utiliser des armes et de la nourriture ;
- Ouvrir des portes ;
- Recruter des personnages secondaires.

L'objectif est de trouver le trésor caché et de sortir de la maison en restant en vie.

## 2. Structure du projet

```text
poo_projetct/
├── README.md
├── Docs/
│   ├── UML_Jeu_Aventure_Tres_Clair.pdf
│   ├── UML_Jeu_Aventure_Tres_Clair.png
│   ├── class_pas_clair_ResultatCombat.md
│   └── repartition_des_taches.md
│
├── src/
│   ├── main.java
│   │
│   ├── chargement/
│   │   ├── ChargeurMaison.java
│   │   ├── ChargeurMaisonTexte.java
│   │   └── CarteInvalideException.java
│   │
│   ├── combat/
│   │   ├── StrategieCombat.java
│   │   ├── CombatTourParTour.java
│   │   ├── ResultatCombat.java
│   │   └── EtatCombat.java
│   │
│   ├── controleur/
│   │   └── GameController.java
│   │
│   ├── inventaire/
│   │   └── Sac.java
│   │
│   ├── jeu/
│   │   └── AdventureGame.java
│   │
│   ├── maisons/
│   │   └── maison 1.txt
│   │
│   ├── objet/
│   │   ├── Objet.java
│   │   ├── Arme.java
│   │   ├── Cle.java
│   │   ├── Nourriture.java
│   │   └── Tresor.java
│   │
│   ├── personnage/
│   │   ├── Personnage.java
│   │   ├── Joueur.java
│   │   ├── Monstre.java
│   │   └── PersonnageSecondaire.java
│   │
│   ├── salle/
│   │   ├── Maison.java
│   │   ├── Salle.java
│   │   ├── Porte.java
│   │   ├── Position.java
│   │   ├── ObjetAuSol.java
│   │   └── TypeCase.java
│   │
│   ├── util/
│   │   ├── Configuration.java
│   │   ├── Direction.java
│   │   ├── Camp.java
│   │   └── EtatJeu.java
│   │
│   └── vue/
│       ├── Gameview.java
│       └── TextView.java
│
└── out/
    └── Fichiers .class compilés
```

## 3. Description des dossiers

### src/jeu/
Contient `AdventureGame.java`, qui gère le déroulement général du jeu, les actions du joueur et les conditions de victoire ou de défaite.

### src/salle/
Contient les classes représentant la maison, les salles, les portes, les positions et les différents types de cases.

### src/personnage/
Contient les classes des personnages du jeu :
- Personnage : classe de base ;
- Joueur : personnage principal ;
- Monstre : ennemi ;
- PersonnageSecondaire : compagnon potentiel du joueur.

### src/objet/
Contient les différents objets du jeu : armes, clés, nourriture et trésor.

### src/inventaire/
Contient `Sac.java`, responsable du stockage des objets du joueur.

### src/combat/
Contient la logique des combats :
- StrategieCombat : interface définissant une stratégie de combat ;
- CombatTourParTour : stratégie de combat au tour par tour ;
- ResultatCombat : résultat d'un combat ;
- EtatCombat : état du combat.

### src/chargement/
Contient les classes permettant de charger une maison à partir d'un fichier texte et de vérifier les données de la carte.

### src/maisons/
Contient les fichiers texte décrivant les maisons du jeu.

### src/util/
Contient les paramètres de configuration et les énumérations utilisées dans le projet.

### src/controleur/
Contient `GameController.java`, chargé de recevoir et traiter les commandes du joueur.

### src/vue/
Contient l'interface `Gameview` et son implémentation textuelle `TextView`.

### Docs/
Contient les diagrammes UML et les documents de conception et d'organisation du projet.

### out/
Contient les fichiers Java compilés au format `.class`.

## 4. Architecture du projet

Le projet utilise la programmation orientée objet, avec une séparation progressive selon le modèle MVC :

- Modèle : classes du jeu, des personnages, des salles, des objets et des combats ;
- Vue : affichage textuel avec Gameview et TextView ;
- Contrôleur : traitement des commandes avec GameController.

Cette architecture est encore en cours d'intégration.

## 5. Commandes du jeu

Le contrôleur prévoit les commandes suivantes :

| Commande | Description |
| --- | --- |
| nord | Se déplacer vers le nord |
| sud | Se déplacer vers le sud |
| est | Se déplacer vers l'est |
| ouest | Se déplacer vers l'ouest |
| regarder | Afficher la salle |
| statut | Afficher les informations du joueur |
| inventaire | Afficher les objets du sac |
| ramasser &lt;nom&gt; | Ramasser un objet |
| attaquer &lt;nom&gt; | Attaquer un monstre |
| recruter &lt;nom&gt; | Recruter un personnage |

Le fonctionnement complet de ces commandes nécessite encore des corrections.

## 6. Compilation et exécution

Prérequis : un JDK Java.

Depuis la racine du projet, sous Linux ou WSL :

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out Main
```

## 7. Documentation

- [Diagramme UML PDF](Docs/UML_Jeu_Aventure_Tres_Clair.pdf)
- [Diagramme UML PNG](Docs/UML_Jeu_Aventure_Tres_Clair.png)
- [Répartition des tâches](Docs/repartition_des_taches.md)
- [Notes ResultatCombat](Docs/class_pas_clair_ResultatCombat.md)

