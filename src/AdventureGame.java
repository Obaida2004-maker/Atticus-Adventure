public class AdvetureGame{
    private Maison maison;
    private Joueur joueur;
    private Configuration configuration;
    private StrategieCombat strategieCombat;
    private EtatJeu etat;
    public AdvetureGame(Maison maison , Joueur joueur,
       Configuration configuration,StrategieCombat strategieCombat){
        this.maison=maison;
        this.joueur=joueur;
        this.configuration=configuration;
        this.strategieCombat=strategieCombat;
        this.etat=EtatJeu.EN_COURS;
       }
       public void commencer(){
          this.etat = EtatJeu.EN_COURS;
          this.joueur.setSalleActuelle(maison.getSalleDepart());
       }

       public boolean deplacer(Direction d){
        if(this.etat != EtatJeu.EN_COURS) return false;
        boolean success = this.joueur.seDeplacer(d);
        if (success) verifierVictoire();
    
        return success;
       }

       public boolean ramasser(Objet o){return true;}
       public ResultatCombat combattre(Monstre m){}
       public void consommer(Nourriture n){}
       public boolean ouvrirPorte(Direction d){return true;}

       public boolean verifierVictoire() {
            if (etat == EtatJeu.VICTOIRE) return true;

            if (etat == EtatJeu.DEFAITE) return false;

            if (!joueur.estVivant()) {
                etat = EtatJeu.DEFAITE;
                return false;
            }
            if (joueur.possedeTresor() && maison.estSortie(joueur.getSalleActuelle())) {
                etat = EtatJeu.VICTOIRE;
                return true;
            }
            return false;
        }

       public boolean estTermine(){
            return etat == EtatJeu.VICTOIRE || etat == EtatJeu.DEFAITE;
        }
        



}