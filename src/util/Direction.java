package util;

public enum Direction {
    NORD, SUD, EST, OUEST, HAUT, BAS;

    public Direction oppose() {
        switch (this) {
            case NORD:  return SUD;
            case SUD:   return NORD;
            case EST:   return OUEST;
            case OUEST: return EST;
            case HAUT:  return BAS;
            default:    return HAUT;
        }
    }
}