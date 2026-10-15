# Classe `combat.ResultatCombat`

La classe `combat.ResultatCombat` représente le résultat d'un combat.

## Diagramme UML

```text..
┌────────────────────────────────┐
│        combat.ResultatCombat          │
├────────────────────────────────┤
│ - victoire : boolean           │
│ - joueurVivant : boolean       │
│ - ennemisTues : int            │
│ - alliesMorts : int            │
│ - degatsSubis : int            │
├────────────────────────────────┤
│ + estVictoire() : boolean      │
│ + estJoueurVivant() : boolean  │
│ + getEnnemisTues() : int       │
│ + getAlliesMorts() : int       │
│ + getDegatsSubis() : int       │
└────────────────────────────────┘
