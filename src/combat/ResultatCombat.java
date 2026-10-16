package combat;

public class ResultatCombat {
    private EtatCombat etatCombat;
    private boolean joueurVivant;
    private int ennemisTues;
    private int alliesMorts;
    private int degatsSubis;

    public ResultatCombat(EtatCombat etatCombat,boolean joueurVivant,int ennemisTues,
        int alliesMorts,int degatsSubis
    ){
        this.etatCombat=etatCombat;
        this.joueurVivant=joueurVivant;
        this.ennemisTues=ennemisTues;
        this.alliesMorts=alliesMorts;
        this.degatsSubis=degatsSubis;

    }

    
    public int  getEnnemisTues(){
        return this.ennemisTues;
    }

    public int  getAlliesMorts(){
        return this.alliesMorts;
    }

    public int  getDegatsSubis(){
        return this.degatsSubis;
    }

    public boolean estVictoire(){
        return this.etatCombat==EtatCombat.VICTOIRE;
    }

    public EtatCombat getEtatCombat(){
        return this.etatCombat;
    }

    public boolean  estJoueurVivant(){
        return this.joueurVivant;
        
    }




}
