package combat;

public class ResultatCombat {
    private boolean victoire;
    private boolean joueurVivant;
    private int ennemisTues;
    private int alliesMorts;
    private int degatsSubis;

    public ResultatCombat(boolean victoire,boolean joueurVivant,int ennemisTues,
        int alliesMorts,int degatsSubis
    ){
        this.victoire=victoire;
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
        return this.victoire;
    }

    public boolean  estJoueurVivant(){
        return this.joueurVivant;
        
    }




}
