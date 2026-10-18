package vue;

import combat.ResultatCombat;
import personnage.Joueur;
import salle.Salle;

public interface Gameview{
    public void afficherMessage(String message);
    public void afficherSalle(Salle s, Joueur j);
    public void afficherJoueur(Joueur j);
    public void afficherCombat(ResultatCombat r);
    public String lireCommande();
    public void traiterRecrutement(String s);
}