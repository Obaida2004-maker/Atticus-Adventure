package chargement;

import salle.Maison;

public interface ChargeurMaison {
    Maison charger(String chemin) throws CarteInvalideException;
}