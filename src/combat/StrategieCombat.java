package combat;

import personnage.Joueur;
import personnage.Monstre;
import personnage.PersonnageSecondaire;

import java.util.List;

public interface StrategieCombat {
    public  ResultatCombat combattre(Joueur j, Monstre m
        , List<PersonnageSecondaire> groupe);
}
