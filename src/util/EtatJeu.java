package util;

/**
 * Représente les différentes phases d'une partie du jeu d'aventure.
 *
 * <p>La partie débute en cours. Elle devient gagnée lorsque le joueur
 * vivant possède le trésor et atteint la sortie de la maison ; elle est
 * perdue si le joueur meurt.</p>
 */
public enum EtatJeu {

    EN_COURS,
    VICTOIRE,
    DEFAITE

}