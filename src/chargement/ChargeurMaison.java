package chargement;

import salle.Maison;
   
/**
 * Interface d'un chargeur capable de construire une {@code Maison} depuis un fichier.
 */

public interface ChargeurMaison {
    /*Construit une maison à partir d'un fichier de carte.*/
    Maison charger(String chemin) throws CarteInvalideException;
}