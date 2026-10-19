package salle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import objet.Objet;
import personnage.Monstre;
import personnage.PersonnageSecondaire;
import util.Direction;

public class Salle {
    private String id;
    private String nom;
    private String description;
    private int largeur;
    private int hauteur;
    private TypeCase[][] grille; // grille[y][x]
    private List<Objet> objets  = new ArrayList<>();
    private Map<Monstre, Position> monstres = new LinkedHashMap<>();
    private List<PersonnageSecondaire> personnages = new ArrayList<>();
    private Map<Direction, List<Porte>> portes = new EnumMap<>(Direction.class);
    private int etage; // numéro de l'étage (0 = rez-de-chaussée)

    /** Salle d'une seule case libre (utile pour les tests). */
    public Salle(String id, String nom, String description) {
        this(id, nom, description, 1, 1);
    }

    /** Salle de largeur x hauteur cases, toutes libres (SOL) au départ. */
    public Salle(String id, String nom, String description, int largeur, int hauteur) {
        if (largeur <= 0 || hauteur <= 0) {
            throw new IllegalArgumentException("Dimensions de salle invalides : " + largeur + "x" + hauteur);
        }
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.largeur = largeur;
        this.hauteur = hauteur;
        this.grille = new TypeCase[hauteur][largeur];
        for (int y = 0; y < hauteur; y++) {
            for (int x = 0; x < largeur; x++) {
                grille[y][x] = TypeCase.SOL;
            }
        }
    }

    // ---------- Grille ----------

    public int getLargeur() {
        return largeur;
    }

    public int getHauteur() {
        return hauteur;
    }

    /** Type de la case (x, y) ; en dehors de la grille, c'est un mur. */
    public TypeCase getTypeCase(int x, int y) {
        if (x < 0 || x >= largeur || y < 0 || y >= hauteur) {
            return TypeCase.MUR;
        }
        return grille[y][x];
    }

    public void setTypeCase(int x, int y, TypeCase type) {
        if (x < 0 || x >= largeur || y < 0 || y >= hauteur) {
            throw new IllegalArgumentException("Case hors de la salle : (" + x + ", " + y + ")");
        }
        grille[y][x] = type;
    }

    // ---------- Objets ----------

    /** Ajoute l'objet à la position (0, 0). Préférer ajouterObjet(o, position). */
    public void ajouterObjet(Objet o) {
        ajouterObjet(o, new Position(0, 0));
    }

    public void ajouterObjet(Objet o, Position p) {
        if (o != null && p != null && !contientObjet(o)) {
            o.setPosition(p);
            objets.add(o);
        }
    }

    public boolean retirerObjet(Objet o) {
        boolean retire = objets.removeIf(element -> element == o);

        if (retire) {
            o.setPosition(null);
        }

        return retire;
    }

    public List<Objet> getObjets() {
        List<Objet> liste = new ArrayList<>();
        for (Objet element : objets) {
            liste.add(element);
        }
        return Collections.unmodifiableList(liste);
    }

    public List<Objet> getObjet() {
        return Collections.unmodifiableList(objets);
    }

    public Objet getObjet(Position p) {
        for (Objet element : objets) {
            if (p != null && p.equals(element.getPosition())) {
                return element;
            }
        }
        return null;
    }

    private boolean contientObjet(Objet o) {
        for (Objet element : objets) {
            if (element == o) {
                return true;
            }
        }
        return false;
    }

    public void ajouterMonstre(Monstre m) {
        ajouterMonstre(m, new Position(0, 0));
    }

    public void ajouterMonstre(Monstre m, Position p) {
        if (m != null && p != null && !monstres.containsKey(m)) {
            m.setPosition(p);
            monstres.put(m, p);
        }
    }

    public boolean retirerMonstre(Monstre m) {
        return monstres.remove(m) != null;
    }

    public List<Monstre> getMonstres() {
        return Collections.unmodifiableList(new ArrayList<>(monstres.keySet()));
    }

    public Monstre getMonstre(Position p) {
        for (Map.Entry<Monstre, Position> e : monstres.entrySet()) {
            if (e.getValue().equals(p)) {
                return e.getKey();
            }
        }
        return null;
    }

    public Position getPositionMonstre(Monstre m) {
        return monstres.get(m);
    }

    public boolean aDesMonstres() {
        return !monstres.isEmpty();
    }

    public void ajouterPersonnage(PersonnageSecondaire p) {
        if (p != null && !personnages.contains(p)) {
            personnages.add(p);
        }
    }

    public boolean retirerPersonnage(PersonnageSecondaire p) {
        return personnages.remove(p);
    }

    public List<PersonnageSecondaire> getPersonnages() {
        return Collections.unmodifiableList(personnages);
    }


    public void ajouterPorte(Direction d, Porte p) {
        if (p == null) {
            return;
        }
        List<Porte> liste = portes.computeIfAbsent(d, k -> new ArrayList<>());
        if (!liste.contains(p)) {
            liste.add(p);
        }
    }

    /** Première porte dans cette direction, ou null. */
    public Porte getPorte(Direction d) {
        List<Porte> liste = portes.get(d);
        return (liste == null || liste.isEmpty()) ? null : liste.get(0);
    }

    public Porte getPorte(Direction d, Position p) {
        Porte meilleure = null;
        int distanceMin = Integer.MAX_VALUE;
        for (Porte porte : getPortes(d)) {
            Position pp = porte.getPosition(this);
            int distance = (pp == null || p == null) ? 0 : pp.distance(p);
            if (distance < distanceMin) {
                distanceMin = distance;
                meilleure = porte;
            }
        }
        return meilleure;
    }

    public List<Porte> getPortes(Direction d) {
        List<Porte> liste = portes.get(d);
        return (liste == null) ? Collections.<Porte>emptyList() : Collections.unmodifiableList(liste);
    }

    public Map<Direction, Porte> getPortes() {
        Map<Direction, Porte> premieres = new EnumMap<>(Direction.class);
        for (Map.Entry<Direction, List<Porte>> e : portes.entrySet()) {
            if (!e.getValue().isEmpty()) {
                premieres.put(e.getKey(), e.getValue().get(0));
            }
        }
        return Collections.unmodifiableMap(premieres);
    }

    public List<Porte> getToutesLesPortes() {
        List<Porte> toutes = new ArrayList<>();
        for (List<Porte> liste : portes.values()) {
            toutes.addAll(liste);
        }
        return Collections.unmodifiableList(toutes);
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getDescription() {
        return description;
    }

    public int getEtage() {
        return etage;
    }

    public void setEtage(int etage) {
        this.etage = etage;
    }
}