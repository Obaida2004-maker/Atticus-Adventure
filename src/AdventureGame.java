public class AdvetureGame{
    private Maison maison;
    private Joueur joueur;
    private Configuration configuration;
    private StrategieCombat strategieCombat;
    private EtatJeu etat;
    public AdvetureGame(Maison maison , Joueur joueur,
       Configuration configuration,StrategieCombat strategieCombat,
       EtatJeu etat){
        this.maison=maison;
        this.joueur=joueur;
        this.configuration=configuration;
        this.strategieCombat=strategieCombat;
        this.etat=etat;
       }
       public void commencer(){}

       public boolean deplacer(Direction d){return true;}
       public boolean ramasser(Objet o){return true;}
       public ResultatCombat combattre(Monstre m){}
       public void consommer(Nourriture n){}
       public boolean ouvrirPorte(Direction d){return true;}
       public boolean verifieVictoire(Direction d){return true;}
       public boolean estTermine(){return true;}



}