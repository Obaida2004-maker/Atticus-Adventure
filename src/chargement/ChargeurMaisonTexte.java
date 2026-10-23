package chargement;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import objet.*;
import personnage.*;
import salle.*;
import util.*;

/**
 * Chargeur qui construit une Maison à partir d'un fichier texte.
 *
 * Le fichier décrit un ou plusieurs étages : une ligne de dimensions (hauteur
 * largeur), puis un type de case par cellule (MUR, PORTE, FOOD, CLE, ARME, TRESOR,
 * MONSTRE, PERSONNAGE, REVEIL, SORTIE, ESCALIER, TERRAIN_LIBRE). Les cases contiguës
 * forment des salles, les cases PORTE et ESCALIER les relient, et les portes sont
 * verrouillées avec les clés trouvées dans les salles déjà atteintes.
 */
public class ChargeurMaisonTexte implements ChargeurMaison {
    private static final boolean VERROUILLER_PORTES_AVEC_CLES = true;
    private static final int SOIN_NOURRITURE = 10;
    private static final int DEGATS_ARME = 5;
    private static final int AGRESSIVITE_MONSTRE = 1;
    private static final Set<String> TYPES_CONNUS = new HashSet<>(Arrays.asList(
            "TERRAIN_LIBRE", "MUR", "PORTE", "FOOD", "CLE", "ARME", "TRESOR",
            "MONSTRE", "REVEIL", "SORTIE", "ESCALIER","PERSONNAGE"));
    /** Cases qui s'écrivent NOM:SOUS_TYPE (ex : FOOD:POMME, ARME:EPEE, MONSTRE:DRAGON). */
    private static final Set<String> TYPES_AVEC_SOUS_TYPE = new HashSet<>(Arrays.asList(
            "FOOD", "ARME", "MONSTRE","PERSONNAGE"));
    private String chemin;
    private List<Etage> etages;
    private Maison maison;
    private Map<Salle, int[]> origine;
    private Map<Salle, List<String>> clesParSalle;

    /** Crée un chargeur pour le fichier de carte indiqué.*/
    public ChargeurMaisonTexte(String chemin) {
        this.chemin = chemin;
        this.etages = new ArrayList<>();
        this.maison = null;
        this.origine = new HashMap<>();
        this.clesParSalle = new HashMap<>();
    }

    /* Crée un chargeur sans chemin */
    public ChargeurMaisonTexte() {
        this(null);
    }

    /* Lit le fichier, vérifie que chaque étage est complet, puis crée les salles
     * (avec leur contenu) et les portes de la maison. */
    public Maison charger(String chemin) throws CarteInvalideException {
        if (chemin == null) {
            throw new CarteInvalideException("Aucun fichier de carte indiqué.");
        }
        this.chemin = chemin;
        reinitialiser();

        for (String ligne : lireFichier()) {
            analyserCase(ligne);
        }

        if (etages.isEmpty()) {
            throw new CarteInvalideException("Dimensions de la carte manquantes (ex : 8 8 10000).");
        }
        for (int e = 0; e < etages.size(); e++) {
            Etage etage = etages.get(e);
            if (!etage.complet()) {
                throw new CarteInvalideException("La carte" + nomEtage(e) + " contient " + etage.cases.size()
                        + " cases au lieu de " + etage.attendues() + " (" + etage.nbLignes + " x "
                        + etage.nbColonnes + ").");
            }
        }

        maison = new Maison(nomDepuisChemin());
        creerSalles();
        creerPortes();
        return maison;
    }
   

    /* Vide l'état interne pour pouvoir charger une nouvelle carte.*/
    private void reinitialiser() {
        etages.clear();
        maison = null;
        origine.clear();
        clesParSalle.clear();
    }

    /* Lit toutes les lignes du fichier en UTF-8 (en ISO-8859-1 si l'encodage est invalide). */
    private List<String> lireFichier() throws CarteInvalideException {
        try {
            try {
                return Files.readAllLines(Paths.get(chemin), StandardCharsets.UTF_8);
            } catch (MalformedInputException e) {
                // fichier enregistré en Latin-1 (accents de CLÉ)
                return Files.readAllLines(Paths.get(chemin), StandardCharsets.ISO_8859_1);
            }
        } catch (IOException e) {
            throw new CarteInvalideException("Impossible de lire le fichier : " + chemin, e);
        }
    }

    /**
     * Analyse une ligne du fichier après suppression du BOM, des commentaires
     * et des espaces. Elle contient soit les dimensions d'une nouvelle carte (étage),
     * soit des types de cases qui sont ajoutés à l'étage en cours de lecture. */
    private void analyserCase(String ligne) throws CarteInvalideException {
        String l = ligne.replace("﻿", "");
        int commentaire = l.indexOf('#');
        if (commentaire >= 0) {
            l = l.substring(0, commentaire);
        }
        l = l.trim();
        if (l.isEmpty()) {
            return;
        }

        String[] mots = l.split("\\s+");
        Etage courant = etages.isEmpty() ? null : etages.getLast();

        if (courant == null || courant.complet()) {
            String aide = (courant == null) ? "" : " (ou trop de cases dans la carte précédente)";
            if (mots.length < 2 || mots.length > 3) {
                throw new CarteInvalideException("Dimensions invalides" + aide + " : " + l);
            }
            int h;
            int w;
            try {
                h = Integer.parseInt(mots[0]);
                w = Integer.parseInt(mots[1]);
                if (mots.length == 3) {
                    Integer.parseInt(mots[2]);
                }
            } catch (NumberFormatException e) {
                throw new CarteInvalideException("Dimensions invalides" + aide + " : " + l);
            }
            if (h <= 0 || w <= 0) {
                throw new CarteInvalideException("Dimensions invalides" + aide + " : " + l);
            }
            etages.add(new Etage(h, w));
            return;
        }

        for (String mot : mots) {
            if (courant.complet()) {
                throw new CarteInvalideException("Trop de cases pour la carte" + nomEtage(etages.size() - 1)
                        + " (" + courant.nbLignes + " x " + courant.nbColonnes + ") : " + l);
            }
            courant.cases.add(normaliser(mot));
        }
    }

    /**
     * Crée les salles de la maison : vérifie les types de cases, regroupe les cases
     * contiguës (ni mur ni porte) en salles, puis place le contenu de chaque case. */
    private void creerSalles() throws CarteInvalideException {
        for (int e = 0; e < etages.size(); e++) {
            Etage etage = etages.get(e);
            for (int r = 0; r < etage.nbLignes; r++) {
                for (int c = 0; c < etage.nbColonnes; c++) {
                    String type = etage.type(r, c);
                    if (!TYPES_CONNUS.contains(base(type))) {
                        throw new CarteInvalideException("Type de case inconnu \"" + type + "\" ("
                                + position(e, r, c) + ").");
                    }
                    if (sousType(type) != null && !TYPES_AVEC_SOUS_TYPE.contains(base(type))) {
                        throw new CarteInvalideException("La case " + base(type) + " n'accepte pas de sous-type (\""
                                + type + "\", " + position(e, r, c) + ").");
                    }
                }
            }
        }

        int numero = 0;
        for (int e = 0; e < etages.size(); e++) {
            Etage etage = etages.get(e);
            etage.salleDeCase = new Salle[etage.nbLignes][etage.nbColonnes];
            boolean[][] vu = new boolean[etage.nbLignes][etage.nbColonnes];
            for (int r = 0; r < etage.nbLignes; r++) {
                for (int c = 0; c < etage.nbColonnes; c++) {
                    if (!vu[r][c] && estEspace(etage.type(r, c))) {
                        numero++;
                        creerUneSalle(e, r, c, numero, vu);
                    }
                }
            }
        }

        for (int e = 0; e < etages.size(); e++) {
            Etage etage = etages.get(e);
            for (int r = 0; r < etage.nbLignes; r++) {
                for (int c = 0; c < etage.nbColonnes; c++) {
                    if (etage.salleDeCase[r][c] != null) {
                        placerContenu(e, r, c);
                    }
                }
            }
        }

        if (maison.getSalleDepart() == null) {
            throw new CarteInvalideException("Aucune case REVEIL (départ du joueur) dans la carte.");
        }
        if (maison.getSalleSortie() == null) {
            throw new CarteInvalideException("Aucune case SORTIE dans la carte.");
        }
    }

    /**
     * Crée une salle à partir de la zone de cases contiguës contenant la case (r0, c0),
     * par parcours en profondeur. La salle a la taille du rectangle englobant la zone ;
     * les cases hors de la zone sont des murs.
     */
    private void creerUneSalle(int e, int r0, int c0, int numero, boolean[][] vu) {
        Etage etage = etages.get(e);
        int[][] voisins = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        List<int[]> zone = new ArrayList<>();
        Deque<int[]> pile = new ArrayDeque<>();
        vu[r0][c0] = true;
        pile.push(new int[] {r0, c0});

        int minR = r0, maxR = r0, minC = c0, maxC = c0;
        while (!pile.isEmpty()) {
            int[] p = pile.pop();
            zone.add(p);
            minR = Math.min(minR, p[0]);
            maxR = Math.max(maxR, p[0]);
            minC = Math.min(minC, p[1]);
            maxC = Math.max(maxC, p[1]);
            for (int[] v : voisins) {
                int r = p[0] + v[0];
                int c = p[1] + v[1];
                if (etage.dans(r, c) && !vu[r][c] && estEspace(etage.type(r, c))) {
                    vu[r][c] = true;
                    pile.push(new int[] {r, c});
                }
            }
        }

        int largeur = maxC - minC + 1;
        int hauteur = maxR - minR + 1;
        Salle salle = new Salle("salle" + numero, "Salle " + numero,
                "Une salle de l'étage " + e + ".", largeur, hauteur);
        salle.setEtage(e);
        for (int y = 0; y < hauteur; y++) {
            for (int x = 0; x < largeur; x++) {
                salle.setTypeCase(x, y, TypeCase.MUR);
            }
        }
        for (int[] p : zone) {
            salle.setTypeCase(p[1] - minC, p[0] - minR, TypeCase.SOL);
            etage.salleDeCase[p[0]][p[1]] = salle;
        }
        origine.put(salle, new int[] {minC, minR});
        maison.ajouterSalle(salle);
    }

    /**
     * Place dans sa salle le contenu de la case (r, c) : nourriture, clé, arme, trésor,
     * monstre ou personnage secondaire, ou définit le départ (REVEIL) ou la sortie (SORTIE).
     */
    private void placerContenu(int e, int r, int c) throws CarteInvalideException {
        Etage etage = etages.get(e);
        Salle salle = etage.salleDeCase[r][c];
        Position p = positionLocale(salle, r, c);
        String type = etage.type(r, c);
        String sous = sousType(type);
        switch (base(type)) {
            case "FOOD":
                if (sous == null) {
                    salle.ajouterObjet(new Nourriture("Nourriture",
                            "De quoi reprendre des forces.", SOIN_NOURRITURE, p), p);
                } else {
                    salle.ajouterObjet(valeur(TypeNourriture.class, sous, e, r, c).creer(p), p);
                }
                break;
            case "CLE":
                Cle cle=new Cle("Clé", "Une clé qui ouvre une porte.", p);
                salle.ajouterObjet(cle, p);
                clesParSalle.computeIfAbsent(salle, s -> new ArrayList<>()).add(cle.getId());
                break;
            case "ARME":
                if (sous == null) {
                    salle.ajouterObjet(new Arme("Arme", "Une arme.", p,
                            DEGATS_ARME, Configuration.getProbabiliteTouche()), p);
                } else {
                    salle.ajouterObjet(valeur(TypeArme.class, sous, e, r, c).creer(p), p);
                }
                break;
            case "TRESOR":
                salle.ajouterObjet(new Tresor("Trésor",
                        "Le trésor de la maison.", p), p);
                break;
            case "MONSTRE":
                if (sous == null) {
                    salle.ajouterMonstre(new Monstre("Monstre", Configuration.getPvMonstre(),
                            new Arme(), AGRESSIVITE_MONSTRE), p);
                } else {
                    salle.ajouterMonstre(valeur(TypeMonstre.class, sous, e, r, c).creer(p), p);
                }
                break;
            case "REVEIL":
                if (maison.getSalleDepart() != null) {
                    throw new CarteInvalideException("Plusieurs cases REVEIL dans la carte ("
                            + position(e, r, c) + ").");
                }
                maison.definirDepart(salle, p);
                break;
            case "SORTIE":
                if (maison.getSalleSortie() != null) {
                    throw new CarteInvalideException("Plusieurs cases SORTIE dans la carte ("
                            + position(e, r, c) + ").");
                }
                maison.definirSortie(salle, p);
                break;
            case "PERSONNAGE":
                if (sous == null) {
                throw new CarteInvalideException(
                    "Format attendu : PERSONNAGE:TYPE:CAMP"
                );
            }

            String[] parties = sous.split(":", -1);

            if (parties.length != 2
                    || parties[0].isEmpty()
                    || parties[1].isEmpty()) {
                throw new CarteInvalideException(
                    "Personnage mal défini : " + type
                );
            }

            TypePersonnageSecondaire typePersonnage =
                valeur(TypePersonnageSecondaire.class,
                    parties[0], e, r, c);

            Camp camp =
                valeur(Camp.class, parties[1], e, r, c);

            PersonnageSecondaire personnage =
                typePersonnage.creer(camp);

            personnage.setPosition(p);

            salle.ajouterPersonnage(personnage);

            break;
            default:
                break;
        }
    }


    /**
     * Crée les portes de la maison : les cases PORTE entre deux salles voisines et les
     * escaliers entre deux étages. Les portes sont ensuite verrouillées avec des clés
     * (si cette option est activée) puis enregistrées dans les deux salles qu'elles relient.
     */
    private void creerPortes() throws CarteInvalideException {
        List<DefPorte> defs = new ArrayList<>();

        for (int e = 0; e < etages.size(); e++) {
            Etage etage = etages.get(e);
            for (int r = 0; r < etage.nbLignes; r++) {
                for (int c = 0; c < etage.nbColonnes; c++) {
                    if (etage.type(r, c).equals("PORTE")) {
                        ajouterDef(defs, etage.salleVoisine(r - 1, c), etage.salleVoisine(r + 1, c),
                                Direction.SUD, r, c, r, c);
                        ajouterDef(defs, etage.salleVoisine(r, c - 1), etage.salleVoisine(r, c + 1),
                                Direction.EST, r, c, r, c);
                    }
                }
            }
        }

        for (int e = 0; e < etages.size(); e++) {
            Etage etage = etages.get(e);
            for (int r = 0; r < etage.nbLignes; r++) {
                for (int c = 0; c < etage.nbColonnes; c++) {
                    if (!etage.type(r, c).equals("ESCALIER")) {
                        continue;
                    }
                    boolean relie = false;
                    if (e + 1 < etages.size() && etages.get(e + 1).estEscalier(r, c)) {
                        Etage haut = etages.get(e + 1);
                        ajouterDef(defs, etage.salleDeCase[r][c], haut.salleDeCase[r][c],
                                Direction.HAUT, r, c, r, c);
                        relie = true;
                    }
                    if (e > 0 && etages.get(e - 1).estEscalier(r, c)) {
                        relie = true;
                    }
                    if (!relie) {
                        throw new CarteInvalideException("Escalier sans correspondant à l'étage au-dessus "
                                + "ou en dessous, aux mêmes ligne et colonne (" + position(e, r, c) + ").");
                    }
                }
            }
        }

        if (VERROUILLER_PORTES_AVEC_CLES) {
            verrouiller(defs);
        }

        for (DefPorte d : defs) {
            Porte porte = new Porte(d.a, d.positionA, d.b, d.positionB, d.cle);
            d.a.ajouterPorte(d.dir, porte);
            d.b.ajouterPorte(d.dir.oppose(), porte);
        }
    }

    /**
     * Mémorise une porte entre a et b (dir = direction à prendre depuis a), sauf si une porte
     * large la contient déjà. (ra, ca) est la case vue depuis a, (rb, cb) la case vue depuis b
     * (en coordonnées de la carte de leur étage).
     */
    private void ajouterDef(List<DefPorte> defs, Salle a, Salle b, Direction dir, int ra, int ca, int rb, int cb) {
        if (a == null || b == null || a == b) {
            return;
        }
        Position pa = positionLocale(a, ra, ca);
        Position pb = positionLocale(b, rb, cb);
        for (DefPorte d : defs) {
            if (d.a == a && d.b == b && d.dir == dir && d.estCollee(pa)) {
                d.casesA.add(pa);
                return; // porte large : ces cases appartiennent à une porte déjà connue
            }
        }
        defs.add(new DefPorte(a, b, dir, pa, pb));
    }

    /**
     * Parcourt les salles depuis la salle de départ ; chaque porte qui mène à une salle encore
     * jamais atteinte est fermée par une clé trouvée dans une salle déjà atteinte, tant qu'il en reste.
     */
    private void verrouiller(List<DefPorte> defs) {
        Set<Salle> atteintes = new HashSet<>();
        Deque<Salle> file = new ArrayDeque<>();
        Deque<String> cles = new ArrayDeque<>();
        Salle depart = maison.getSalleDepart();
        atteintes.add(depart);
        file.add(depart);

        while (!file.isEmpty()) {
            Salle courante = file.poll();
            cles.addAll(clesParSalle.getOrDefault(courante, new ArrayList<>()));
            for (DefPorte d : defs) {
                Salle autre = (d.a == courante) ? d.b : (d.b == courante) ? d.a : null;
                if (autre == null || atteintes.contains(autre)) {
                    continue;
                }
                atteintes.add(autre);
                file.add(autre);
                if (!cles.isEmpty()) {
                    d.cle = cles.poll();
                }
            }
        }
    }

    /**
     * Convertit une case de la carte en position dans la grille de la salle.
    */
    private Position positionLocale(Salle s, int r, int c) {
        int[] o = origine.get(s);
        return new Position(c - o[0], r - o[1]);
    }

    /** Partie avant ':' d'une case (FOOD:POMME -> FOOD). */
    private String base(String type) {
        int i = type.indexOf(':');
        return (i < 0) ? type : type.substring(0, i);
    }

    /** Partie après ':' d'une case (FOOD:POMME -> POMME), ou {@code null} s'il n'y en a pas. */
    private String sousType(String type) {
        int i = type.indexOf(':');
        return (i < 0) ? null : type.substring(i + 1);
    }

    /** Retrouve la valeur d'un enum à partir de son nom, ou signale une carte invalide. */
    private <E extends Enum<E>> E valeur(Class<E> enumeration, String nom, int e, int r, int c)
            throws CarteInvalideException {
        try {
            return Enum.valueOf(enumeration, nom);
        } catch (IllegalArgumentException ex) {
            throw new CarteInvalideException("Sous-type inconnu \"" + nom + "\" (" + position(e, r, c)
                    + "). Valeurs possibles : " + Arrays.toString(enumeration.getEnumConstants()) + ".");
        }
    }

    /** Majuscules et sans accents, pour accepter CLÉ, clé, CLE, cle... */
    private String normaliser(String mot) {
        String sansAccents = Normalizer.normalize(mot, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccents.toUpperCase();
    }

    /**
     * Indique si une case appartient à l'intérieur d'une salle (ni mur ni porte).
     */
    private boolean estEspace(String type) {
        return !type.equals("MUR") && !type.equals("PORTE");
    }

    /**
     * Construit un identifiant de la forme {@code prefixe_étage_ligne_colonne}.
     */
    private String identifiant(String prefixe, int e, int r, int c) {
        return prefixe + "_" + e + "_" + r + "_" + c;
    }

    /** " de l'étage 1" s'il y a plusieurs étages, sinon "". */
    private String nomEtage(int e) {
        return (etages.size() > 1) ? " de l'étage " + e : "";
    }

    /**
     * Décrit l'emplacement d'une case pour les messages d'erreur (étage, ligne, colonne).
     */
    private String position(int e, int r, int c) {
        return ((etages.size() > 1) ? "étage " + e + ", " : "") + "ligne " + r + ", colonne " + c;
    }

    /** Nom de la maison = nom du fichier sans extension. */
    private String nomDepuisChemin() {
        String nom = Paths.get(chemin).getFileName().toString();
        int point = nom.lastIndexOf('.');
        return (point > 0) ? nom.substring(0, point) : nom;
    }

    /** Une carte (un étage) lue dans le fichier. */
    private static class Etage {
        final int nbLignes;
        final int nbColonnes;
        final List<String> cases = new ArrayList<>();
        Salle[][] salleDeCase;

        /**
         * Crée une carte vide de la taille indiquée. */
        Etage(int nbLignes, int nbColonnes) {
            this.nbLignes = nbLignes;
            this.nbColonnes = nbColonnes;
        }

        /** le nombre total de cases attendues (lignes x colonnes) */
        int attendues() {
            return nbLignes * nbColonnes;
        }

    
        boolean complet() {
            return cases.size() == attendues();
        }

        /**
         * Renvoie le type de la case (r, c).
        */
        String type(int r, int c) {
            return cases.get(r * nbColonnes + c);
        }

        /**
         * Indique si (r, c) est une case de la carte.
       */
        boolean dans(int r, int c) {
            return r >= 0 && r < nbLignes && c >= 0 && c < nbColonnes;
        }

        /**
         * Renvoie la salle à laquelle appartient la case (r, c).
         */
        Salle salleVoisine(int r, int c) {
            return dans(r, c) ? salleDeCase[r][c] : null;
        }

        /**
         * Indique si la case (r, c) est un escalier.
         */
        boolean estEscalier(int r, int c) {
            return dans(r, c) && type(r, c).equals("ESCALIER");
        }
    }

    /** Porte en cours de construction. */
    private static class DefPorte {
        final Salle a;
        final Salle b;
        final Direction dir;
        final Position positionA;
        final Position positionB;
        final List<Position> casesA = new ArrayList<>();
        String cle;

        /**
         * Crée la définition d'une porte entre deux salles.
         */
        DefPorte(Salle a, Salle b, Direction dir, Position positionA, Position positionB) {
            this.a = a;
            this.b = b;
            this.dir = dir;
            this.positionA = positionA;
            this.positionB = positionB;
            this.cle = null;
            this.casesA.add(positionA);
        }

        /**
         * Indique si la position est adjacente à une case de cette porte (porte large).
         */
        boolean estCollee(Position p) {
            for (Position q : casesA) {
                if (q.distance(p) <= 1) { return true; }
            }
            return false;
        }
    }
}