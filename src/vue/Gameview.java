package vue;

import combat.ResultatCombat;
import personnage.Joueur;
import salle.*;

public interface Gameview{
    void afficherMessage(String message);
    void afficherSalle(Salle s, Joueur j);
    void afficherSac(Joueur j);
    void afficherJoueur(Joueur j);
    void afficherCombat(ResultatCombat r);
    String lireCommande();
    void setMaison(Maison maison);
    void afficherCarte(Salle s, Joueur j);
}