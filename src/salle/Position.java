package salle;

import java.util.Objects;
import util.*;

/**
 * Position (x, y) d'une case dans la grille d'une salle.
 */ 

public class Position {
    private int x;
    private int y;

    public Position(int x,int y){
        this.x=x;
        this.y=y;
    }

    public int  get_x(){
        return this.x;
    }

    public int  get_y(){
        return this.y;
    }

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

    public int distance(Position other){
        return Math.abs(this.x-other.x)+Math.abs(this.y-other.y);
    }

    public boolean equals(Object obj){
        if ((obj instanceof Position)){
            Position p=(Position) obj;
            return this.x==p.x && this.y==p.y;
        } 
        return false;
    }

    /**
     * Renvoie le hash des positions x et y
     */
    public int hashCode(){
        return Objects.hash(this.x,this.y);
    }
    
}
