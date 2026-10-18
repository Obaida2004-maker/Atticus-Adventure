package combat;

import java.util.List;
import personnage.Joueur;
import personnage.Monstre;
import personnage.PersonnageSecondaire;
/** interface qui définit la méthode de combat entre le joueur, les alliés et les ennemis.*/
public interface StrategieCombat {
    public  ResultatCombat combattre(Joueur j, Monstre m
        , List<PersonnageSecondaire> groupe);
}
