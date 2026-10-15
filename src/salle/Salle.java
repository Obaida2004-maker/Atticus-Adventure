package salle;

import util.Direction;
import objet.Objet;
import personnage.Monstre;
import personnage.PersonnageSecondaire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class Salle {
    private String id;
    private String nom;
    private String description;
    private List<Objet> objets = new ArrayList<>();
    private List<Monstre> monstres = new ArrayList<>();
    private List<PersonnageSecondaire> personnages = new ArrayList<>();
    private Map<Direction, Porte> portes = new EnumMap<>(Direction.class);

    public Salle(String id, String nom, String description) {
        this.id =id;
        this.nom=nom;
        this.description=description;
    }


    public void ajouterObjet(Objet o) {
        if (o!=null && !objets.contains(o)) {
            objets.add(o);
        }
    }

    public boolean retirerObjet(Objet o) {
        return objets.remove(o);
    }


    public void ajouterMonstre(Monstre m) {
        if (m!=null && !monstres.contains(m)) {
            monstres.add(m);
        }
    }

    public boolean retirerMonstre(Monstre m) {
        return monstres.remove(m);
    }


    public void ajouterPersonnage(PersonnageSecondaire p) {
        if (p!=null && !personnages.contains(p)) {
            personnages.add(p);
        }
    }

    public boolean retirerPersonnage(PersonnageSecondaire p) {
        return personnages.remove(p);
    }


    public void ajouterPorte(Direction d, Porte p) {
        portes.put(d, p);
    }

    public Porte getPorte(Direction d) {
        return portes.get(d);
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

    public List<Objet> getObjets() {
        return Collections.unmodifiableList(objets);
    }

    public List<Monstre> getMonstres() {
        return Collections.unmodifiableList(monstres);
    }

    public List<PersonnageSecondaire> getPersonnages() {
        return Collections.unmodifiableList(personnages);
    }

    public Map<Direction, Porte> getPortes() {
        return Collections.unmodifiableMap(portes);
    }

    public boolean aDesMonstres() {
        return !monstres.isEmpty();
    }
}