package chargement;

/**
 * Exception signalant qu'un fichier de carte est illisible ou invalide
 * (dimensions incorrectes, type de case inconnu, départ ou sortie manquant, etc.).
 */

public class CarteInvalideException extends Exception {
    /** Crée l'exception avec un message décrivant le problème de la carte. */
    public CarteInvalideException(String message) {
        super(message);
    }

    /** Crée l'exception avec un message et l'erreur d'origine. */
    public CarteInvalideException(String message, Throwable cause) {
        super(message, cause);
    }
}