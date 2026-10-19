package combat;

import java.util.ArrayList;
import java.util.List;
import personnage.Joueur;
import personnage.Monstre;
import personnage.Personnage;
import personnage.PersonnageSecondaire;

/**
 * CombatTourParTour
 * <p>
 * Stratégie qui developpe un conflit par des coups alternés 
 * 
 * <p>Chaque appel à {@link #combattre(Joueur, Monstre, List)} exécute
 * un tour : le joueur attaque,ensuite les alliées , puis les 
 * traitres et enfin le monstre s'il est encore vivant.
 * Les personnages seondaires révèlent leur camp au premier tour ou 
 * ils sont encore vivants et non révélés.<p>
 * 
 * <p>La methode retourne un bilan du tour. Plusieurs appels peuvent 
 * être nécessaire pour atteindre une victoir ou une défaite.<p>
 */

public class CombatTourParTour implements StrategieCombat {

    private EtatCombat etatCombat;

    /**
     * Compte les ennemies vivants (le monstre et les traitres)
     * 
     * @param m monstre du combat 
     * @param groupe personnage secondaires du joueur 
     * @return nbr d'ennemies vivants 
     */

    private int compter_Enemies_vivant(Monstre m, List<PersonnageSecondaire> groupe){
        int nbr_total=0;
        if(m.estVivant()){
            nbr_total++;
        }

        for(PersonnageSecondaire elem : groupe){
            if(elem.estVivant() && !elem.estAllie()){
                nbr_total++;
            }
        }

        return nbr_total;

    }

    /**
     * Compte les personnages secondaires alliés encore vivants.
     * Le joueur principal n'est pas compté
     * 
     * @param groupe personnages secondaires
     * @return nombre de compagnons alliés vivants 
     */
    private int compter_Alliees_vivant(List<PersonnageSecondaire> groupe){
        int nbr_total=0;
        for(PersonnageSecondaire elem : groupe){
            if(elem.estVivant() && elem.estAllie()){
                nbr_total++;
            }
        }

        return nbr_total;

    }


    /**
     * Sélectionne un adversaire vivant à attaquer .
     * Le monstre est prioritaire, puis le premier traitre vivant du grp.
     * 
     * @param m monstre principal
     * @param groupe personnages secondaires
     * @return adversaire sélectionné, ou {@code null} s'il n'en reste aucun 
     */
    private Personnage choisirEnemies(Monstre m
        , List<PersonnageSecondaire> groupe){
            if(m.estVivant()){
            return m;
        }

        for(PersonnageSecondaire elem : groupe){
            if(elem.estVivant() && !elem.estAllie()){
                return elem;
            }
        }

        return null;

        }

    
    /**
     * Exécute un seul tour d'affrontement et en calcule le bilan.
     *
     * <p>Le joueur et ses alliés vivants attaquent des ennemis vivants.
     * Les traîtres vivants attaquent le joueur. Si le monstre survit, il
     * choisit une cible parmi le joueur et les alliés encore vivants.
     * À la fin du tour, le combat est en victoire si aucun ennemi ne reste,
     * en défaite si le joueur est mort, sinon il reste en cours.</p>
     *
     * <p>Les compteurs du résultat représentent uniquement les évolutions
     * observées pendant ce tour, et non le cumul de tout le combat.</p>
     *
     * @param j joueur principal participant au combat
     * @param m monstre principal affronté
     * @param groupe personnages secondaires, alliés ou traîtres
     * @return bilan du tour effectué
     * @throws IllegalStateException si le joueur était déjà mort ou si
     *         aucun ennemi n'était vivant au début du tour
     */
     
    
    @Override
    public ResultatCombat combattre(Joueur j, Monstre m, List<PersonnageSecondaire> groupe) {

        int degatsSubis = 0;

        for (PersonnageSecondaire elem : groupe) {
            if (elem.estVivant() && !elem.estRevele()) {
                elem.revelerCamp();
            }
        }

        List<PersonnageSecondaire> alliesVivantsAvant = new ArrayList<>();

        for (PersonnageSecondaire elem : groupe) {
            if (elem.estAllie() && elem.estVivant()) {
                alliesVivantsAvant.add(elem);
            }
        }

        boolean monstreVivantAvant = m.estVivant();

        int nbr_ennemies_avant = compter_Enemies_vivant(m, groupe);

        if (j.estVivant() && nbr_ennemies_avant > 0) {

            Personnage qui_attaquer = choisirEnemies(m, groupe);

            // le joueur attque
            if (qui_attaquer != null) {
                j.attaquer(qui_attaquer);
            }

            // les allier attaque
            for (PersonnageSecondaire elem : groupe) {
                if (elem.estVivant() && elem.estAllie()) {

                    qui_attaquer = choisirEnemies(m, groupe);

                    if (qui_attaquer != null) {
                        elem.attaquer(qui_attaquer);
                    }
                }
            }

            // Les traîtres attaquent le joueur
            for (PersonnageSecondaire elem : groupe) {
                if (elem.estVivant()
                        && !elem.estAllie()
                        && j.estVivant()) {

                    int pvAvant = j.getPointsVie();

                    elem.attaquer(j);

                    degatsSubis += Math.max(
                        0, pvAvant - j.getPointsVie()
                    );
                }
            }

            if (m.estVivant() && j.estVivant()) {

                List<Personnage> alliees_vivant = new ArrayList<>();

                alliees_vivant.add(j);

                for (PersonnageSecondaire elem : groupe) {
                    if (elem.estAllie() && elem.estVivant()) {
                        alliees_vivant.add(elem);
                    }
                }

                Personnage p = m.choisirCible(alliees_vivant);

                if (p != null) {
                    int pvAvant = j.getPointsVie();

                    m.attaquer(p);

                    if (p == j) {
                        degatsSubis += Math.max(
                            0, pvAvant - j.getPointsVie()
                        );
                    }
                }
            }

        } else {
            throw new IllegalStateException(
                "Combat impossible : joueur mort ou aucun ennemi vivant."
            );
        }

        boolean joueurVivant = j.estVivant();

        if (!joueurVivant) {
            this.etatCombat = EtatCombat.DEFAITE;
        } else {
            if (compter_Enemies_vivant(m, groupe) == 0) {
                this.etatCombat = EtatCombat.VICTOIRE;
            } else {
                this.etatCombat = EtatCombat.EN_COURS;
            }
        }

        boolean ennemiTue = monstreVivantAvant && !m.estVivant();

        List<PersonnageSecondaire> alliesMorts = new ArrayList<>();

        for (PersonnageSecondaire elem : alliesVivantsAvant) {
            if (!elem.estVivant()) {
                alliesMorts.add(elem);
            }
        }

        return new ResultatCombat(
            this.etatCombat,
            joueurVivant,
            ennemiTue,
            alliesMorts,
            degatsSubis
        );
    }

}
