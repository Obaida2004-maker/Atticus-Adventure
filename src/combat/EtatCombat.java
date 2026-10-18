package combat;
/**
 * États possibles d'un affrontement.
 *
 * <p>Un combat peut être encore en cours, se terminer par une victoire
 * ou une défaite, ou être quitté par la fuite.</p>
 */
public enum  EtatCombat {
    EN_COURS,
    VICTOIRE,
    DEFAITE,
    FUIR
}
