/**
 * Configuration des paramètres du jeu d'aventure.
 */
public class Configuration {

    private int pvJoueur;
    private int pvMonstre;
    private int capaciteSac;
    private int nbPersonnageSecondaires;
    private int degatsSansArme;
    private double probabiliteTouche;

   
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

    // GETTERS

    public int getPvJoueur() {
        return this.pvJoueur;
    }

    public int getPvMonstre() {
        return this.pvMonstre;
    }

    public int getCapaciteSac() {
        return this.capaciteSac;
    }

    public int getNbPersonnageSecondaires() {
        return this.nbPersonnageSecondaires;
    }

    public int getDegatsSansArme() {
        return this.degatsSansArme;
    }

    public double getProbabiliteTouche() {
        return this.probabiliteTouche;
    }

    // SETTERS

    public void setPvJoueur(int pvJoueur) {
        if (pvJoueur <= 0) {
            throw new IllegalArgumentException(
                "Les PV du joueur doivent être positifs"
            );
        }
        this.pvJoueur = pvJoueur;
    }

    public void setPvMonstre(int pvMonstre) {
        if (pvMonstre <= 0) {
            throw new IllegalArgumentException(
                "Les PV du monstre doivent être positifs"
            );
        }
        this.pvMonstre = pvMonstre;
    }

    public void setCapaciteSac(int capaciteSac) {
        if (capaciteSac <= 0) {
            throw new IllegalArgumentException(
                "La capacité du sac doit être positive"
            );
        }
        this.capaciteSac = capaciteSac;
    }

    public void setNbPersonnageSecondaires(int nbPersonnageSecondaires) {
        if (nbPersonnageSecondaires < 0) {
            throw new IllegalArgumentException(
                "Le nombre de personnages secondaires ne peut pas être négatif"
            );
        }
        this.nbPersonnageSecondaires = nbPersonnageSecondaires;
    }

    public void setDegatsSansArme(int degatsSansArme) {
        if (degatsSansArme < 0) {
            throw new IllegalArgumentException(
                "Les dégâts ne peuvent pas être négatifs"
            );
        }
        this.degatsSansArme = degatsSansArme;
    }

    public void setProbabiliteTouche(double probabiliteTouche) {
        if (!Double.isFinite(probabiliteTouche)
                || probabiliteTouche < 0.0
                || probabiliteTouche > 1.0) {
            throw new IllegalArgumentException(
                "La probabilité doit être entre 0 et 1"
            );
        }
        this.probabiliteTouche = probabiliteTouche;
    }
}