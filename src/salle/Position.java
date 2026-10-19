package salle;

import java.util.Objects;
import util.*;


public class Position {
    private int x;
    private int y;

    public Position(int x,int y){
        this.x=x;
        this.y=y;
    }

    /**
     * Renvoie la position x
     * @return {@code int}
     */
    public int  get_x(){
        return this.x;
    }

    /**
     * Renvoie la position y
     * @return {@code int}
     */
    public int  get_y(){
        return this.y;
    }

    /**
     * Modifie la position de 1 dans la direction fournie
     * @param d {@code Direction}
     * @return {@code Position}
     */
    public Position deplacer(Direction d){
        int nouveauX = this.x;
        int nouveauY = this.y;
        switch (d) {
            case NORD:
                nouveauY--;
                break;
            case SUD:
                nouveauY++;
                break;
            case EST:
                nouveauX++;
                break;
            case OUEST:
                nouveauX--;
                break;
            case HAUT:
            case BAS:
                throw new IllegalArgumentException(
                    "Déplacement vertical géré par les portes"
                );
            default:
                throw new AssertionError("Erreur de diresction");
        }
        return new Position(nouveauX,nouveauY);
    }

    /**
     * calcule la distance entre cette position et celle fournie
     * @param other {@code Position}
     * @return {@code int}
     */
    public int distance(Position other){
        return Math.abs(this.x-other.x)+Math.abs(this.y-other.y);
    }

    /**
     * Vérifie l'égalité de 2 positions
     * @param  obj {@code Object}
     * @return {@code boolean}
     */
    @Override 
    public boolean equals(Object obj){
        if ((obj instanceof Position)){
            Position p=(Position) obj;
            return this.x==p.x && this.y==p.y;
        } 
        return false;
    }

    /**
     * Renvoie le hash des positions x et y
     * @return {@code int}
     */
    @Override 
    public int hashCode(){
        return Objects.hash(this.x,this.y);
    }
    
}
