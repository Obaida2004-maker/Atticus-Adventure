package chargement;

public class CarteInvalideException extends Exception {
    public CarteInvalideException(String message) {
        super(message);
    }

    public CarteInvalideException(String message, Throwable cause) {
        super(message, cause);
    }
}