package util;

/**
 * util.Configuration des paramètres du jeu d'aventure.
 */
public class Configuration {

    static private int pvJoueur;
    static private int pvMonstre;
    static private int capaciteSac;
    static private int nbPersonnageSecondaires;
    static private int degatsSansArme;
    static private double probabiliteTouche;

   
    public Configuration(int pvJoueur, int pvMonstre,
                         int capaciteSac, int nbPersonnageSecondaires,
                         int degatsSansArme, double probabiliteTouche) {

        setPvJoueur(pvJoueur);
        setPvMonstre(pvMonstre);
        setCapaciteSac(capaciteSac);
        setNbPersonnageSecondaires(nbPersonnageSecondaires);
        setDegatsSansArme(degatsSansArme);
        setProbabiliteTouche(probabiliteTouche);
    }

    static public int getPvJoueur() {
        return pvJoueur;
    }

    static public int getPvMonstre() {
        return pvMonstre;
    }

    static public int getCapaciteSac() {
        return capaciteSac;
    }

    static public int getNbPersonnageSecondaires() {
        return nbPersonnageSecondaires;
    }

    static public int getDegatsSansArme() {
        return degatsSansArme;
    }

    static public double getProbabiliteTouche() {
        return probabiliteTouche;
    }

    static public void setPvJoueur(int pvJoueur) {
        if (pvJoueur <= 0) {
            throw new IllegalArgumentException(
                "Les PV du joueur doivent être positifs"
            );
        }
        Configuration.pvJoueur = pvJoueur;
    }

    static public void setPvMonstre(int pvMonstre) {
        if (pvMonstre <= 0) {
            throw new IllegalArgumentException(
                "Les PV du monstre doivent être positifs"
            );
        }
        Configuration.pvMonstre = pvMonstre;
    }

    static public void setCapaciteSac(int capaciteSac) {
        if (capaciteSac <= 0) {
            throw new IllegalArgumentException(
                "La capacité du sac doit être positive"
            );
        }
        Configuration.capaciteSac = capaciteSac;
    }

    static public void setNbPersonnageSecondaires(int nbPersonnageSecondaires) {
        if (nbPersonnageSecondaires < 0) {
            throw new IllegalArgumentException(
                "Le nombre de personnages secondaires ne peut pas être négatif"
            );
        }
        Configuration.nbPersonnageSecondaires = nbPersonnageSecondaires;
    }

    static public void setDegatsSansArme(int degatsSansArme) {
        if (degatsSansArme < 0) {
            throw new IllegalArgumentException(
                "Les dégâts ne peuvent pas être négatifs"
            );
        }
        Configuration.degatsSansArme = degatsSansArme;
    }

    static public void setProbabiliteTouche(double probabiliteTouche) {
        if (!Double.isFinite(probabiliteTouche)
                || probabiliteTouche < 0.0
                || probabiliteTouche > 1.0) {
            throw new IllegalArgumentException(
                "La probabilité doit être entre 0 et 1"
            );
        }
        Configuration.probabiliteTouche = probabiliteTouche;
    }
}