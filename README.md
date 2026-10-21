# Jeu d'aventure — Projet POO

**TP d'Analyse, Conception et Programmation Orientée Objet — Ensimag 2A (2026)**  
**Rendu intermédiaire — 23 octobre 2026**

## 1. Présentation

Ce projet Java propose un jeu d'aventure en mode texte. Le joueur explore une maison composée de salles reliées par des portes, dont certaines sont verrouillées. Il peut trouver des objets (clés, armes, nourriture et trésor), gérer un sac à capacité limitée, affronter des monstres et recruter des personnages secondaires. Certains compagnons peuvent se révéler hostiles durant les combats.

**Objectif :** récupérer le trésor, atteindre la sortie et rester en vie.

Le projet comporte plusieurs maisons sélectionnables au démarrage et une stratégie de combat au tour par tour. Le code est organisé en classes et packages Java. Une séparation entre modèle, vue textuelle et contrôleur existe déjà dans l'archive, même si l'étude formelle de l'architecture MVC concerne le rendu final.

## 2. Contenu de l'archive

```text
poo_projetct/
├── README.md                       # Présentation et organisation du projet
├── Makefile                        # Cibles compiler, run et clean (voir limites)
├── .gitignore                      # Exclusions Git
├── Docs/
│   ├── UML_Jeu_Aventure_Tres_Clair.pdf
│   ├── UML_Jeu_Aventure_Tres_Clair.png
│   ├── class_pas_clair_ResultatCombat.md
│   └── repartition_des_taches.md
├── src/
│   ├── main.java                   # Point d'entrée : classe Main
│   ├── chargement/                 # Lecture et validation des cartes texte
│   ├── combat/                     # Stratégie et résultats des combats
│   ├── controleur/                 # Interprétation des commandes
│   ├── inventaire/                 # Sac du joueur
│   ├── jeu/                        # Déroulement et état de la partie
│   ├── maisons/                    # Cinq cartes au format texte
│   ├── objet/                      # Objets, armes, clés, nourriture, trésor
│   ├── personnage/                 # Joueur, monstres et compagnons
│   ├── salle/                      # Maison, salles, portes et positions
│   ├── util/                       # Configuration, directions et états
│   ├── vue/                        # Interface et affichage textuels
│   └── [anciens fichiers .java]    # Copies/fichiers de travail à retirer
└── out/                            # Fichiers .class générés, non nécessaires à la livraison
```

### Principaux packages et fichiers

| Emplacement | Rôle |
| --- | --- |
| `src/main.java` (`Main`) | Détecte les fichiers de maisons, demande un choix, initialise le joueur et lance le contrôleur. |
| `src/chargement/ChargeurMaison.java`, `ChargeurMaisonTexte.java`, `CarteInvalideException.java` | Chargement des cartes et signalement de données invalides. |
| `src/jeu/AdventureGame.java` | Opérations du jeu : mouvement, ramassage, combat, recrutement, consommation, portes, fuite et vérification de la fin. |
| `src/controleur/GameController.java` | Lecture et traitement des commandes saisies. |
| `src/vue/Gameview.java`, `TextView.java` | Contrat d'affichage et interface textuelle. |
| `src/salle/Maison.java`, `Salle.java`, `Porte.java`, `Position.java`, `ObjetAuSol.java`, `TypeCase.java` | Représentation de l'environnement de jeu. |
| `src/personnage/Personnage.java`, `Joueur.java`, `Monstre.java`, `PersonnageSecondaire.java` | Entités vivantes ; `TypeMonstre` et `TypePersonnageSecondaire` décrivent leurs catégories. |
| `src/objet/Objet.java`, `Arme.java`, `Cle.java`, `Nourriture.java`, `Tresor.java` | Hiérarchie d'objets ; `TypeArme` et `TypeNourriture` décrivent leurs types. |
| `src/inventaire/Sac.java` | Gestion des objets transportés. |
| `src/combat/StrategieCombat.java`, `CombatTourParTour.java`, `ResultatCombat.java`, `EtatCombat.java` | Interface de stratégie, résolution et état d'un affrontement. |
| `src/util/Configuration.java`, `Direction.java`, `Camp.java`, `EtatJeu.java`, `EtatVue.java` | Paramètres et types partagés. |
| `Docs/` | Diagrammes UML et notes de conception et d'organisation. |

**Attention :** l'archive examinée contient aussi directement dans `src/` des fichiers tels que `AdventureGame.java`, `AdvetureGame.java`, `GameController.java`, `CombatTourParTour.java`, `Configuration.java`, `MainSansIA.java`, etc., en plus des versions organisées en packages. Plusieurs de ces fichiers sont des doublons ou des brouillons ; ils ne font pas partie de la compilation fonctionnelle testée.

## 3. Maisons disponibles

Au démarrage, le programme parcourt `src/maisons/` et affiche les noms des fichiers `.txt` disponibles, sans l'extension. L'archive contient :

- `maison 1.txt`
- `maison 2.txt`
- `maison facile.txt`
- `maison moyenne.txt`
- `maison difficile.txt`

Il faut saisir exactement le nom affiché pour choisir la maison. Les fichiers décrivent la carte par des cases et des indications telles que `MUR`, `TERRAIN_LIBRE`, `PORTE`, `REVEIL`, `SORTIE`, `TRESOR`, `CLE`, `ESCALIER`, `FOOD:...`, `ARME:...` et `MONSTRE:...`. Certaines cartes comportent plusieurs étages.

## 4. Compilation et lancement

### Prérequis

- Un JDK Java et les commandes `javac` et `java` disponibles dans le terminal.
- Un environnement Linux ou WSL pour les commandes ci-dessous.
- Exécuter les commandes **à la racine du projet** afin de retrouver `src/maisons/`.

### Compilation de la version principale vérifiée

Dans l'état actuel de l'archive, `make compiler` **ne fonctionne pas** : il tente de compiler tous les fichiers `.java` de `src/`, y compris les anciens fichiers incomplets. La commande suivante compile la version organisée en packages, testée avec OpenJDK 21 :

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/main.java $(find src/chargement src/combat src/controleur src/inventaire src/jeu src/objet src/personnage src/salle src/util src/vue -name '*.java')
java -cp out Main
```

Le `Makefile` fourni possède les cibles `compiler`, `run` et `clean`, mais doit être corrigé avant le rendu. Une fois réparé, les commandes attendues seront :

```bash
make compiler
make run
make clean
```

### Exemple de démarrage

```text
maison facile
maison difficile
maison moyenne
maison 1
maison 2

Entrer le nom de la maison choisie :
maison facile
Bienvenue dans notre jeu d'aventure !
```

L'ordre d'affichage des maisons peut varier.

## 5. Commandes du jeu

Les commandes sont saisies en minuscules ou majuscules ; elles sont interprétées sans distinction de casse pour le nom de la commande. Certaines actions exigent que le joueur soit à proximité de la cible.

| Commande | Action |
| --- | --- |
| `z` | Se déplacer vers le nord. |
| `s` | Se déplacer vers le sud. |
| `q` | Se déplacer vers l'ouest. |
| `d` | Se déplacer vers l'est. |
| `regarder` | Afficher le contenu de la salle. |
| `statut` | Afficher les informations du joueur. |
| `inventaire` | Consulter le sac. |
| `ramasser <nom_objet>` | Ramasser un objet proche. |
| `deposer <nom_objet>` | Déposer un objet du sac. |
| `equiper <nom_arme>` | Équiper une arme du sac. |
| `consommer <nom_nourriture>` | Consommer de la nourriture. |
| `attaquer <nom_monstre>` | Commencer un combat contre un monstre. |
| `attaquer` | Poursuivre le combat déjà engagé. |
| `fuir <direction>` | Tenter de fuir, avec `NORD`, `SUD`, `EST` ou `OUEST`. |
| `ouvrir <direction>` | Tenter d'ouvrir/déverrouiller une porte dans la direction indiquée. |
| `recruter <nom_personnage>` | Recruter un personnage secondaire proche. |
| `quitter` | Terminer immédiatement le programme. |

**Remarque :** pour se déplacer, utiliser `z`, `q`, `s`, `d` ; pour `ouvrir` et `fuir`, écrire le nom complet de la direction (ex. `ouvrir est`). Les comportements de toutes les commandes n'ont pas fait l'objet de tests automatisés exhaustifs.

## 6. Fonctionnement général

- **Exploration :** le joueur se déplace dans les salles et passe par des portes selon leur état et la carte.
- **Inventaire :** les objets trouvés peuvent être ramassés, transportés, équipés, consommés ou déposés, selon leur nature ; la capacité du sac est limitée.
- **Combat :** une stratégie `CombatTourParTour` implémente `StrategieCombat`. Le combat se poursuit par tours et produit un `ResultatCombat` associé à un `EtatCombat`.
- **Compagnons :** le joueur peut recruter des personnages secondaires proches ; leur comportement au combat peut dépendre de leur camp.
- **Fin de partie :** la victoire exige la possession du trésor, l'arrivée à la sortie et la survie du joueur. La mort du joueur entraîne une défaite.
- **Configuration :** `Configuration` regroupe des paramètres de jeu. Dans `Main`, une configuration est construite par des valeurs codées en dur.

## 7. État actuel et limites connues

Cette section décrit l'état de l'archive vérifiée, sans supposer que chaque scénario de jeu est entièrement validé.

- **Compilation :** la compilation ciblée de `main.java` et des packages réussit avec OpenJDK 21, mais la compilation de tous les `.java` par le `Makefile` échoue à cause des anciens fichiers présents à la racine de `src/`.
- **Exécution :** le lancement, la sélection de `maison facile`, l'affichage de la salle et la consultation de l'inventaire ont été vérifiés par un essai manuel.
- **Tests :** aucun jeu de tests automatisés n'a été identifié dans l'archive inspectée. Les combats, les portes, les compagnons et les différentes conditions de fin restent à valider par des scénarios de test complets.
- **Interface :** le jeu est utilisable en mode texte. Aucune interface graphique de jeu n'a été identifiée dans la version principale.
- **Documentation :** les diagrammes UML et notes existants ne remplacent ni le rapport de conception ni la documentation utilisateur séparée exigés par le sujet.

## 8. Documents fournis et livrables du rendu intermédiaire

Le dossier `Docs/` contient :

- [Diagramme UML (PDF)](Docs/UML_Jeu_Aventure_Tres_Clair.pdf)
- [Diagramme UML (PNG)](Docs/UML_Jeu_Aventure_Tres_Clair.png)
- [Répartition des tâches](Docs/repartition_des_taches.md)
- [Notes sur `ResultatCombat`](Docs/class_pas_clair_ResultatCombat.md)

D'après le sujet du TP, l'archive **`.tar.gz` du rendu intermédiaire** doit contenir :

1. le code source ;
2. un **rapport PDF de quatre pages maximum** (conception, stratégie de combat, limites, tests et résultats) ;
3. une **documentation utilisateur de trois pages maximum** ;
4. un **Makefile fonctionnel** précisant compilation, lancement et commandes ;
5. un **README** présentant les dossiers et principaux fichiers.

Avant dépôt, il reste notamment à corriger le `Makefile`, vérifier les fonctionnalités avec des scénarios complets, ajouter les deux PDF obligatoires s'ils ne sont pas disponibles ailleurs et préparer une archive `tar.gz` nettoyée des brouillons, fichiers compilés et métadonnées Git inutiles.

**Source des exigences :** sujet officiel *Jeu d'Aventure*, Ensimag 2A, section 4.1 « Rendu Intermédiaire » et section 5.1 « Rendu Intermédiaire ».
