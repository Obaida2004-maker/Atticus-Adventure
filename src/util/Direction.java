package util;

public enum Direction {
    NORD, SUD, EST, OUEST, HAUT, BAS;

    public Direction oppose() {
        return switch (this) {
            case NORD -> SUD;
            case SUD -> NORD;
            case EST -> OUEST;
            case OUEST -> EST;
            case HAUT -> BAS;
            default -> HAUT;
        };
    }
}