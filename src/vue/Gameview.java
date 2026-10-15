package vue;

import combat.ResultatCombat;
import salle.Salle;

interface Gameview{
    public void afficherMessage(String message);
    public void afficherSalle(Salle s);
    public void afficherJoueur(Joueur j);
    public void afficherCombat(ResultatCombat r);
    public String lireCommande();
}