package combat;

import java.util.List;

public interface StrategieCombat {
    public  ResultatCombat combattre(Joueur j, Monstre m
        , List<PersonnageSecondaire> groupe);
}
