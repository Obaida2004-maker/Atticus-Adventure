package combat;

import personnage.PersonnageSecondaire;

import java.util.List;

/**
 * Bilan d'une étape de combat.
 *
 * <p>Contient l'état de l'affrontement, la survie du joueur et les nombres
 * d'ennemis tués, d'alliés morts et de points de vie perdus par le joueur
 * pendant cette étape. Ces informations sont produites par la stratégie
 * de combat puis consultées par le jeu et la vue.</p>
 */
public class ResultatCombat {
    private EtatCombat etatCombat;
    private boolean joueurVivant;
    //On combat qu'un seul ennemi, c'est donc un boolean et pas un int
    private boolean ennemiTue;

    //il me faut la liste exacte des allies morts à cette phase
    private List<PersonnageSecondaire> alliesMorts;
    private int degatsSubis;

      /**
     * Construit le bilan d'une étape de combat.
     *
     * @param etatCombat état atteint par le combat après cette étape
     * @param joueurVivant indique si le joueur est encore vivant
     * @param ennemiTue si l'ennemi a été tuer pendant cette étape
     * @param alliesMorts nombre d'alliés morts pendant cette étape
     * @param degatsSubis dégâts subis par le joueur pendant cette étape
     */
    public ResultatCombat(EtatCombat etatCombat,boolean joueurVivant,boolean ennemiTue,
        List<PersonnageSecondaire> alliesMorts,int degatsSubis
    ){
        this.etatCombat=etatCombat;
        this.joueurVivant=joueurVivant;
        this.ennemiTue =ennemiTue;
        this.alliesMorts=alliesMorts;
        this.degatsSubis=degatsSubis;

    }

    /**@return le nombre d'ennemis tués pendant cette étape */
    public boolean getEnnemiTue(){
        return this.ennemiTue;
    }
     /** @return le nombre d'alliés morts pendant cette étape */
    public List<PersonnageSecondaire> getAlliesMorts(){
        return this.alliesMorts;
    }
    /** @return les dégâts subis par le joueur pendant cette étape */
    public int  getDegatsSubis(){
        return this.degatsSubis;
    }
    /** @return {@code true} si le combat est déclaré gagné */
    public boolean estVictoire(){
        return this.etatCombat==EtatCombat.VICTOIRE;
    }
    /** @return l'état du combat après cette étape */
    public EtatCombat getEtatCombat(){
        return this.etatCombat;
    }

    /** @return {@code true} si le joueur est vivant à l'issue de l'étape */
    public boolean  estJoueurVivant(){
        return this.joueurVivant;
        
    }




}
