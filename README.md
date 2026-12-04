# Les Aventures d’Atticus — Jeu d’aventure

**TP d’Analyse, Conception et Programmation Orientée Objet — Ensimag 2A (2026)**  
**Rendu final — 5 décembre 2026**

## 1. Présentation du projet

Ce projet est un jeu d’aventure développé en Java, 
reposant sur une architecture MVC (Modèle – Vue – Contrôleur).
Il propose une interface textuelle et une interface graphique 
Java Swing qui partagent le même modèle et le même contrôleur. Le joueur explore une maison composée de plusieurs salles reliées par des portes, dont certaines nécessitent une clé. Au fil de l’exploration, il peut ramasser des objets, équiper des armes, se soigner, combattre des monstres et recruter des personnages secondaires.

**Le but du jeu est de trouver le trésor, rejoindre la sortie et rester en vie.**

Les déplacements s’effectuent case par case. Les interactions avec les objets, les monstres, les portes et les personnages secondaires tiennent compte de leur position dans la salle.

## 2. Prérequis

- **JDK Java 21**, avec `java` et `javac` accessibles dans le terminal ;
- **GNU Make** ;
- un terminal prenant en charge l’affichage des caractères UTF-8 et des emojis.

Les commandes ci-dessous sont à exécuter **depuis la racine du projet**, dans le dossier contenant le `Makefile`.

## 3. Compilation et exécution

Pour compiler le programme :

```bash
make compiler
```

Pour compiler et lancer le jeu :

```bash
make run
```

Pour supprimer les fichiers compilés :

```bash
make clean
```

Pour compiler et lancer le jeu en mode graphique :

```bash
make run-gui
```

Une session graphique est nécessaire pour utiliser cette version.

Les classes compilées sont placées dans le dossier `out/`, créé par le Makefile.

Au démarrage, le jeu affiche les maisons disponibles. Il suffit de saisir le nom de la maison souhaitée, par exemple :

```text
maison facile
```

puis d’appuyer sur **Entrée** pour commencer l’aventure.

## 4. Organisation des fichiers

```text
poo_projetct/
├── Makefile                    # Compilation, lancement et nettoyage
├── README.md                   # Présentation et instructions
├── Docs/                       # Documentation et rapports
│   ├── Rapport_final_POO.pdf    # Rapport final
│   ├── Rapport_intermediaire.pdf
│   ├── Guide_utilisateur.pdf
│   ├── Diagramme_de_classe.jpg
│   ├── 2_c_diagramme_classes.pdf
│   ├── 2_D.pdf
│   └── 2_a_b.pdf
├── src/
│   ├── main.java               # Point d’entrée textuel
│   ├── MainGraphique.java      # Point d’entrée graphique
│   ├── graphique/              # Interface graphique Java Swing
│   ├── chargement/             # Lecture des fichiers de maisons
│   ├── combat/                 # Stratégie et résultats des combats
│   ├── controleur/             # Traitement des commandes du joueur
│   ├── inventaire/             # Gestion du sac
│   ├── jeu/                    # Déroulement et règles de la partie
│   ├── maisons/                # Cartes textuelles des maisons
│   ├── objet/                  # Clés, armes, nourriture et trésor
│   ├── personnage/             # Joueur, monstres et compagnons
│   ├── salle/                  # Maison, salles, portes et positions
│   ├── util/                   # Configuration et types communs
│   └── vue/                    # Interface commune et vue textuelle
```

### Principales classes

| Classe | Rôle |
| --- | --- |
| `Main` (`src/main.java`) | Présente les maisons, charge celle choisie et initialise la partie. |
| `ChargeurMaisonTexte` | Lit et construit une maison à partir de sa description textuelle. |
| `Maison`, `Salle`, `Porte`, `Position` | Représentent les lieux, les passages et les positions. |
| `AdventureGame` | Coordonne les actions du joueur et vérifie les règles et conditions de fin. |
| `GameController` | Interprète les commandes entrées dans le terminal. |
| `Gameview`, `TextView` | Définissent et réalisent l’affichage textuel du jeu. |
| `Personnage`, `Joueur`, `Monstre`, `PersonnageSecondaire` | Représentent les personnages et leur comportement. |
| `Objet`, `Arme`, `Cle`, `Nourriture`, `Tresor` | Représentent les objets utilisables ou récupérables. |
| `Sac` | Gère l’inventaire et sa capacité de stockage. |
| `StrategieCombat`, `CombatTourParTour` | Définissent et implémentent le déroulement des combats. |
| `ResultatCombat`, `EtatCombat` | Représentent les résultats et l’état d’un combat. |
| `Configuration` | Regroupe les paramètres de points de vie, d’inventaire et de combat. |
| `MainGraphique` | Point d’entrée de la version graphique. |
| `GraphicalView` | Implémentation graphique de l’interface Gameview. |
| `AccueilPanel` | Interface de sélection de la maison. |
| `CartePanel` | Affichage graphique de la carte. |
| `Symboles`, `Theme` | Gestion des symboles et de l’apparence graphique. |

## 5. Maisons disponibles

Trois maisons sont proposées dans `src/maisons/` :

- **`maison facile`** : maison à un étage pour découvrir le fonctionnement du jeu ;
- **`maison moyenne`** : maison à plusieurs salles et deux étages ;
- **`maison difficile`** : maison plus grande, avec trois étages.

Les cartes sont stockées dans des fichiers `.txt`. Elles décrivent les murs, les passages, les portes, les objets, les monstres, les personnages secondaires, les escaliers, le trésor et la sortie.

## 6. Commandes du jeu

Les commandes ne distinguent pas les majuscules et les minuscules.

| Commande | Fonction |
| --- | --- |
| `z` / `q` / `s` / `d` | Se déplacer respectivement vers le haut, la gauche, le bas ou la droite. |
| `monter` / `descendre` | Utiliser un escalier pour changer d’étage. |
| `regarder` | Afficher la salle actuelle. |
| `inventaire` | Afficher les objets du sac. |
| `statut` | Afficher l’état du joueur. |
| `ramasser <nom>` | Ramasser un objet accessible. |
| `deposer <nom>` | Déposer un objet du sac. |
| `equiper <nom>` | Équiper une arme présente dans le sac. |
| `consommer <nom>` | Consommer une nourriture du sac pour récupérer des points de vie. |
| `ouvrir <direction>` | Ouvrir une porte voisine (`nord`, `sud`, `est`, `ouest`). |
| `recruter <nom>` | Recruter un personnage secondaire voisin. |
| `attaquer <nom>` | Engager le combat contre un monstre voisin. |
| `attaquer` | Jouer le tour suivant du combat en cours. |
| `fuir <direction>` | Tenter de quitter le combat dans une direction. |
| `quitter` | Arrêter le jeu. |

Exemples :

```text
ramasser clé
ouvrir est
recruter paysan
attaquer gobelin
inventaire
```

Les noms exacts des objets et des personnages dépendent des éléments présents dans la maison sélectionnée.

## 7. Règles principales

**Exploration.** Le joueur se déplace de case en case, sans traverser les murs ni les personnages et monstres qui bloquent son passage. Certaines portes demandent une clé. Les escaliers permettent de passer d’un étage à l’autre.

**Inventaire.** Le joueur commence avec un sac vide. Il peut ramasser des objets à proximité, les transporter jusqu’à la limite de capacité, équiper des armes, consommer de la nourriture et déposer des objets.

**Combat.** Les affrontements utilisent la stratégie `CombatTourParTour`. Le joueur et les autres participants agissent à tour de rôle. Les dégâts et les points de vie déterminent l’issue du combat.

**Personnages secondaires.** Certains personnages peuvent rejoindre le groupe du joueur et l’aider en combat. D’autres sont des traîtres : leur camp se révèle au cours d’un affrontement et ils peuvent attaquer le joueur.

**Fin de partie.** Le joueur gagne lorsqu’il atteint la sortie en vie après avoir obtenu le trésor. Si ses points de vie tombent à zéro, il perd la partie.

## 8. Documentation du projet

Le dossier `Docs/` contient les documents suivants :

- `Guide_utilisateur.pdf` : règles du jeu, symboles et commandes.
- `Rapport_intermediaire.pdf` : présentation de la conception initiale.
- `Rapport_final_POO.pdf` : architecture MVC, diagrammes UML
  et présentation de l’interface graphique.
- `Diagramme_de_classe.jpg` : diagramme de classes en haute résolution.
- `2_c_diagramme_classes.pdf` : diagramme de classes détaillé.
- `2_D.pdf` : diagramme de séquence.
- `2_a_b.pdf` : documentation complémentaire sur l’architecture MVC.

## 9. Interface graphique (partie optionnelle)

Une interface graphique **Java Swing** est disponible en complément de la version terminal. Elle utilise uniquement le JDK 21, sans bibliothèque supplémentaire, et se lance depuis la racine du projet :

```bash
make run-gui
```

Une session de bureau avec un écran est nécessaire. L’écran d’accueil permet de choisir une maison, puis la fenêtre de jeu présente la carte de la salle, le joueur, son inventaire et les interactions disponibles. Les déplacements se font avec les **flèches** ou **ZQSD** ; les boutons permettent d’effectuer les actions du jeu.

- **Souris** : sélectionner un élément pour l’examiner, ou cliquer une case libre voisine pour se déplacer.
- **E** : effectuer l’action proposée sur la sélection ; **Espace** : jouer le prochain tour d’un combat.
- **I** : ouvrir le sac pour équiper une arme, consommer de la nourriture ou déposer un objet.
- **Page précédente / Page suivante** : monter ou descendre lorsqu’on se trouve sur un escalier.
- **Entrée** : saisir une commande libre ; **Échap** : ouvrir le menu ; **F1** ou **?** : afficher l’aide.

Le carnet conserve les événements et les résultats des combats. Les salles découvertes restent consultables pendant l’exploration. Dans une petite fenêtre, les boutons **Personnage** et **Carnet** donnent accès aux panneaux détaillés pour conserver une carte lisible.

Le point d’entrée graphique est `src/MainGraphique.java` et les composants d’affichage se trouvent dans `src/graphique/`. Cette interface réutilise le modèle et le contrôleur existants. La commande `make run` continue de lancer la version terminal.
